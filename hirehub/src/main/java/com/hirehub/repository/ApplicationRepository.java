package com.hirehub.repository;
import com.hirehub.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobId(Long jobId);
    List<Application> findBySeekerId(Long seekerId);
    List<Application> findByEmployerId(Long employerId);
    List<Application> findByStatus(String status);
    boolean existsBySeekerIdAndJobId(Long seekerId, Long jobId);
}
