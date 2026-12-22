package com.devconnect.DevConnect.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "review_assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_entry_reviewer", columnNames = {"entry_id", "reviewer_id"}))
public class ReviewAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id")
    private Entry entry;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    private Integer score;

    @Column(length = 2000)
    private String notes;

    private Instant scoredAt;

    protected ReviewAssignment() {}

    public ReviewAssignment(Entry entry, User reviewer) {
        this.entry = entry;
        this.reviewer = reviewer;
    }

    public void record(int score, String notes) {
        this.score = score;
        this.notes = notes;
        this.scoredAt = Instant.now();
    }

    public Long getId() { return id; }
    public Entry getEntry() { return entry; }
    public User getReviewer() { return reviewer; }
    public Integer getScore() { return score; }
    public String getNotes() { return notes; }
    public Instant getScoredAt() { return scoredAt; }
}