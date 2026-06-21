package com.bidforsure.tools.products.repositories;

import com.bidforsure.tools.cartCheckout.models.CartItemProjection;
import com.bidforsure.tools.categories.models.Category;
import com.bidforsure.tools.categories.models.Subcategory;
import com.bidforsure.tools.products.enums.CapacityUnit;
import com.bidforsure.tools.products.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product, Long> {
    Page<Product> findAllByCategories(List<Category> categories, Pageable pageable);

    Page<Product> findAllBySubcategories(List<Subcategory> subcategories, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query(value = """
    SELECT DISTINCT ON (c.cart_id)
        p.id          AS productId,
        p.name        AS productName,
        pp.amount     AS price,
        c.count       AS quantity,
        c.cart_id     AS cartId
    FROM cart c
    JOIN product p ON p.id = c.product_id
    LEFT JOIN product_price pp
        ON pp.product_id = p.id
        AND pp.is_deleted = false
    WHERE c.cart_id IN :cartIds
    ORDER BY c.cart_id, pp.product_price_id ASC
    """, nativeQuery = true)
    List<CartItemProjection> findCartItemsByCartIds(@Param("cartIds") List<Long> cartIds);

    @Query(value = """
    SELECT DISTINCT
        p.id,
        p.name,
        p.description,
        p.short_description,
        p.additional_description,
        p.enquiry,
        STRING_AGG(DISTINCT CAST(pc.category_id AS TEXT), ',')     AS category_ids,
        STRING_AGG(DISTINCT CAST(psc.subcategory_id AS TEXT), ',') AS subcategory_ids,
        MIN(pp.amount)                                             AS price_start_from
    FROM product p
    LEFT JOIN product_category pc     ON pc.product_id = p.id
    LEFT JOIN product_subcategory psc ON psc.product_id = p.id
    LEFT JOIN product_price pp        ON pp.product_id = p.id
        AND pp.is_deleted = false
    WHERE psc.subcategory_id = :subcategoryId
    GROUP BY p.id, p.name, p.description, p.short_description, p.enquiry
    """, nativeQuery = true)
    List<Product> findProductsBySubcategoryId(@Param("subcategoryId") Long subcategoryId);

    @Query("""
        SELECT DISTINCT p FROM Product p
        JOIN p.subcategories s
        WHERE s.id = :subcategoryId
          AND p.minCapacity IS NOT NULL AND p.maxCapacity IS NOT NULL
          AND :capacity >= p.minCapacity AND :capacity <= p.maxCapacity
          AND :capacityUnit = p.capacityUnit
        """)
    List<Product> findMatchingRangeForSubcategoryAndCapacityAndCapacityUnit(
        @Param("subcategoryId") long subcategoryId,
        @Param("capacity") double capacity,
        @Param("capacityUnit") CapacityUnit capacityUnit,
        Pageable pageable
    );
}
