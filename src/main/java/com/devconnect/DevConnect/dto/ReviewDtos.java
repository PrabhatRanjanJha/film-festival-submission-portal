package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.*;
import jakarta.validation.constraints.*;
import java.time.Instant;

public final class ReviewDtos {
    private ReviewDtos() {}

    public record AssignRequest(@NotNull Long reviewerId) {}

    /** Score scale: 1 (poor) to 10 (excellent). */
    public record ScoreRequest(@NotNull @Min(1) @Max(10) Integer score, @Size(max = 2000) String notes) {}

    public record DecisionRequest(@NotNull Decision decision) {}

    /** Organizer view. */
    public record AssignmentResponse(Long id, Long entryId, Long reviewerId, String reviewerName,
                                     Integer score, String notes, Instant scoredAt) {
        public static AssignmentResponse of(ReviewAssignment a) {
            return new AssignmentResponse(a.getId(), a.getEntry().getId(), a.getReviewer().getId(),
                    a.getReviewer().getName(), a.getScore(), a.getNotes(), a.getScoredAt());
        }
    }

    /** Reviewer view: no decision and no filmmaker details. */
    public record ReviewItem(Long entryId, String title, String category, String synopsis,
                             String screeningUrl, Integer score, String notes) {
        public static ReviewItem of(ReviewAssignment a) {
            Entry e = a.getEntry();
            return new ReviewItem(e.getId(), e.getTitle(), e.getCategory(), e.getSynopsis(),
                    e.getScreeningUrl(), a.getScore(), a.getNotes());
        }
    }

    public record NotificationResponse(Long id, Long entryId, String message, Instant createdAt, boolean seen) {
        public static NotificationResponse of(Notification n) {
            return new NotificationResponse(n.getId(), n.getEntry().getId(), n.getMessage(),
                    n.getCreatedAt(), n.isSeen());
        }
    }
}