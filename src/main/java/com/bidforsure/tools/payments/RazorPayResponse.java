package com.bidforsure.tools.payments;

import lombok.*;

import java.util.ArrayList;

@Data
public class RazorPayResponse {
    public String account_id;
    public ArrayList<String> contains;
    public int created_at;
    public String entity;
    public String event;
    public Payload payload;


    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class AcquirerData{
        public Object transaction_id;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Customer{
        public String contact;
        public String name;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Entity{
        public int amount;
        public int amount_due;
        public int amount_paid;
        public int attempts;
        public Object checkout;
        public int created_at;
        public String currency;
        public Object description;
        public String entity;
        public String id;
        public Notes notes;
        public Object offer_id;
        public String receipt;
        public String status;
        public AcquirerData acquirer_data;
        public int amount_refunded;
        public int amount_transferred;
        public Object bank;
        public int base_amount;
        public boolean captured;
        public Object card;
        public Object card_id;
        public String contact;
        public String email;
        public Object error_code;
        public Object error_description;
        public Object error_reason;
        public Object error_source;
        public Object error_step;
        public int fee;
        public String fee_bearer;
        public boolean international;
        public Object invoice_id;
        public String method;
        public String order_id;
        public Object refund_status;
        public int tax;
        public Object vpa;
        public String wallet;
        public boolean accept_partial;
        public String callback_method;
        public String callback_url;
        public int cancelled_at;
        public Customer customer;
        public int expire_by;
        public int expired_at;
        public int first_min_partial_amount;
        public Notify notify;
        public String reference_id;
        public boolean reminder_enable;
        public Reminders reminders;
        public String short_url;
        public int updated_at;
        public boolean upi_link;
        public String user_id;
        public boolean whatsapp_link;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Notes{
        public String policy_name;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Notify{
        public boolean email;
        public boolean sms;
        public boolean whatsapp;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Order{
        public Entity entity;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Payload{
        public Order order;
        public Payment payment;
        public PaymentLink payment_link;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Payment{
        public Entity entity;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class PaymentLink{
        public Entity entity;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class Reminders{
        public String status;
    }
}
