package com.bidforsure.tools.cartCheckout.Mapper;


import com.bidforsure.tools.cartCheckout.models.BuyerDetailsDto;
import com.bidforsure.tools.cartCheckout.models.Cart;
import com.bidforsure.tools.cartCheckout.models.CheckoutDetails;
import com.bidforsure.tools.cartCheckout.models.OrderResponseDto;
import com.bidforsure.tools.cartCheckout.models.PaymentDetailsDto;
import com.bidforsure.tools.cartCheckout.models.ProductDetailsDto;
import com.bidforsure.tools.products.models.Product;
import com.bidforsure.tools.utils.DateDurationUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class OrderMapper {

    public OrderResponseDto toOrderResponse(
        CheckoutDetails checkout,
        List<Cart> carts,
        Map<Long, Product> productMap
    ) {

        OrderResponseDto response =
            new OrderResponseDto();

        setMainDetails(
            response,
            checkout,
            carts
        );

        response.setProductDetails(
            mapProductDetails(
                carts,
                productMap
            )
        );

        response.setBuyerDetails(
            mapBuyerDetails(checkout)
        );

        response.setPaymentDetails(
            mapPaymentDetails(checkout)
        );

        return response;
    }

    private void setMainDetails(
        OrderResponseDto response,
        CheckoutDetails checkout,
        List<Cart> carts
    ) {

        response.setOrderId(
            checkout.getOrderId()
        );

        response.setLocation(
            checkout.getCity()
                + ", "
                + checkout.getState()
        );

        response.setOrderDate(
            DateDurationUtil.formatDate(
                checkout.getCreatedDate()
            )
        );

        response.setStatus(
            checkout.getCheckoutStatus()
        );

        response.setAmount(
            checkout.getTotalAmountPay()
        );

        String duration =
            checkout.getDuration();

        if (!carts.isEmpty()) {

            Cart firstCart = carts.get(0);

            duration =
                DateDurationUtil.calculateDuration(
                    firstCart.getStartDate(),
                    firstCart.getEndDate(),
                    duration
                );
        }

        response.setDuration(duration);
    }

    private List<ProductDetailsDto> mapProductDetails(
        List<Cart> carts,
        Map<Long, Product> productMap
    ) {

        List<ProductDetailsDto> productDetails =
            new ArrayList<>();

        for (Cart cart : carts) {

            Product product =
                productMap.get(
                    cart.getProductId()
                );

            if (product == null) {
                continue;
            }

            ProductDetailsDto dto =
                new ProductDetailsDto();

            dto.setProductId(
                product.getId()
            );

            dto.setProductName(
                product.getName()
            );

            if (product.getImages() != null
                && !product.getImages().isEmpty()) {

                dto.setIcon(
                    product.getImages()
                        .get(0)
                        .getProductImageId()
                );
            }

            productDetails.add(dto);
        }

        return productDetails;
    }

    private BuyerDetailsDto mapBuyerDetails(
        CheckoutDetails checkout
    ) {

        BuyerDetailsDto buyer =
            new BuyerDetailsDto();

        buyer.setFirstName(
            checkout.getFirstName()
        );

        buyer.setLastName(
            checkout.getLastName()
        );

        buyer.setPhoneNumber(
            checkout.getPhoneNumber()
        );

        buyer.setGstNumber(
            checkout.getGstPan()
        );

        buyer.setJobsiteAddress(
            checkout.getJobsiteAddress()
        );

        buyer.setPinCode(
            checkout.getPinCode()
        );

        buyer.setCity(
            checkout.getCity()
        );

        buyer.setState(
            checkout.getState()
        );

        buyer.setEmail(
            checkout.getEmail()
        );

        return buyer;
    }

    private PaymentDetailsDto mapPaymentDetails(
        CheckoutDetails checkout
    ) {

        PaymentDetailsDto payment =
            new PaymentDetailsDto();

        payment.setRentalCharges(
            checkout.getRentalCharge()
        );

        payment.setGst(
            checkout.getTotalGST()
        );

        payment.setTotal(
            checkout.getTotalAmountPay()
        );

        return payment;
    }
}
