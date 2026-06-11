package com.bidforsure.tools.cartCheckout.Mapper;

import com.bidforsure.tools.cartCheckout.models.OrderProjection;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class OrderMapper {

    public List<OrderResponseDto> mapToOrderList(List<OrderProjection> rows) {
        Map<String, OrderResponseDto> orderMap = new LinkedHashMap<>();

        for (OrderProjection row : rows) {
            String checkoutKey = String.valueOf(row.getCheckoutId());
            orderMap.computeIfAbsent(checkoutKey, id -> buildOrderDto(row));
            orderMap.get(checkoutKey).getProductDetails().add(buildProductDto(row));
        }

        return new ArrayList<>(orderMap.values());
    }

    private OrderResponseDto buildOrderDto(OrderProjection row) {
        OrderResponseDto order = new OrderResponseDto();
        order.setCheckoutId(row.getCheckoutId());
        order.setOrderId(row.getOrderId());
        order.setDuration(row.getDuration());
        order.setLocation(row.getCity() + ", " + row.getState());
        order.setStatus(row.getCheckoutStatus());
        double rentalCharges = row.getRentalCharge() != null ? row.getRentalCharge() : 0.0;
        double gst = row.getTotalGst() != null ? row.getTotalGst() : 0.0;
        order.setAmount(rentalCharges + gst);
        order.setOrderDate(row.getCreatedDate());
        order.setBuyerDetails(buildBuyerDto(row));
        order.setPaymentDetails(buildPaymentDto(row));
        order.setProductDetails(new ArrayList<>());
        return order;
    }

    private OrderResponseDto.BuyerDetails buildBuyerDto(OrderProjection row) {
        OrderResponseDto.BuyerDetails buyer = new OrderResponseDto.BuyerDetails();
        buyer.setFirstName(row.getFirstName());
        buyer.setLastName(row.getLastName());
        buyer.setPhoneNumber(row.getPhoneNumber());
        buyer.setGstNumber(row.getGst());
        buyer.setJobsiteAddress(row.getJobsiteAddress());
        buyer.setPinCode(row.getPinCode());
        buyer.setCity(row.getCity());
        buyer.setState(row.getState());
        buyer.setEmail(row.getEmail());
        return buyer;
    }

    private OrderResponseDto.PaymentDetails buildPaymentDto(OrderProjection row) {
        OrderResponseDto.PaymentDetails payment = new OrderResponseDto.PaymentDetails();
        double rentalCharges = row.getRentalCharge() != null ? row.getRentalCharge() : 0.0;
        double gst = row.getTotalGst() != null ? row.getTotalGst() : 0.0;
        payment.setRentalCharges(rentalCharges);
        payment.setGst(gst);
        // Estimated total = rental + GST (not total_amount_pay, which stores partial/payment-link amount)
        payment.setTotal(rentalCharges + gst);
        return payment;
    }

    private OrderResponseDto.ProductDetails buildProductDto(OrderProjection row) {
        OrderResponseDto.ProductDetails product = new OrderResponseDto.ProductDetails();
        product.setProductId(row.getProductId());
        product.setProductName(row.getProductName());
        return product;
    }
}
