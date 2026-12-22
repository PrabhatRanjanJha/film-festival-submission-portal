package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Dtos.EntryResponse;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DecisionService {
    private final EntryRepository entries;
    private final NotificationRepository notifications;
    private final CurrentUser currentUser;

    public DecisionService(EntryRepository entries, NotificationRepository notifications, CurrentUser currentUser) {
        this.entries = entries;
        this.notifications = notifications;
        this.currentUser = currentUser;
    }

    public EntryResponse shortlist(Long id) {
        Entry entry = locked(id);
        requireUnpublished(entry);
        if (entry.getStatus() != EntryStatus.SUBMITTED) throw ApiException.conflict("Only a submitted entry can be shortlisted");
        entry.shortlist();
        return EntryResponse.of(entry, true);
    }

    public EntryResponse decide(Long id, Decision decision) {
        Entry entry = locked(id);
        requireUnpublished(entry);
        if (entry.getStatus() == EntryStatus.DRAFT) throw ApiException.conflict("A draft cannot receive a decision");
        if (decision == Decision.SELECTED && entry.getStatus() != EntryStatus.SHORTLISTED) {
            throw ApiException.conflict("Shortlist the entry before selecting it");
        }
        entry.decide(decision);
        return EntryResponse.of(entry, true);
    }

    /**
     * One transaction: publication and notification are saved together or not at all.
     * Idempotent: the row lock makes a repeat call wait, then see publishedAt and do nothing.
     */
    public EntryResponse publish(Long id) {
        Entry entry = locked(id);
        if (entry.isPublished()) return EntryResponse.of(entry, true);
        if (entry.getDecision() == null) throw ApiException.conflict("Record a decision before publishing");
        entry.publish();
        notifications.save(new Notification(entry.getFilmmaker(), entry,
                "Decision for \"" + entry.getTitle() + "\": " + entry.getDecision()));
        return EntryResponse.of(entry, true);
    }

    private Entry locked(Long id) {
        Entry entry = entries.findForUpdate(id).orElseThrow(() -> ApiException.notFound("Entry"));
        if (!entry.getFestival().getOrganizer().getId().equals(currentUser.get().getId())) {
            throw ApiException.forbidden();
        }
        return entry;
    }

    private void requireUnpublished(Entry entry) {
        if (entry.isPublished()) throw ApiException.conflict("The decision is already published");
    }
}