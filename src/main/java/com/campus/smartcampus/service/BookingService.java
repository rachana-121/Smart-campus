package com.campus.smartcampus.service;

import com.campus.smartcampus.exception.*;
import com.campus.smartcampus.model.*;
import com.campus.smartcampus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepo;
    private final ResourceRepository resourceRepo;
    private final WaitlistRepository waitlistRepo;

    public BookingService(BookingRepository bookingRepo, ResourceRepository resourceRepo, WaitlistRepository waitlistRepo) {
        this.bookingRepo = bookingRepo;
        this.resourceRepo = resourceRepo;
        this.waitlistRepo = waitlistRepo;
    }

    @Transactional
    public Booking createBooking(User user, Long resourceId, LocalDateTime start, LocalDateTime end, String purpose) {
        CampusResource resource = resourceRepo.findById(resourceId)
                .orElseThrow(() -> new ResourceUnavailableException("Resource not found with ID: " + resourceId));

        if (!resource.isActive()) {
            throw new ResourceUnavailableException(resource.getName() + " is currently deactivated by Admin.");
        }

        if (end.isBefore(start) || end.isEqual(start)) {
            throw new InvalidDurationException("End time must be after start time.");
        }

        // Polymorphism in action: each subclass defines its own max hours
        long hours = Duration.between(start, end).toHours();
        if (hours > resource.getMaxBookingHours()) {
            throw new InvalidDurationException(
                resource.getResourceType() + " '" + resource.getName() + "' allows a maximum of " +
                resource.getMaxBookingHours() + " hour(s) per booking."
            );
        }

        // Overlap check
        List<Booking> overlaps = bookingRepo.findOverlappingBookings(resourceId, start, end);
        if (!overlaps.isEmpty()) {
            throw new BookingConflictException(
                "Slot already booked for " + resource.getName() + ". You can join the FCFS Waitlist instead!"
            );
        }

        // Polymorphism: LabEquipment requires Admin approval; Halls & Labs confirm instantly
        String initialStatus = resource.requiresAdminApproval() ? "PENDING_APPROVAL" : "CONFIRMED";
        Booking booking = new Booking(user, resource, start, end, initialStatus, purpose);
        return bookingRepo.save(booking);
    }

    @Transactional
    public WaitlistEntry joinWaitlist(User user, Long resourceId, LocalDateTime start, LocalDateTime end, String purpose) {
        CampusResource resource = resourceRepo.findById(resourceId)
                .orElseThrow(() -> new ResourceUnavailableException("Resource not found."));
        WaitlistEntry entry = new WaitlistEntry(user, resource, start, end, purpose);
        return waitlistRepo.save(entry);
    }

    @Transactional
    public String cancelBookingAndPromoteWaitlist(Long bookingId, User requester) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceUnavailableException("Booking not found."));

        if (!booking.getUser().getId().equals(requester.getId()) && !"ADMIN".equals(requester.getRole())) {
            throw new ResourceUnavailableException("You are not authorized to cancel this booking.");
        }

        booking.cancel();
        bookingRepo.save(booking);

        // FCFS Waitlist Promotion: check earliest entry for this resource
        List<WaitlistEntry> queue = waitlistRepo.findByResourceIdOrderByCreatedAtAsc(booking.getResource().getId());
        for (WaitlistEntry entry : queue) {
            List<Booking> conflicts = bookingRepo.findOverlappingBookings(
                    entry.getResource().getId(), entry.getStartTime(), entry.getEndTime());
            if (conflicts.isEmpty()) {
                String status = entry.getResource().requiresAdminApproval() ? "PENDING_APPROVAL" : "CONFIRMED";
                Booking promoted = new Booking(
                        entry.getUser(), entry.getResource(),
                        entry.getStartTime(), entry.getEndTime(),
                        status, entry.getPurpose() + " (Promoted from FCFS Waitlist)"
                );
                bookingRepo.save(promoted);
                waitlistRepo.delete(entry);
                return "Booking cancelled! " + entry.getUser().getName() + " was automatically promoted from the FCFS Waitlist.";
            }
        }
        return "Booking cancelled successfully.";
    }
}
