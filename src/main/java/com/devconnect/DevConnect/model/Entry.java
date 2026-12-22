package com.devconnect.DevConnect.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "entries")
public class Entry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Festival festival;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User filmmaker;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category;

    @Column(length = 2000)
    private String synopsis;

    @Column(nullable = false, length = 500)
    private String screeningUrl;

    private String posterFile;
    private String posterContentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryStatus status = EntryStatus.DRAFT;

    // The decision and its publication are tracked separately.
    @Enumerated(EnumType.STRING)
    private Decision decision;

    private Instant publishedAt;

    @Version
    private Long version;

    protected Entry() {}

    public Entry(Festival festival, User filmmaker) {
        this.festival = festival;
        this.filmmaker = filmmaker;
    }

    public void edit(String title, String category, String synopsis, String screeningUrl) {
        this.title = title;
        this.category = category;
        this.synopsis = synopsis;
        this.screeningUrl = screeningUrl;
    }

    public void attachPoster(String file, String contentType) {
        this.posterFile = file;
        this.posterContentType = contentType;
    }

    public void submit() { this.status = EntryStatus.SUBMITTED; }
    public void shortlist() { this.status = EntryStatus.SHORTLISTED; }
    public void decide(Decision decision) { this.decision = decision; }
    public void publish() { this.publishedAt = Instant.now(); }
    public boolean isPublished() { return publishedAt != null; }

    public Long getId() { return id; }
    public Festival getFestival() { return festival; }
    public User getFilmmaker() { return filmmaker; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getSynopsis() { return synopsis; }
    public String getScreeningUrl() { return screeningUrl; }
    public String getPosterFile() { return posterFile; }
    public String getPosterContentType() { return posterContentType; }
    public EntryStatus getStatus() { return status; }
    public Decision getDecision() { return decision; }
    public Instant getPublishedAt() { return publishedAt; }
}