package com.devconnect.DevConnect.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications",
        uniqueConstraints = @UniqueConstraint(name = "uk_notification_entry", columnNames = "entry_id"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User recipient;

    // Unique: the database itself refuses a second decision notification.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entry_id")
    private Entry entry;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private boolean seen;

    protected Notification() {}

    public Notification(User recipient, Entry entry, String message) {
        this.recipient = recipient;
        this.entry = entry;
        this.message = message;
    }

    public void markSeen() { this.seen = true; }

    public Long getId() { return id; }
    public User getRecipient() { return recipient; }
    public Entry getEntry() { return entry; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isSeen() { return seen; }
}