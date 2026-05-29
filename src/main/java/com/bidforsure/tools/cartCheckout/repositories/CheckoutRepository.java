package com.bidforsure.tools.cartCheckout.repositories;

import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderProjection;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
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
        cd.order_id          AS orderId,
        cd.duration          AS duration,
        c.location           AS location,
        cd.checkout_status   AS checkoutStatus,
        cd.total_amount_pay  AS totalAmountPay,
        cd.created_date      AS createdDate,
        cd.first_name        AS firstName,
        cd.last_name         AS lastName,
        cd.phone_number      AS phoneNumber,
        cd.gst_pan           AS gstPan,
        cd.jobsite_address   AS jobsiteAddress,
        cd.pin_code          AS pinCode,
        cd.city              AS city,
        cd.state             AS state,
        cd.email             AS email,
        cd.rental_charge     AS rentalCharge,
        cd.totalgst          AS totalgst,
        cd.sub_total         AS subTotal,
        p.id                 AS productId,
        p.name               AS productName,
        pi.product_image_id  AS icon
    FROM checkout_details cd
    JOIN cart c ON c.cart_id = ANY(cd.cart_ids)
    JOIN product p ON p.id = c.product_id
    LEFT JOIN LATERAL (
        SELECT product_image_id
        FROM product_images
        WHERE product_id = p.id
        LIMIT 1
    ) pi ON true
    WHERE cd.user_id = :userId
      AND c.is_checkout = true
    ORDER BY cd.created_date DESC
    """, nativeQuery = true)
    List<OrderProjection> findAllOrdersByUserId(@Param("userId") Long userId);

}
