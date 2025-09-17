package com.example.order_processing_service.dtos;

import lombok.Data;
import java.util.List;

@Data
public class OrderDto {
    private String orderId;
    private List<Item> itemList;
    private String customerId;
    private  Address shippingAddress;

    @Data
    public static class Address {
        private String street;
        private String city;
        private String state;
        private String zipCode;

        public String getStreet() {
            return street;
        }

        public void setStreet(String street) {
            this.street = street;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getZipCode() {
            return zipCode;
        }

        public void setZipCode(String zipCode) {
            this.zipCode = zipCode;
        }
    }
    @Data
    public static class Item {
        private String sku;
        private int newStock;
    }
}
