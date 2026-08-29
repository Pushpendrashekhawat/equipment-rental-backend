package com.bidforsure.tools.lead.repositories;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.lead.dtos.LeadSearchFilterDTO;
import com.bidforsure.tools.lead.enums.LeadStatus;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.lead.models.LeadItemMapping;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.supplier.models.Supplier;
import com.bidforsure.tools.supplier.models.SupplierEquipment;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class LeadItemSearchSpecification {

    /**
     * Build search specification for all qualified leads
     */
    public static Specification<LeadItem> buildSearchSpec(LeadSearchFilterDTO filter) {
        return ((root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            predicate = cb.and(predicate, cb.equal(root.get("isDeleted"), false));

            Join<LeadItem, Lead> leadJoin = root.join("lead", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(leadJoin.get("leadStatus"), LeadStatus.QUALIFIED));
            predicate = cb.and(predicate, cb.equal(leadJoin.get("isDeleted"), false));

            predicate = applyCommonFilters(predicate, root, leadJoin, cb, filter);

            query.distinct(true);
            query.orderBy(cb.desc(root.get("createdDate")));
            return predicate;
        });
    }

    /**
     * Build search specification for supplier's matched leads only
     */
    public static Specification<LeadItem> buildSupplierSearchSpec(LeadSearchFilterDTO filter, Supplier supplier) {
        return ((root, query, cb) -> {
            Predicate predicate = cb.conjunction();

            predicate = cb.and(predicate, cb.equal(root.get("isDeleted"), false));

            Join<LeadItem, Lead> leadJoin = root.join("lead", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(leadJoin.get("leadStatus"), LeadStatus.QUALIFIED));
            predicate = cb.and(predicate, cb.equal(leadJoin.get("isDeleted"), false));

            // Filter for supplier's mapped leads only
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<LeadItem> subRoot = subquery.from(LeadItem.class);
            subquery.select(subRoot.get("leadItemId"));

            Join<LeadItem, LeadItemMapping> mappingJoin =
                subRoot.join("equipmentMappings", JoinType.INNER);
            Join<LeadItemMapping, SupplierEquipment> equipmentJoin =
                mappingJoin.join("supplierEquipment", JoinType.INNER);

            subquery.where(cb.equal(equipmentJoin.get("supplier"), supplier));

            predicate = cb.and(predicate, cb.in(root.get("leadItemId")).value(subquery));

            predicate = applyCommonFilters(predicate, root, leadJoin, cb, filter);

            query.distinct(true);
            query.orderBy(cb.desc(root.get("createdDate")));
            return predicate;
        });
    }

    /**
     * Apply common filter conditions
     */
    private static Predicate applyCommonFilters(Predicate predicate, Root<LeadItem> root, Join<LeadItem, Lead> leadJoin,
                                                CriteriaBuilder cb, LeadSearchFilterDTO filter) {

        if (filter == null) {
            return predicate;
        }

        if (filter.getLeadId() != null) {
            predicate = cb.and(predicate, cb.equal(root.get("leadItemId"), filter.getLeadId()));
        }

        if (filter.getLeadNumber() != null && !filter.getLeadNumber().isEmpty()) {
            predicate = cb.and(predicate,
                cb.like(cb.lower(leadJoin.get("leadNumber")), "%" + filter.getLeadNumber().toLowerCase() + "%"));
        }

        if (filter.getLeadTitle() != null && !filter.getLeadTitle().isEmpty()) {
            predicate = cb.and(predicate,
                cb.like(cb.lower(leadJoin.get("leadTitle")), "%" + filter.getLeadTitle().toLowerCase() + "%"));
        }

        if (filter.getProductName() != null && !filter.getProductName().isEmpty()) {
            Join<LeadItem, Product> productJoin = root.join("product", JoinType.INNER);
            predicate = cb.and(predicate, cb.like(cb.lower(productJoin.get("name")), "%" + filter.getProductName().toLowerCase() + "%"));
        }

        if (filter.getCategoryId() != null) {
            Join<LeadItem, Product> productJoin = root.join("product", JoinType.INNER);
            Join<Product, Category> categoryJoin = productJoin.join("categories", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(categoryJoin.get("id"), filter.getCategoryId()));
        }

        if (filter.getCategoryName() != null) {
            Join<LeadItem, Product> productJoin = root.join("product", JoinType.INNER);
            Join<Product, Category> categoryJoin = productJoin.join("categories", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(categoryJoin.get("name"), filter.getCategoryName()));
        }

        if (filter.getSubcategoryId() != null) {
            Join<LeadItem, Product> productJoin = root.join("product", JoinType.INNER);
            Join<Product, Subcategory> subcategoryJoin = productJoin.join("subcategories", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(subcategoryJoin.get("id"), filter.getSubcategoryId()));
        }

        if (filter.getSubcategoryName() != null) {
            Join<LeadItem, Product> productJoin = root.join("product", JoinType.INNER);
            Join<Product, Subcategory> subcategoryJoin = productJoin.join("subcategories", JoinType.INNER);
            predicate = cb.and(predicate, cb.equal(subcategoryJoin.get("name"), filter.getSubcategoryName()));
        }

        if (filter.getCity() != null && !filter.getCity().isEmpty()) {
            Join<Lead, Address> addressJoin = leadJoin.join("jobsiteAddress", JoinType.LEFT);
            predicate = cb.and(predicate, cb.like(cb.lower(addressJoin.get("city")), "%" + filter.getCity().toLowerCase() + "%"));
        }

        if (filter.getState() != null && !filter.getState().isEmpty()) {
            Join<Lead, Address> addressJoin = leadJoin.join("jobsiteAddress", JoinType.LEFT);
            predicate = cb.and(predicate, cb.like(cb.lower(addressJoin.get("state")), "%" + filter.getState().toLowerCase() + "%"));
        }

        if (filter.getLocation() != null && !filter.getLocation().isEmpty()) {
            Join<Lead, Address> addressJoin = leadJoin.join("jobsiteAddress", JoinType.LEFT);
            Predicate cityPredicate = cb.like(cb.lower(addressJoin.get("city")), "%" + filter.getLocation().toLowerCase() + "%");
            Predicate statePredicate = cb.like(cb.lower(addressJoin.get("state")), "%" + filter.getLocation().toLowerCase() + "%");
            Predicate areaNamePredicate = cb.like(cb.lower(addressJoin.get("areaName")), "%" + filter.getLocation().toLowerCase() + "%");
            predicate = cb.and(predicate, cb.or(cityPredicate, statePredicate, areaNamePredicate));
        }

        if (filter.getBrand() != null && !filter.getBrand().isEmpty()) {
            predicate = cb.and(predicate, cb.like(cb.lower(root.get("preferredBrand")), "%" + filter.getBrand().toLowerCase() + "%"));
        }

        if (filter.getModel() != null && !filter.getModel().isEmpty()) {
            predicate = cb.and(predicate, cb.like(cb.lower(root.get("preferredModel")), "%" + filter.getModel().toLowerCase() + "%"));
        }

        return predicate;
    }
}
