package com.hirehub.repository;
import com.hirehub.entity.OfferLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OfferLetterRepository extends JpaRepository<OfferLetter, Long> {
    List<OfferLetter> findBySeekerId(Long seekerId);
    List<OfferLetter> findByEmployerId(Long employerId);
    List<OfferLetter> findByOfferStatus(String status);
}
