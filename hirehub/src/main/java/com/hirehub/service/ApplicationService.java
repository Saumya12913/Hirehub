package com.hirehub.service;

import com.hirehub.entity.Application;
import com.hirehub.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    @Autowired ApplicationRepository repo;

    public List<Application> getAll()                          { return repo.findAll(); }
    public Optional<Application> getById(Long id)              { return repo.findById(id); }
    public Application save(Application a)                     { return repo.save(a); }
    public void delete(Long id)                                { repo.deleteById(id); }

    public List<Application> getByJob(Long jobId)              { return repo.findByJobId(jobId); }
    public List<Application> getBySeeker(Long seekerId)        { return repo.findBySeekerId(seekerId); }
    public List<Application> getByEmployer(Long employerId)    { return repo.findByEmployerId(employerId); }
    public List<Application> getByStatus(String status)        { return repo.findByStatus(status); }

    public boolean alreadyApplied(Long seekerId, Long jobId) {
        return repo.existsBySeekerIdAndJobId(seekerId, jobId);
    }

    public Application updateStatus(Long id, String status) {
        Application a = repo.findById(id).orElseThrow(() -> new RuntimeException("Application not found"));
        switch (status.toLowerCase()) {
            case "shortlisted"  -> a.shortlist();
            case "rejected"     -> a.reject();
            case "hired"        -> a.hire();
            default             -> a.setStatus(status);
        }
        return repo.save(a);
    }

    public Application approve(Long id) {
        Application a = repo.findById(id).orElseThrow(() -> new RuntimeException("Application not found"));
        a.hire();
        return repo.save(a);
    }
}
