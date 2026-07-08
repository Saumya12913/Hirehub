package com.hirehub.controller;

import com.hirehub.entity.Job;
import com.hirehub.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired JobService service;

    @GetMapping
    public List<Job> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Job create(@Valid @RequestBody Job j) { return service.save(j); }

    @PutMapping("/{id}")
    public Job update(@PathVariable Long id, @RequestBody Job j) { return service.update(id, j); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public Job updateStatus(@PathVariable Long id, @RequestParam String status) {
        return service.updateStatus(id, status);
    }

    @GetMapping("/filter")
    public List<Job> filterByStatus(@RequestParam String status) { return service.filterByStatus(status); }

    @GetMapping("/employer/{employerId}")
    public List<Job> getByEmployer(@PathVariable Long employerId) { return service.getByEmployer(employerId); }

    @GetMapping("/search")
    public List<Job> search(@RequestParam String keyword) { return service.search(keyword); }

    @GetMapping("/category")
    public List<Job> filterByCategory(@RequestParam String category) { return service.filterByCategory(category); }
}
