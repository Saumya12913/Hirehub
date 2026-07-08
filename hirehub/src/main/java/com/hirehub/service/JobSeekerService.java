package com.hirehub.service;

import com.hirehub.entity.JobSeeker;
import com.hirehub.repository.JobSeekerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class JobSeekerService {

    @Autowired JobSeekerRepository repo;

    public List<JobSeeker> getAll()                        { return repo.findAll(); }
    public Optional<JobSeeker> getById(Long id)            { return repo.findById(id); }
    public Optional<JobSeeker> getByEmail(String email)    { return repo.findByEmail(email); }
    public JobSeeker save(JobSeeker s)                     { return repo.save(s); }

    public JobSeeker update(Long id, JobSeeker data) {
        JobSeeker existing = repo.findById(id).orElseThrow(() -> new RuntimeException("JobSeeker not found"));
        existing.setName(data.getName());
        existing.setPhone(data.getPhone());
        existing.setAddress(data.getAddress());
        existing.setQualification(data.getQualification());
        existing.setSkills(data.getSkills());
        existing.setExperienceYears(data.getExperienceYears());
        existing.setExpectedSalary(data.getExpectedSalary());
        existing.setPreferredLocation(data.getPreferredLocation());
        existing.setAvailabilityStatus(data.getAvailabilityStatus());
        existing.setPortfolioLink(data.getPortfolioLink());
        existing.setCurrentDesignation(data.getCurrentDesignation());
        existing.setCurrentCompany(data.getCurrentCompany());
        existing.setCertifications(data.getCertifications());
        existing.setLanguages(data.getLanguages());
        return repo.save(existing);
    }

    public void delete(Long id)                            { repo.deleteById(id); }

    public List<JobSeeker> getAvailable() {
        return repo.findByAvailabilityStatus("Actively Looking");
    }

    public List<JobSeeker> sortByRating() {
        List<JobSeeker> all = repo.findAll();
        all.sort(Comparator.comparingDouble(JobSeeker::getRating).reversed());
        return all;
    }

    public List<JobSeeker> getBySkill(String skill) {
        return repo.findBySkillsContainingIgnoreCase(skill);
    }

    public List<JobSeeker> getByQualification(String qualification) {
        return repo.findByQualification(qualification);
    }

    public JobSeeker changePassword(Long id, String newPassword) {
        JobSeeker s = repo.findById(id).orElseThrow(() -> new RuntimeException("JobSeeker not found"));
        s.setPassword(newPassword);
        return repo.save(s);
    }
}
