package com.hirehub.repository;
import com.hirehub.entity.JobSeeker;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JobSeekerRepository extends JpaRepository<JobSeeker, Long> {
    Optional<JobSeeker> findByEmail(String email);
    List<JobSeeker> findByAvailabilityStatus(String status);
    List<JobSeeker> findByQualification(String qualification);
    List<JobSeeker> findBySkillsContainingIgnoreCase(String skill);
}
