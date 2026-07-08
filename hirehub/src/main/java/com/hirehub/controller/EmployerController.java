package com.hirehub.controller;

import com.hirehub.entity.Employer;
import com.hirehub.service.EmployerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employers")
public class EmployerController {

    @Autowired EmployerService service;

    @GetMapping
    public List<Employer> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Employer> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Employer create(@Valid @RequestBody Employer e) { return service.save(e); }

    @PutMapping("/{id}")
    public Employer update(@PathVariable Long id, @RequestBody Employer e) { return service.update(id, e); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<Employer> searchByCompany(@RequestParam String company) { return service.searchByCompany(company); }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds) {
        return service.getByEmail(creds.get("email"))
                .filter(e -> e.getPassword().equals(creds.get("password")))
                .map(e -> ResponseEntity.ok((Object) e))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }

    @PatchMapping("/{id}/password")
    public Employer changePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.changePassword(id, body.get("password"));
    }
}
