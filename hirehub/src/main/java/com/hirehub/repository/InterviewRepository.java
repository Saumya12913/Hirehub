package com.hirehub.repository;
import com.hirehub.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findBySeekerId(Long seekerId);
    List<Interview> findByEmployerId(Long employerId);
    List<Interview> findByApplicationId(Long applicationId);
    List<Interview> findByInterviewStatus(String status);
}
