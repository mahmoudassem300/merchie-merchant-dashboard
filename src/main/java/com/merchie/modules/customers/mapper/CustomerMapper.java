package com.merchie.modules.customers.mapper;

import com.merchie.api.model.Address;
import com.merchie.api.model.CustomerDetail;
import com.merchie.api.model.CustomerSummary;
import com.merchie.api.model.UpdateCustomerRequest;
import com.merchie.modules.customers.entity.CustomerAddressEntity;
import com.merchie.modules.customers.entity.CustomerEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts customer entities to the generated API models and applies request DTOs
 * onto entities. {@code city}/{@code country} on the summary and the {@code fullName}
 * are derived from the loaded address book, so mapping must happen inside the
 * service transaction (the address collection is lazy).
 */
@Component
public class CustomerMapper {

    public CustomerSummary toSummary(CustomerEntity c) {
        CustomerAddressEntity primary = primaryAddress(c);
        return new CustomerSummary()
                .id(c.getId())
                .email(c.getEmail())
                .phone(c.getPhone())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .fullName(fullName(c))
                .acceptsMarketing(c.isAcceptsMarketing())
                .tags(new ArrayList<>(c.getTags()))
                .totalOrders(c.getTotalOrders())
                .totalSpent(c.getTotalSpent())
                .city(primary != null ? primary.getCity() : null)
                .country(primary != null ? primary.getCountry() : null)
                .createdAt(c.getCreatedAt());
    }

    public CustomerDetail toDetail(CustomerEntity c) {
        CustomerAddressEntity primary = primaryAddress(c);
        return new CustomerDetail()
                .id(c.getId())
                .email(c.getEmail())
                .phone(c.getPhone())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .fullName(fullName(c))
                .acceptsMarketing(c.isAcceptsMarketing())
                .tags(new ArrayList<>(c.getTags()))
                .totalOrders(c.getTotalOrders())
                .totalSpent(c.getTotalSpent())
                .city(primary != null ? primary.getCity() : null)
                .country(primary != null ? primary.getCountry() : null)
                .createdAt(c.getCreatedAt())
                .notes(c.getNotes())
                .addresses(c.getAddresses().stream().map(this::toAddress).toList())
                .updatedAt(c.getUpdatedAt());
    }

    public Address toAddress(CustomerAddressEntity a) {
        return new Address()
                .firstName(a.getFirstName())
                .lastName(a.getLastName())
                .address1(a.getAddress1())
                .address2(a.getAddress2())
                .city(a.getCity())
                .country(a.getCountry())
                .countryCode(a.getCountryCode())
                .postalCode(a.getPostalCode())
                .phone(a.getPhone());
    }

    /** Applies the non-null fields of an update request onto the entity (partial update). */
    public void applyUpdate(CustomerEntity c, UpdateCustomerRequest req) {
        if (req.getFirstName() != null) {
            c.setFirstName(req.getFirstName());
        }
        if (req.getLastName() != null) {
            c.setLastName(req.getLastName());
        }
        if (req.getEmail() != null) {
            c.setEmail(req.getEmail());
        }
        if (req.getPhone() != null) {
            c.setPhone(req.getPhone());
        }
        if (req.getTags() != null) {
            c.setTags(new ArrayList<>(req.getTags()));
        }
        if (req.getNotes() != null) {
            c.setNotes(req.getNotes());
        }
        if (req.getAcceptsMarketing() != null) {
            c.setAcceptsMarketing(req.getAcceptsMarketing());
        }
    }

    // ---- helpers -------------------------------------------------------------

    private CustomerAddressEntity primaryAddress(CustomerEntity c) {
        List<CustomerAddressEntity> addresses = c.getAddresses();
        return addresses.isEmpty() ? null : addresses.get(0);
    }

    private String fullName(CustomerEntity c) {
        String first = c.getFirstName() != null ? c.getFirstName().trim() : "";
        String last = c.getLastName() != null ? c.getLastName().trim() : "";
        String full = (first + " " + last).trim();
        return full.isEmpty() ? null : full;
    }
}
