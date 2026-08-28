package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.dto.AddressRequest;
import com.eyano.sokobackendspringboot.entities.Address;
import com.eyano.sokobackendspringboot.services.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public ResponseEntity<List<Address>> getAddresses(@AuthenticationPrincipal User user) {
        List<Address> addresses = addressService.getAddressesByUser(user);
        return ResponseEntity.ok(addresses);
    }

    @PostMapping
    public ResponseEntity<Address> createAddress(
            @RequestBody AddressRequest addressRequest,
            @AuthenticationPrincipal User user) {
        Address address = addressService.createAddress(addressRequest, user);
        return new ResponseEntity<>(address, HttpStatus.CREATED);
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<Address> updateAddress(
            @PathVariable UUID addressId,
            @RequestBody AddressRequest addressRequest,
            @AuthenticationPrincipal User user) {
        Address address = addressService.updateAddress(addressId, addressRequest, user);
        return ResponseEntity.ok(address);
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable UUID addressId,
            @AuthenticationPrincipal User user) {
        addressService.deleteAddress(addressId, user);
        return ResponseEntity.noContent().build();
    }
}
