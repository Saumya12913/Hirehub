package com.hirehub.repository;
import com.hirehub.entity.Employer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmployerRepository extends JpaRepository<Employer, Long> {
    Optional<Employer> findByEmail(String email);
    List<Employer> findByCompanyNameContainingIgnoreCase(String company);
    List<Employer> findByVerifiedEmployer(boolean verified);
}
