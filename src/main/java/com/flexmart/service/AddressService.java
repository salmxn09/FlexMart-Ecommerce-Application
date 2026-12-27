package com.flexmart.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.flexmart.dto.AddressRequest;
import com.flexmart.dto.AddressResponse;
import com.flexmart.entity.Address;
import com.flexmart.entity.User;
import com.flexmart.repository.AddressRepository;
import com.flexmart.repository.UserRepository;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository) {

        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // Get logged-in customer
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    // Check address ownership
    private Address getOwnedAddress(Long id, Long userId) {

        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Address not found"));
    }

    // Set one address as default
    private void makeDefault(Long userId, Address selectedAddress) {

        List<Address> addresses =
                addressRepository.findByUserIdAndDefaultAddressTrue(userId);

        for (Address address : addresses) {
            address.setDefaultAddress(false);
        }

        selectedAddress.setDefaultAddress(true);
        addressRepository.saveAll(addresses);
        addressRepository.save(selectedAddress);
    }

    // Convert entity to response DTO
    private AddressResponse convertToResponse(Address address) {

        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getCity(),
                address.getState(),
                address.getPincode(),
                address.getAddressType(),
                address.isDefaultAddress());
    }

    // Add address
    @Transactional
    public AddressResponse addAddress(
            AddressRequest request, String email) {

        User user = getUser(email);

        Address address = new Address();

        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setAddressType(request.getAddressType());
        address.setUser(user);

        boolean firstAddress =
                addressRepository.findByUserId(user.getId()).isEmpty();

        address.setDefaultAddress(false);

        address = addressRepository.save(address);

        if (firstAddress || request.isDefaultAddress()) {
            makeDefault(user.getId(), address);
        }

        return convertToResponse(address);
    }

    // View all customer addresses
    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses(String email) {

        User user = getUser(email);

        return addressRepository.findByUserId(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Update address
    @Transactional
    public AddressResponse updateAddress(
            Long id, AddressRequest request, String email) {

        User user = getUser(email);

        Address address = getOwnedAddress(id, user.getId());

        address.setFullName(request.getFullName());
        address.setPhone(request.getPhone());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setAddressType(request.getAddressType());

        addressRepository.save(address);

        if (request.isDefaultAddress()) {
            makeDefault(user.getId(), address);
        }

        return convertToResponse(address);
    }

    // Delete address
    @Transactional
    public void deleteAddress(Long id, String email) {

        User user = getUser(email);

        Address address = getOwnedAddress(id, user.getId());

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        if (wasDefault) {

            List<Address> remaining =
                    addressRepository.findByUserId(user.getId());

            if (!remaining.isEmpty()) {
                makeDefault(user.getId(), remaining.get(0));
            }
        }
    }

    // Set default address
    @Transactional
    public AddressResponse setDefaultAddress(
            Long id, String email) {

        User user = getUser(email);

        Address address = getOwnedAddress(id, user.getId());

        makeDefault(user.getId(), address);

        return convertToResponse(address);
    }
}