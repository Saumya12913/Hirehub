package com.hirehub.service;

import com.hirehub.entity.Job;
import com.hirehub.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    @Autowired JobRepository repo;

    public List<Job> getAll()                         { return repo.findAll(); }
    public Optional<Job> getById(Long id)             { return repo.findById(id); }
    public Job save(Job j)                            { return repo.save(j); }

    public Job update(Long id, Job data) {
        Job existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        existing.setTitle(data.getTitle());
        existing.setDescription(data.getDescription());
        existing.setSalary(data.getSalary());
        existing.setLocation(data.getLocation());
        existing.setJobType(data.getJobType());
        existing.setWorkMode(data.getWorkMode());
        existing.setCategory(data.getCategory());
        existing.setRequiredQualification(data.getRequiredQualification());
        existing.setRequiredExperience(data.getRequiredExperience());
        existing.setSkills(data.getSkills());
        existing.setOpenings(data.getOpenings());
        existing.setPriority(data.getPriority());
        existing.setClosingDate(data.getClosingDate());
        existing.setRemarks(data.getRemarks());
        return repo.save(existing);
    }

    public void delete(Long id)                       { repo.deleteById(id); }

    public Job updateStatus(Long id, String status) {
        Job j = repo.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        j.setStatus(status);
        if ("Closed".equalsIgnoreCase(status)) j.closeJob();
        return repo.save(j);
    }

    public List<Job> filterByStatus(String status)    { return repo.findByStatus(status); }

    public List<Job> getByEmployer(Long employerId)   { return repo.findByEmployerId(employerId); }

    public List<Job> search(String keyword) {
        return repo.findByTitleContainingIgnoreCaseOrCompanyNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
                keyword, keyword, keyword);
    }

    public List<Job> filterByCategory(String category) { return repo.findByCategory(category); }
}
