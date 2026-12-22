package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Dtos.UserResponse;
import com.devconnect.DevConnect.dto.ReviewDtos.*;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ReviewService {
    private final ReviewAssignmentRepository assignments;
    private final EntryRepository entries;
    private final UserRepository users;
    private final CurrentUser currentUser;

    public ReviewService(ReviewAssignmentRepository assignments, EntryRepository entries,
                         UserRepository users, CurrentUser currentUser) {
        this.assignments = assignments;
        this.entries = entries;
        this.users = users;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> reviewers() {
        return users.findAll().stream().filter(u -> u.getRole() == Role.REVIEWER).map(UserResponse::of).toList();
    }

    public AssignmentResponse assign(Long entryId, Long reviewerId) {
        Entry entry = organizerEntry(entryId);
        if (entry.getStatus() == EntryStatus.DRAFT) throw ApiException.conflict("Only submitted films can be assigned");
        if (entry.isPublished()) throw ApiException.conflict("The decision is already published");
        User reviewer = users.findById(reviewerId).orElseThrow(() -> ApiException.notFound("Reviewer"));
        if (reviewer.getRole() != Role.REVIEWER) throw ApiException.badRequest("That user is not a reviewer");
        if (assignments.existsByEntryIdAndReviewerId(entryId, reviewerId)) {
            throw ApiException.conflict("This reviewer is already assigned to this entry");
        }
        return AssignmentResponse.of(assignments.save(new ReviewAssignment(entry, reviewer)));
    }

    public List<AssignmentResponse> forEntry(Long entryId) {
        organizerEntry(entryId);
        return assignments.findByEntryIdOrderById(entryId).stream().map(AssignmentResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewItem> mine() {
        return assignments.findByReviewerIdOrderById(currentUser.get().getId()).stream()
                .map(ReviewItem::of).toList();
    }

    public ReviewItem score(Long entryId, ScoreRequest r) {
        // Lock the entry first so a score cannot slip in while the decision is being published.
        Entry entry = entries.findForUpdate(entryId).orElseThrow(() -> ApiException.notFound("Entry"));
        ReviewAssignment a = assignments.findByEntryIdAndReviewerId(entryId, currentUser.get().getId())
                .orElseThrow(ApiException::forbidden);
        if (entry.isPublished()) throw ApiException.conflict("Scores are frozen after publication");
        if (a.getScore() != null) throw ApiException.conflict("A score is already recorded for this assignment");
        a.record(r.score(), r.notes());
        return ReviewItem.of(a);
    }

    /** Locks the entry and checks that the organizer owns its festival. */
    private Entry organizerEntry(Long id) {
        Entry entry = entries.findForUpdate(id).orElseThrow(() -> ApiException.notFound("Entry"));
        if (!entry.getFestival().getOrganizer().getId().equals(currentUser.get().getId())) {
            throw ApiException.forbidden();
        }
        return entry;
    }
}