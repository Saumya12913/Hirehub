package com.hirehub.service;

import com.hirehub.entity.Employer;
import com.hirehub.repository.EmployerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployerService {

    @Autowired EmployerRepository repo;

    public List<Employer> getAll()                         { return repo.findAll(); }
    public Optional<Employer> getById(Long id)             { return repo.findById(id); }
    public Optional<Employer> getByEmail(String email)     { return repo.findByEmail(email); }
    public Employer save(Employer e)                       { return repo.save(e); }

    public Employer update(Long id, Employer data) {
        Employer existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Employer not found"));
        existing.setName(data.getName());
        existing.setPhone(data.getPhone());
        existing.setAddress(data.getAddress());
        existing.setCompanyName(data.getCompanyName());
        existing.setCompanyType(data.getCompanyType());
        existing.setWebsite(data.getWebsite());
        existing.setDesignation(data.getDesignation());
        existing.setGstNumber(data.getGstNumber());
        existing.setCountry(data.getCountry());
        existing.setTimezone(data.getTimezone());
        existing.setSupportEmail(data.getSupportEmail());
        existing.setSupportPhone(data.getSupportPhone());
        existing.setSubscriptionPlan(data.getSubscriptionPlan());
        return repo.save(existing);
    }

    public void delete(Long id)                            { repo.deleteById(id); }

    public List<Employer> searchByCompany(String company) {
        return repo.findByCompanyNameContainingIgnoreCase(company);
    }

    public Employer changePassword(Long id, String newPassword) {
        Employer e = repo.findById(id).orElseThrow(() -> new RuntimeException("Employer not found"));
        e.setPassword(newPassword);
        return repo.save(e);
    }
}
