package com.hirehub.controller;

import com.hirehub.entity.OfferLetter;
import com.hirehub.service.OfferLetterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/offer-letters")
public class OfferLetterController {

    @Autowired OfferLetterService service;

    @GetMapping
    public List<OfferLetter> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<OfferLetter> getById(@PathVariable Long id) {
        return service.getById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public OfferLetter create(@Valid @RequestBody OfferLetter o) { return service.save(o); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }

    @GetMapping("/seeker/{seekerId}")
    public List<OfferLetter> getBySeeker(@PathVariable Long seekerId) { return service.getBySeeker(seekerId); }

    @GetMapping("/employer/{employerId}")
    public List<OfferLetter> getByEmployer(@PathVariable Long employerId) { return service.getByEmployer(employerId); }

    @PatchMapping("/{id}/accept")
    public OfferLetter accept(@PathVariable Long id) { return service.accept(id); }

    @PatchMapping("/{id}/reject")
    public OfferLetter reject(@PathVariable Long id) { return service.reject(id); }
}
