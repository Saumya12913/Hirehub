package com.hirehub.service;

import com.hirehub.entity.OfferLetter;
import com.hirehub.repository.OfferLetterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OfferLetterService {

    @Autowired OfferLetterRepository repo;

    public List<OfferLetter> getAll()                         { return repo.findAll(); }
    public Optional<OfferLetter> getById(Long id)             { return repo.findById(id); }
    public OfferLetter save(OfferLetter o)                    { return repo.save(o); }
    public void delete(Long id)                               { repo.deleteById(id); }

    public List<OfferLetter> getBySeeker(Long seekerId)       { return repo.findBySeekerId(seekerId); }
    public List<OfferLetter> getByEmployer(Long employerId)   { return repo.findByEmployerId(employerId); }
    public List<OfferLetter> getByStatus(String status)       { return repo.findByOfferStatus(status); }

    public OfferLetter accept(Long id) {
        OfferLetter o = repo.findById(id).orElseThrow(() -> new RuntimeException("Offer letter not found"));
        o.accept();
        return repo.save(o);
    }

    public OfferLetter reject(Long id) {
        OfferLetter o = repo.findById(id).orElseThrow(() -> new RuntimeException("Offer letter not found"));
        o.reject();
        return repo.save(o);
    }
}
