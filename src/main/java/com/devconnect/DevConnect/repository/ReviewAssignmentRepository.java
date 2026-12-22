package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.ReviewAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReviewAssignmentRepository extends JpaRepository<ReviewAssignment, Long> {
    boolean existsByEntryIdAndReviewerId(Long entryId, Long reviewerId);
    Optional<ReviewAssignment> findByEntryIdAndReviewerId(Long entryId, Long reviewerId);
    List<ReviewAssignment> findByEntryIdOrderById(Long entryId);
    List<ReviewAssignment> findByReviewerIdOrderById(Long reviewerId);
}