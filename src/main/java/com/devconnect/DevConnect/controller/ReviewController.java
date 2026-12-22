package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Dtos.UserResponse;
import com.devconnect.DevConnect.dto.ReviewDtos.*;
import com.devconnect.DevConnect.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ReviewController {
    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) { this.reviews = reviews; }

    @GetMapping("/api/users/reviewers")
    @PreAuthorize("hasRole('ORGANIZER')")
    public List<UserResponse> reviewers() { return reviews.reviewers(); }

    @PostMapping("/api/entries/{id}/assignments")
    @PreAuthorize("hasRole('ORGANIZER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest r) {
        return reviews.assign(id, r.reviewerId());
    }

    @GetMapping("/api/entries/{id}/assignments")
    @PreAuthorize("hasRole('ORGANIZER')")
    public List<AssignmentResponse> assignments(@PathVariable Long id) { return reviews.forEntry(id); }

    @GetMapping("/api/reviewer/assignments")
    @PreAuthorize("hasRole('REVIEWER')")
    public List<ReviewItem> mine() { return reviews.mine(); }

    @PutMapping("/api/reviewer/entries/{entryId}/score")
    @PreAuthorize("hasRole('REVIEWER')")
    public ReviewItem score(@PathVariable Long entryId, @Valid @RequestBody ScoreRequest r) {
        return reviews.score(entryId, r);
    }
}