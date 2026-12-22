package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.model.EntryStatus;
import com.devconnect.DevConnect.model.ReviewStatus;
import com.devconnect.DevConnect.service.EntryService;
import com.devconnect.DevConnect.service.FestivalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/festivals")
public class FestivalController {
    private final FestivalService festivals;
    private final EntryService entries;

    public FestivalController(FestivalService festivals, EntryService entries) {
        this.festivals = festivals;
        this.entries = entries;
    }

    @GetMapping
    public List<FestivalResponse> list() { return festivals.list(); }

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER')")
    @ResponseStatus(HttpStatus.CREATED)
    public FestivalResponse create(@Valid @RequestBody FestivalRequest r) { return festivals.create(r); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public FestivalResponse update(@PathVariable Long id, @Valid @RequestBody FestivalRequest r) {
        return festivals.update(id, r);
    }

    @GetMapping("/{id}/entries")
    @PreAuthorize("hasRole('ORGANIZER')")
    public List<EntryResponse> entries(@PathVariable Long id,
                                       @RequestParam(required = false) String category,
                                       @RequestParam(required = false) EntryStatus status,
                                       @RequestParam(required = false) ReviewStatus reviewStatus) {
        return entries.search(id, category, status, reviewStatus);
    }
}