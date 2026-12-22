package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Dtos.EntryResponse;
import com.devconnect.DevConnect.dto.ReviewDtos.*;
import com.devconnect.DevConnect.service.DecisionService;
import com.devconnect.DevConnect.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class DecisionController {
    private final DecisionService decisions;
    private final NotificationService notifications;

    public DecisionController(DecisionService decisions, NotificationService notifications) {
        this.decisions = decisions;
        this.notifications = notifications;
    }

    @PostMapping("/api/entries/{id}/shortlist")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EntryResponse shortlist(@PathVariable Long id) { return decisions.shortlist(id); }

    @PutMapping("/api/entries/{id}/decision")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EntryResponse decide(@PathVariable Long id, @Valid @RequestBody DecisionRequest r) {
        return decisions.decide(id, r.decision());
    }

    @PostMapping("/api/entries/{id}/publish")
    @PreAuthorize("hasRole('ORGANIZER')")
    public EntryResponse publish(@PathVariable Long id) { return decisions.publish(id); }

    @GetMapping("/api/notifications")
    public List<NotificationResponse> notifications() { return notifications.mine(); }

    @PostMapping("/api/notifications/{id}/read")
    public NotificationResponse read(@PathVariable Long id) { return notifications.markSeen(id); }
}