package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerRequestDTO;
import com.example.customerservice.dto.CustomerResponseDTO;
import com.example.customerservice.dto.LoginRequestDTO;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.exception.EmailAlreadyExistsException;
import com.example.customerservice.exception.InvalidCredentialsException;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository repository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponseDTO register(CustomerRequestDTO request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }
        Customer customer = new Customer(request.fullName(), email,
            passwordEncoder.encode(request.password()));
        return CustomerResponseDTO.from(repository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO findById(Long id) {
        return CustomerResponseDTO.from(repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> findAll() {
        return repository.findAll().stream().map(CustomerResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDTO login(LoginRequestDTO request) {
        Customer customer = repository.findByEmail(normalizeEmail(request.email()))
            .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), customer.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return CustomerResponseDTO.from(customer);
    }

    @Transactional
    public CustomerResponseDTO update(Long id, CustomerRequestDTO request) {
        Customer customer = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(id));
        String email = normalizeEmail(request.email());
        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new EmailAlreadyExistsException();
        }
        customer.setFullName(request.fullName());
        customer.setEmail(email);
        customer.setPassword(passwordEncoder.encode(request.password()));
        return CustomerResponseDTO.from(repository.save(customer));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(id));
        repository.delete(customer);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
