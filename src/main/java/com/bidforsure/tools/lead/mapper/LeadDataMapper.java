package com.bidforsure.tools.lead.mapper;

import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.lead.constant.LeadConstants;
import com.bidforsure.tools.lead.dtos.LeadItemDetailsResponseDTO;
import com.bidforsure.tools.lead.dtos.LeadListingResponseDTO;
import com.bidforsure.tools.lead.models.Lead;
import com.bidforsure.tools.lead.models.LeadItem;
import com.bidforsure.tools.products.models.MasterEquipment;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.settings.models.Address;
import com.bidforsure.tools.utils.DateTimeUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class LeadDataMapper {
    private LeadDataMapper() {

    }

    public static LeadListingResponseDTO mapLeadItemToResponseDTO(LeadItem leadItem) {
        Lead lead = leadItem.getLead();
        Product product = leadItem.getProduct();
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        return LeadListingResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .productName(product != null ? product.getName() : null)
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .minCapacity(product != null ? product.getMinCapacity() : null)
            .maxCapacity(product != null ? product.getMaxCapacity() : null)
            .capacityUnit(product != null ? product.getCapacityUnit() : null)
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .createdAgo(LeadDataMapper.buildCreatedAgo(leadItem.getCreatedDate())).build();
    }

    public static String buildCreatedAgo(LocalDateTime createdDate) {
        if (createdDate == null) {
            return null;
        }
        Duration duration = Duration.between(createdDate, LocalDateTime.now());
        long days = duration.toDays();
        if (days > 0) {
            return days == 1 ? LeadConstants.DAY_AGO_1 : days + LeadConstants.SPACE + LeadConstants.DAYS_AGO;
        }
        long hours = duration.toHours();
        if (hours > 0) {
            return hours == 1 ? LeadConstants.HOUR_AGO_1 : hours + LeadConstants.SPACE + LeadConstants.HOURS_AGO;
        }
        long minutes = duration.toMinutes();
        if (minutes > 0) {
            return minutes == 1 ? LeadConstants.MINUTE_AGO_1 : minutes + LeadConstants.SPACE + LeadConstants.MINUTES_AGO;
        }
        return LeadConstants.JUST_NOW;
    }

    public static LeadItemDetailsResponseDTO mapLeadItemDetailsToResponseDTO(LeadItem leadItem) {
        Lead lead = leadItem.getLead();
        Product product = leadItem.getProduct();
        List<String> subcategories = Optional.ofNullable(product).map(Product::getSubcategories).orElse(Collections.emptyList()).stream().map(Subcategory::getName).toList();
        List<String> categories = Optional.ofNullable(product).map(Product::getCategories).orElse(Collections.emptyList()).stream().map(Category::getName).toList();
        Address jobsiteAddress = lead != null ? lead.getJobsiteAddress() : null;
        MasterEquipment masterEquipment = leadItem.getMasterEquipment();
        return LeadItemDetailsResponseDTO.builder()
            .leadItemId(leadItem.getLeadItemId())
            .quantity(leadItem.getQuantity())
            .rentalDays(leadItem.getRentalDays())
            .estimatedUnitRate(leadItem.getEstimatedUnitRate())
            .estimatedTotalRate(leadItem.getEstimatedTotalRate())
            .rentalUnit(leadItem.getRentalUnit() != null ? leadItem.getRentalUnit().toString() : null)
            .rentalUnitRate(leadItem.getRentalUnitRate())
            .preferredModelBrand(leadItem.getPreferredModelBrand())
            .preferredModelYear(leadItem.getPreferredModelYear())
            .itemStatus(leadItem.getItemStatus())
            .createdAgo(buildCreatedAgo(leadItem.getCreatedDate()))
            .jobStartDate(DateTimeUtils.formatDate(leadItem.getRentalStartDate(), DateTimeUtils.DATE_FORMAT_1))
            .jobEndDate(DateTimeUtils.formatDate(leadItem.getRentalEndDate(), DateTimeUtils.DATE_FORMAT_1))
            .shiftType(lead != null && lead.getShiftType() != null? lead.getShiftType().toString() : null)
            .shiftHrs(lead != null ? lead.getShiftHrs() : null)
            .foodIncluded(lead != null ? lead.isFoodIncluded() : null)
            .accommodationIncluded(lead != null ? lead.isAccommodationIncluded() : null)
            .operatorIncluded(lead != null ? lead.isOperatorIncluded() : null)
            .fuelIncluded(lead != null ? lead.isFuelIncluded() : null)
            .advanceRentMonths(lead != null ? lead.getAdvanceRentMonths() : null)
            .isAdvanceIncluded(lead != null ? lead.getIsAdvanceIncluded() : null)
            .paymentTermDays(lead != null ? lead.getPaymentTermDays() : null)
            .leadId(lead != null ? lead.getLeadId() : null)
            .leadNumber(lead != null ? lead.getLeadNumber() : null)
            .city(jobsiteAddress != null ? jobsiteAddress.getCity() : null)
            .state(jobsiteAddress != null ? jobsiteAddress.getState() : null)
            .addressLine1(jobsiteAddress != null ? jobsiteAddress.getAddressLine() : null)
            .pincode(jobsiteAddress != null ? jobsiteAddress.getPincode() : null)
            .productId(product != null ? product.getId() : null)
            .productName(product != null ? product.getName() : null)
            .productDescription(product != null ? product.getDescription() : null)
            .subCategories(subcategories)
            .categories(categories)
            .minCapacity(product != null ? product.getMinCapacity() : null)
            .maxCapacity(product != null ? product.getMaxCapacity() : null)
            .capacityUnit(product != null ? product.getCapacityUnit() : null)
            .brand(masterEquipment != null ? masterEquipment.getBrand() : null)
            .model(masterEquipment != null ? masterEquipment.getModel() : null)
            .build();
    }

    public static LeadItemDetailsResponseDTO mapLeadItemDetailsToMyLeadDetailsResponseDTO(LeadItem leadItem) {
        LeadItemDetailsResponseDTO leadItemDetailsResponseDTO = mapLeadItemDetailsToResponseDTO(leadItem);
        Lead lead = leadItem.getLead();
        leadItemDetailsResponseDTO.setContractType(lead != null ? lead.getContractType() : null);
        leadItemDetailsResponseDTO.setProjectName(lead != null ? lead.getProjectName() : null);
        leadItemDetailsResponseDTO.setProjectType(lead != null ? lead.getProjectType() : null);
        return leadItemDetailsResponseDTO;
    }
}
