package com.example.contactapi.controller;

import com.example.contactapi.model.Contact;
import com.example.contactapi.security.TokenValidator;
import com.example.contactapi.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    @Autowired
    private ContactService contactService;

    @Autowired
    private TokenValidator tokenValidator;

    @GetMapping(value = "/{phoneNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Contact> getContactByPhoneNumber(
            @RequestHeader("Authorization") String authorization,
            @PathVariable String phoneNumber) {

        // Token format: "Bearer valid-token"
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Mono.error(new UnauthorizedException("Missing or invalid Authorization header"));
        }

        String token = authorization.substring(7);
        if (!tokenValidator.isValid(token)) {
            return Mono.error(new UnauthorizedException("Invalid token"));
        }

        return contactService.getContactByPhoneNumber(phoneNumber)
                .switchIfEmpty(Mono.error(new NotFoundException("No contact found for phone number: " + phoneNumber)));
    }
}
