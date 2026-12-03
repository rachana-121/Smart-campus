package com.campus.smartcampus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "resource_id")
    private CampusResource resource;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String status; // CONFIRMED, PENDING_APPROVAL, REJECTED, CANCELLED

    private String purpose;

    public Booking() {}

    public Booking(User user, CampusResource resource, LocalDateTime startTime, LocalDateTime endTime, String status, String purpose) {
        this.user = user;
        this.resource = resource;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.purpose = purpose;
    }

    // Encapsulated state transitions (great OOP talking point!)
    public void cancel() { this.status = "CANCELLED"; }
    public void approve() { this.status = "CONFIRMED"; }
    public void reject() { this.status = "REJECTED"; }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public CampusResource getResource() { return resource; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public String getPurpose() { return purpose; }
}
