package com.hirehub.controller;

import com.hirehub.entity.JobSeeker;
import com.hirehub.service.JobSeekerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seekers")
public class JobSeekerController {

    @Autowired JobSeekerService service;

    @GetMapping
    public List<JobSeeker> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<JobSeeker> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public JobSeeker create(@Valid @RequestBody JobSeeker s) { return service.save(s); }

    @PutMapping("/{id}")
    public JobSeeker update(@PathVariable Long id, @RequestBody JobSeeker s) { return service.update(id, s); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/available")
    public List<JobSeeker> getAvailable() { return service.getAvailable(); }

    @GetMapping("/sort/rating")
    public List<JobSeeker> sortByRating() { return service.sortByRating(); }

    @GetMapping("/skill")
    public List<JobSeeker> bySkill(@RequestParam String skill) { return service.getBySkill(skill); }

    @GetMapping("/qualification")
    public List<JobSeeker> byQualification(@RequestParam String qualification) {
        return service.getByQualification(qualification);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        return service.getByEmail(creds.get("email"))
                .filter(s -> s.getPassword().equals(creds.get("password")))
                .map(s -> ResponseEntity.ok((Object) s))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }

    @PatchMapping("/{id}/password")
    public JobSeeker changePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.changePassword(id, body.get("password"));
    }

    // Expose jobs for public browsing (no auth needed)
    @GetMapping("/jobs")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("HireHub API is online");
    }
}
