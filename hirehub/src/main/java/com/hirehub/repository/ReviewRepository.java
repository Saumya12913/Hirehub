package com.hirehub.repository;
import com.hirehub.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySeekerId(Long seekerId);
    List<Review> findByEmployerId(Long employerId);
    List<Review> findByJobId(Long jobId);
}
