package com.flexmart.dto;

public class AddressResponse {

    private Long id;
    private String fullName;
    private String phone;
    private String addressLine;
    private String city;
    private String state;
    private String pincode;
    private String addressType;
    private boolean defaultAddress;

    public AddressResponse() {
    }

    public AddressResponse(
            Long id,
            String fullName,
            String phone,
            String addressLine,
            String city,
            String state,
            String pincode,
            String addressType,
            boolean defaultAddress) {

        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.addressLine = addressLine;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.addressType = addressType;
        this.defaultAddress = defaultAddress;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }

    public String getAddressType() {
        return addressType;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}