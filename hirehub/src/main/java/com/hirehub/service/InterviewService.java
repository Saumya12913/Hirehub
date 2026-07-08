package com.hirehub.service;

import com.hirehub.entity.Interview;
import com.hirehub.repository.InterviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InterviewService {

    @Autowired InterviewRepository repo;

    public List<Interview> getAll()                         { return repo.findAll(); }
    public Optional<Interview> getById(Long id)             { return repo.findById(id); }
    public Interview save(Interview i)                      { return repo.save(i); }
    public void delete(Long id)                             { repo.deleteById(id); }

    public Interview update(Long id, Interview data) {
        Interview existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Interview not found"));
        existing.setInterviewDate(data.getInterviewDate());
        existing.setInterviewTime(data.getInterviewTime());
        existing.setMode(data.getMode());
        existing.setVenue(data.getVenue());
        existing.setNotes(data.getNotes());
        existing.setRound(data.getRound());
        existing.setInterviewStatus(data.getInterviewStatus());
        existing.setRemarks(data.getRemarks());
        return repo.save(existing);
    }

    public List<Interview> getBySeeker(Long seekerId)       { return repo.findBySeekerId(seekerId); }
    public List<Interview> getByEmployer(Long employerId)   { return repo.findByEmployerId(employerId); }
    public List<Interview> getByApplication(Long appId)     { return repo.findByApplicationId(appId); }

    public Interview complete(Long id, String result) {
        Interview i = repo.findById(id).orElseThrow(() -> new RuntimeException("Interview not found"));
        i.complete(result);
        return repo.save(i);
    }

    public Interview cancel(Long id) {
        Interview i = repo.findById(id).orElseThrow(() -> new RuntimeException("Interview not found"));
        i.cancel();
        return repo.save(i);
    }
}
