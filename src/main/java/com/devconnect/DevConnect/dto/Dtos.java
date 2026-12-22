package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.*;
import jakarta.validation.constraints.*;
import java.time.Instant;

/** All request and response bodies. Entities are never returned directly. */
public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(min = 8, max = 64) String password) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record UserResponse(Long id, String name, String email, Role role) {
        public static UserResponse of(User u) {
            return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole());
        }
    }

    public record TokenResponse(String token, UserResponse user) {}

    public record FestivalRequest(@NotBlank @Size(max = 200) String name,
                                  @NotNull @Future Instant submissionDeadline) {}

    public record FestivalResponse(Long id, String name, Instant submissionDeadline) {
        public static FestivalResponse of(Festival f) {
            return new FestivalResponse(f.getId(), f.getName(), f.getSubmissionDeadline());
        }
    }

    public record CreateEntryRequest(
            @NotNull Long festivalId,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 50) String category,
            @Size(max = 2000) String synopsis,
            @NotBlank @Size(max = 500) @Pattern(regexp = "^https?://\\S+$", message = "must be an http(s) URL") String screeningUrl) {}

    public record UpdateEntryRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 50) String category,
            @Size(max = 2000) String synopsis,
            @NotBlank @Size(max = 500) @Pattern(regexp = "^https?://\\S+$", message = "must be an http(s) URL") String screeningUrl) {}

    public record EntryResponse(Long id, Long festivalId, String title, String category, String synopsis,
                                String screeningUrl, boolean hasPoster, EntryStatus status,
                                Decision decision, Instant publishedAt) {
        /** showUnpublished is true only for organizers. */
        public static EntryResponse of(Entry e, boolean showUnpublished) {
            boolean visible = showUnpublished || e.isPublished();
            return new EntryResponse(e.getId(), e.getFestival().getId(), e.getTitle(), e.getCategory(),
                    e.getSynopsis(), e.getScreeningUrl(), e.getPosterFile() != null, e.getStatus(),
                    visible ? e.getDecision() : null, e.getPublishedAt());
        }
    }
}