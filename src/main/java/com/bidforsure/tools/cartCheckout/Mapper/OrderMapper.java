package com.bidforsure.tools.cartCheckout.Mapper;


import com.bidforsure.tools.cartCheckout.models.*;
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
            orderMap.computeIfAbsent(row.getOrderId(), id -> buildOrderDto(row));
            orderMap.get(row.getOrderId()).getProductDetails().add(buildProductDto(row));
        }

        return new ArrayList<>(orderMap.values());
    }

    private OrderResponseDto buildOrderDto(OrderProjection row) {
        OrderResponseDto o = new OrderResponseDto();
        o.setOrderId(row.getOrderId());
        o.setDuration(row.getDuration());
        o.setLocation(row.getCity() + ", " + row.getState());
        o.setStatus(row.getCheckoutStatus());
        o.setAmount(row.getTotalAmountPay());
        o.setOrderDate(row.getCreatedDate());
        o.setBuyerDetails(buildBuyerDto(row));
        o.setPaymentDetails(buildPaymentDto(row));
        o.setProductDetails(new ArrayList<>());
        return o;
    }

    private BuyerDetailsDto buildBuyerDto(OrderProjection row) {
        BuyerDetailsDto buyer = new BuyerDetailsDto();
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

    private PaymentDetailsDto buildPaymentDto(OrderProjection row) {
        PaymentDetailsDto payment = new PaymentDetailsDto();
        payment.setRentalCharges(row.getRentalCharge());
        payment.setGst(row.getTotalGst());
        payment.setTotal(row.getTotalAmountPay());
        return payment;
    }

    private ProductDetailsDto buildProductDto(OrderProjection row) {
        ProductDetailsDto product = new ProductDetailsDto();
        product.setProductId(row.getProductId());
        product.setProductName(row.getProductName());
        product.setIcon(row.getProductImageId());
        product.setCategories(row.getCategories());
        product.setSubcategories(row.getSubcategories());
        return product;
    }
}
