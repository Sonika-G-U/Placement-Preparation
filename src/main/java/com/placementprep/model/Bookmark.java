package com.placementprep.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Join entity linking a User to a saved InterviewExperience.
 * Enforces uniqueness so a user cannot bookmark the same experience twice.
 */
@Entity
@Table(
    name = "bookmarks",
    uniqueConstraints = @UniqueConstraint(name = "uk_user_experience", columnNames = {"user_id", "experience_id"})
)
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "experience_id", nullable = false)
    private InterviewExperience experience;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Bookmark() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public InterviewExperience getExperience() { return experience; }
    public void setExperience(InterviewExperience experience) { this.experience = experience; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
