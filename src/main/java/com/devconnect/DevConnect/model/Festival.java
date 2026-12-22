package com.devconnect.DevConnect.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "festivals")
public class Festival {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Instant submissionDeadline;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User organizer;

    protected Festival() {}

    public Festival(String name, Instant submissionDeadline, User organizer) {
        this.name = name;
        this.submissionDeadline = submissionDeadline;
        this.organizer = organizer;
    }

    public void update(String name, Instant submissionDeadline) {
        this.name = name;
        this.submissionDeadline = submissionDeadline;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Instant getSubmissionDeadline() { return submissionDeadline; }
    public User getOrganizer() { return organizer; }
}