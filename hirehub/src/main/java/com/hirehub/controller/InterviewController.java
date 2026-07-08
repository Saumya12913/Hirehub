package com.hirehub.controller;

import com.hirehub.entity.Interview;
import com.hirehub.service.InterviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    @Autowired InterviewService service;

    @GetMapping
    public List<Interview> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Interview> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Interview create(@RequestBody Interview i) { return service.save(i); }

    @PutMapping("/{id}")
    public Interview update(@PathVariable Long id, @RequestBody Interview i) { return service.update(id, i); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/seeker/{seekerId}")
    public List<Interview> getBySeeker(@PathVariable Long seekerId) { return service.getBySeeker(seekerId); }

    @GetMapping("/employer/{employerId}")
    public List<Interview> getByEmployer(@PathVariable Long employerId) { return service.getByEmployer(employerId); }

    @GetMapping("/application/{appId}")
    public List<Interview> getByApplication(@PathVariable Long appId) { return service.getByApplication(appId); }

    @PatchMapping("/{id}/complete")
    public Interview complete(@PathVariable Long id, @RequestParam String result) {
        return service.complete(id, result);
    }

    @PatchMapping("/{id}/cancel")
    public Interview cancel(@PathVariable Long id) { return service.cancel(id); }
}
