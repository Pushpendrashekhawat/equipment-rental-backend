package com.bidforsure.tools.cartCheckout.repositories;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CheckoutRepository extends JpaRepository<CheckoutDetails, Long> {
    List<CheckoutDetails> findByUserId(Long userId);

    @Query(value = """
    SELECT
        cd.checkout_id       AS checkoutId,
        cd.order_id          AS orderId,
        cd.duration          AS duration,
        cd.checkout_status   AS checkoutStatus,
        cd.total_amount_pay  AS totalAmountPay,
        cd.created_date      AS createdDate,
        cd.first_name        AS firstName,
        cd.last_name         AS lastName,
        cd.phone_number      AS phoneNumber,
        cd.gst_pan           AS gst,
        cd.jobsite_address   AS jobsiteAddress,
        cd.pin_code          AS pinCode,
        cd.city              AS city,
        cd.state             AS state,
        cd.email             AS email,
        cd.rental_charge     AS rentalCharge,
        cd.totalgst          AS totalGst,
        p.id                 AS productId,
        p.name               AS productName
    FROM checkout_details cd
    JOIN cart c ON c.cart_id = ANY(cd.cart_ids)
    JOIN product p ON p.id = c.product_id
    WHERE cd.user_id = :userId
      AND c.is_checkout = true
    ORDER BY cd.created_date DESC
    """, nativeQuery = true)
    List<OrderProjection> findAllOrdersByUserId(@Param("userId") Long userId);

}
