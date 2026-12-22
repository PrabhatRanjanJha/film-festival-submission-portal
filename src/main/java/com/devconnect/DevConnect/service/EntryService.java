package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.security.CurrentUser;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class EntryService {
    public record Poster(Resource resource, String contentType) {}

    private final EntryRepository entries;
    private final FestivalRepository festivals;
    private final ReviewAssignmentRepository assignments;
    private final FestivalService festivalService;
    private final PosterStorage posters;
    private final CurrentUser currentUser;

    public EntryService(EntryRepository entries, FestivalRepository festivals,
                        ReviewAssignmentRepository assignments, FestivalService festivalService,
                        PosterStorage posters, CurrentUser currentUser) {
        this.entries = entries;
        this.festivals = festivals;
        this.assignments = assignments;
        this.festivalService = festivalService;
        this.posters = posters;
        this.currentUser = currentUser;
    }

    public EntryResponse create(CreateEntryRequest r) {
        Festival festival = festivals.findById(r.festivalId())
                .orElseThrow(() -> ApiException.notFound("Festival"));
        requireOpen(festival);
        Entry entry = new Entry(festival, currentUser.get());
        entry.edit(r.title(), r.category(), r.synopsis(), r.screeningUrl());
        return EntryResponse.of(entries.save(entry), false);
    }

    public EntryResponse update(Long id, UpdateEntryRequest r) {
        Entry entry = ownDraft(id);
        entry.edit(r.title(), r.category(), r.synopsis(), r.screeningUrl());
        return EntryResponse.of(entry, false);
    }

    public EntryResponse attachPoster(Long id, MultipartFile file) {
        Entry entry = ownDraft(id);
        PosterStorage.Stored stored = posters.save(file);
        entry.attachPoster(stored.file(), stored.contentType());
        return EntryResponse.of(entry, false);
    }

    public EntryResponse submit(Long id) {
        Entry entry = ownDraft(id);
        requireOpen(entry.getFestival());
        if (entry.getPosterFile() == null) throw ApiException.conflict("Attach a poster before submitting");
        entry.submit();
        return EntryResponse.of(entry, false);
    }

    @Transactional(readOnly = true)
    public List<EntryResponse> mine() {
        return entries.findByFilmmakerIdOrderById(currentUser.get().getId()).stream()
                .map(e -> EntryResponse.of(e, false)).toList();
    }

    @Transactional(readOnly = true)
    public EntryResponse get(Long id) {
        Entry entry = visible(id);
        return EntryResponse.of(entry, currentUser.get().getRole() == Role.ORGANIZER);
    }

    @Transactional(readOnly = true)
    public Poster poster(Long id) {
        Entry entry = visible(id);
        if (entry.getPosterFile() == null) throw ApiException.notFound("Poster");
        return new Poster(posters.load(entry.getPosterFile()), entry.getPosterContentType());
    }

    @Transactional(readOnly = true)
    public List<EntryResponse> search(Long festivalId, String category, EntryStatus status, ReviewStatus reviewStatus) {
        festivalService.owned(festivalId);
        String cat = category == null || category.isBlank() ? null : category.toLowerCase(Locale.ROOT);
        return entries.search(festivalId, cat, status, reviewStatus == null ? null : reviewStatus.name())
                .stream().map(e -> EntryResponse.of(e, true)).toList();
    }

    /** Ownership rule for reading a single entry, per role. */
    private Entry visible(Long id) {
        Entry entry = entries.findById(id).orElseThrow(() -> ApiException.notFound("Entry"));
        User user = currentUser.get();
        boolean allowed = switch (user.getRole()) {
            case FILMMAKER -> entry.getFilmmaker().getId().equals(user.getId());
            case ORGANIZER -> entry.getStatus() != EntryStatus.DRAFT
                    && entry.getFestival().getOrganizer().getId().equals(user.getId());
            case REVIEWER -> assignments.existsByEntryIdAndReviewerId(id, user.getId());
        };
        if (!allowed) throw ApiException.forbidden();
        return entry;
    }

    private Entry ownDraft(Long id) {
        Entry entry = entries.findForUpdate(id).orElseThrow(() -> ApiException.notFound("Entry"));
        if (!entry.getFilmmaker().getId().equals(currentUser.get().getId())) throw ApiException.forbidden();
        if (entry.getStatus() != EntryStatus.DRAFT) throw ApiException.conflict("Entry is frozen after submission");
        return entry;
    }

    private void requireOpen(Festival festival) {
        if (Instant.now().isAfter(festival.getSubmissionDeadline())) {
            throw ApiException.conflict("The submission deadline has passed");
        }
    }
}