package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.Address;
import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.AddressRepository;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressRepository addressRepository;
    private final CurrentUserService currentUserService;

    public AddressController(AddressRepository addressRepository, CurrentUserService currentUserService) {
        this.addressRepository = addressRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<Address> getAddresses(HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        return addressRepository.findByUserId(user.getId());
    }

    @PostMapping
    public ResponseEntity<Address> createAddress(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        Address address = Address.builder()
                .user(user)
                .street(text(body.get("street")))
                .city(text(body.get("city")))
                .state(text(body.get("state")))
                .zipCode(text(body.get("zipCode")))
                .phoneNumber(text(body.get("phoneNumber")))
                .country(text(body.get("country")))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(addressRepository.save(address));
    }

    @PutMapping("/{id}")
    public Address updateAddress(@PathVariable UUID id, @RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Adresse introuvable"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action non autorisée");
        }
        if (body.get("street") != null) address.setStreet(text(body.get("street")));
        if (body.get("city") != null) address.setCity(text(body.get("city")));
        if (body.get("state") != null) address.setState(text(body.get("state")));
        if (body.get("zipCode") != null) address.setZipCode(text(body.get("zipCode")));
        if (body.get("phoneNumber") != null) address.setPhoneNumber(text(body.get("phoneNumber")));
        if (body.get("country") != null) address.setCountry(text(body.get("country")));
        return addressRepository.save(address);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable UUID id, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Adresse introuvable"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Action non autorisée");
        }
        addressRepository.delete(address);
        return ResponseEntity.noContent().build();
    }

    private String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }
}
