package com.hirehub.service;

import com.hirehub.entity.Review;
import com.hirehub.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired ReviewRepository repo;

    public List<Review> getAll()                       { return repo.findAll(); }
    public Optional<Review> getById(Long id)           { return repo.findById(id); }
    public Review save(Review r)                       { return repo.save(r); }
    public void delete(Long id)                        { repo.deleteById(id); }

    public List<Review> getBySeeker(Long seekerId)     { return repo.findBySeekerId(seekerId); }
    public List<Review> getByEmployer(Long employerId) { return repo.findByEmployerId(employerId); }
    public List<Review> getByJob(Long jobId)           { return repo.findByJobId(jobId); }
}
