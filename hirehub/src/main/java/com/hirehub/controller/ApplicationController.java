package com.hirehub.controller;

import com.hirehub.entity.Application;
import com.hirehub.service.ApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired ApplicationService service;

    @GetMapping
    public List<Application> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Application create(@Valid @RequestBody Application a) { return service.save(a); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/job/{jobId}")
    public List<Application> getByJob(@PathVariable Long jobId) { return service.getByJob(jobId); }

    @GetMapping("/seeker/{seekerId}")
    public List<Application> getBySeeker(@PathVariable Long seekerId) { return service.getBySeeker(seekerId); }

    @GetMapping("/employer/{employerId}")
    public List<Application> getByEmployer(@PathVariable Long employerId) { return service.getByEmployer(employerId); }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> alreadyApplied(
            @RequestParam Long seekerId, @RequestParam Long jobId) {
        boolean applied = service.alreadyApplied(seekerId, jobId);
        return ResponseEntity.ok(Map.of("applied", applied));
    }

    @PatchMapping("/{id}/status")
    public Application updateStatus(@PathVariable Long id, @RequestParam String status) {
        return service.updateStatus(id, status);
    }

    @PatchMapping("/{id}/approve")
    public Application approve(@PathVariable Long id) { return service.approve(id); }
}
