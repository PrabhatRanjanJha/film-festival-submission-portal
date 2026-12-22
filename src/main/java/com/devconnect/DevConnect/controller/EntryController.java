package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.service.EntryService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/entries")
public class EntryController {
    private final EntryService entries;

    public EntryController(EntryService entries) { this.entries = entries; }

    @PostMapping
    @PreAuthorize("hasRole('FILMMAKER')")
    @ResponseStatus(HttpStatus.CREATED)
    public EntryResponse create(@Valid @RequestBody CreateEntryRequest r) { return entries.create(r); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FILMMAKER')")
    public EntryResponse update(@PathVariable Long id, @Valid @RequestBody UpdateEntryRequest r) {
        return entries.update(id, r);
    }

    @PostMapping(value = "/{id}/poster", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('FILMMAKER')")
    public EntryResponse poster(@PathVariable Long id, @RequestPart("file") MultipartFile file) {
        return entries.attachPoster(id, file);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('FILMMAKER')")
    public EntryResponse submit(@PathVariable Long id) { return entries.submit(id); }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('FILMMAKER')")
    public List<EntryResponse> mine() { return entries.mine(); }

    @GetMapping("/{id}")
    public EntryResponse get(@PathVariable Long id) { return entries.get(id); }

    @GetMapping("/{id}/poster")
    public ResponseEntity<Resource> getPoster(@PathVariable Long id) {
        EntryService.Poster p = entries.poster(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(p.contentType())).body(p.resource());
    }
}