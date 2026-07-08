package com.hirehub.repository;
import com.hirehub.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByStatus(String status);
    List<Job> findByEmployerId(Long employerId);
    List<Job> findByTitleContainingIgnoreCaseOrCompanyNameContainingIgnoreCaseOrLocationContainingIgnoreCase(
        String title, String company, String location);
    List<Job> findByCategory(String category);
    List<Job> findByRequiredQualification(String qualification);
}
