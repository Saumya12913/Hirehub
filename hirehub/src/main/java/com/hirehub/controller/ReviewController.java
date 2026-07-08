package com.hirehub.controller;

import com.hirehub.entity.Review;
import com.hirehub.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired ReviewService service;

    @GetMapping
    public List<Review> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Review create(@RequestBody Review r) { return service.save(r); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/seeker/{seekerId}")
    public List<Review> getBySeeker(@PathVariable Long seekerId) { return service.getBySeeker(seekerId); }

    @GetMapping("/employer/{employerId}")
    public List<Review> getByEmployer(@PathVariable Long employerId) { return service.getByEmployer(employerId); }

    @GetMapping("/job/{jobId}")
    public List<Review> getByJob(@PathVariable Long jobId) { return service.getByJob(jobId); }
}
