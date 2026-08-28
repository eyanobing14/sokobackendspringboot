package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.dto.AddressRequest;
import com.eyano.sokobackendspringboot.entities.Address;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import com.eyano.sokobackendspringboot.repositories.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    public List<Address> getAddressesByUser(User user) {
        return addressRepository.findByUser(user);
    }

    public Address createAddress(AddressRequest addressRequest, User user) {
        Address address = Address.builder()
                .street(addressRequest.getStreet())
                .city(addressRequest.getCity())
                .state(addressRequest.getState())
                .zipCode(addressRequest.getZipCode())
                .phoneNumber(addressRequest.getPhoneNumber())
                .user(user)
                .build();
        return addressRepository.save(address);
    }

    public Address updateAddress(UUID addressId, AddressRequest addressRequest, User user) {
        Address address = addressRepository.findById(addressId)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        address.setStreet(addressRequest.getStreet());
        address.setCity(addressRequest.getCity());
        address.setState(addressRequest.getState());
        address.setZipCode(addressRequest.getZipCode());
        address.setPhoneNumber(addressRequest.getPhoneNumber());

        return addressRepository.save(address);
    }

    public void deleteAddress(UUID addressId, User user) {
        Address address = addressRepository.findById(addressId)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        addressRepository.delete(address);
    }
}
