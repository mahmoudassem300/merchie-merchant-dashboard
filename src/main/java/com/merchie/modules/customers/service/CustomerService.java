package com.merchie.modules.customers.service;

import com.merchie.api.model.CustomerDetail;
import com.merchie.api.model.CustomerSummary;
import com.merchie.api.model.UpdateCustomerRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.csv.CsvWriter;
import com.merchie.modules.customers.entity.CustomerAddressEntity;
import com.merchie.modules.customers.entity.CustomerEntity;
import com.merchie.modules.customers.mapper.CustomerMapper;
import com.merchie.modules.customers.repository.CustomerRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Customer business logic against the current tenant's database. Entity⇄DTO
 * conversion is delegated to {@link CustomerMapper} and performed inside these
 * transactions, so the lazy address book loads safely before the result leaves
 * the service.
 */
@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final CustomerMapper mapper;

    public CustomerService(CustomerRepository customers, CustomerMapper mapper) {
        this.customers = customers;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<CustomerSummary> list(int page, int size, String search, String sortBy, String sortDir,
                                      Double minSpent, Double maxSpent) {
        Pageable pageable = PageRequest.of(page, size, buildSort(sortBy, sortDir));
        String searchValue = (search != null && !search.isBlank()) ? search.trim().toLowerCase() : null;
        Specification<CustomerEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (searchValue != null) {
                String like = "%" + searchValue + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(root.get("email"), "")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("firstName"), "")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("lastName"), "")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("phone"), "")), like)));
            }
            if (minSpent != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalSpent"), minSpent));
            }
            if (maxSpent != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalSpent"), maxSpent));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return customers.findAll(spec, pageable).map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public CustomerDetail get(UUID id) {
        return mapper.toDetail(find(id));
    }

    @Transactional
    public CustomerDetail update(UUID id, UpdateCustomerRequest req) {
        CustomerEntity c = find(id);
        mapper.applyUpdate(c, req);
        return mapper.toDetail(c);
    }

    /** Throws {@code 404} if the customer does not exist (used by the orders sub-resource). */
    @Transactional(readOnly = true)
    public void requireExists(UUID id) {
        if (!customers.existsById(id)) {
            throw BusinessException.notFound("Customer not found: " + id);
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv() {
        CsvWriter csv = new CsvWriter().row("id", "email", "firstName", "lastName", "phone",
                "totalOrders", "totalSpent", "city", "country", "createdAt");
        for (CustomerEntity c : customers.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))) {
            CustomerAddressEntity primary = c.getAddresses().isEmpty() ? null : c.getAddresses().get(0);
            csv.row(c.getId(), c.getEmail(), c.getFirstName(), c.getLastName(), c.getPhone(),
                    c.getTotalOrders(), c.getTotalSpent(),
                    primary != null ? primary.getCity() : "", primary != null ? primary.getCountry() : "",
                    c.getCreatedAt());
        }
        return csv.toBytes();
    }

    // ---- helpers -------------------------------------------------------------

    private CustomerEntity find(UUID id) {
        return customers.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Customer not found: " + id));
    }

    private Sort buildSort(String sortBy, String sortDir) {
        String property = switch (sortBy == null ? "" : sortBy) {
            case "totalSpent" -> "totalSpent";
            case "totalOrders" -> "totalOrders";
            case "lastName" -> "lastName";
            case "email" -> "email";
            default -> "createdAt";
        };
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }
}
