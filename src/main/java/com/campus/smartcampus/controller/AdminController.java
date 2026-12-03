package com.campus.smartcampus.controller;

import com.campus.smartcampus.exception.ResourceUnavailableException;
import com.campus.smartcampus.model.*;
import com.campus.smartcampus.repository.BookingRepository;
import com.campus.smartcampus.repository.ResourceRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ResourceRepository resourceRepo;
    private final BookingRepository bookingRepo;

    public AdminController(ResourceRepository resourceRepo, BookingRepository bookingRepo) {
        this.resourceRepo = resourceRepo;
        this.bookingRepo = bookingRepo;
    }

    @PostMapping("/resources")
    public CampusResource addResource(@RequestBody Map<String, String> body) {
        String type = body.get("type");
        String name = body.get("name");
        String location = body.get("location");
        int capacity = Integer.parseInt(body.getOrDefault("capacity", "10"));
        String desc = body.getOrDefault("description", "");

        CampusResource resource = switch (type) {
            case "SEMINAR_HALL" -> new SeminarHall(name, location, capacity, desc);
            case "COMPUTER_LAB" -> new ComputerLab(name, location, capacity, desc);
            case "LAB_EQUIPMENT" -> new LabEquipment(name, location, capacity, desc);
            default -> throw new ResourceUnavailableException("Unknown resource type: " + type);
        };
        return resourceRepo.save(resource);
    }

    @PutMapping("/resources/{id}/toggle")
    public CampusResource toggleResource(@PathVariable Long id) {
        CampusResource r = resourceRepo.findById(id)
                .orElseThrow(() -> new ResourceUnavailableException("Resource not found."));
        r.setActive(!r.isActive());
        return resourceRepo.save(r);
    }

    @DeleteMapping("/resources/{id}")
    public Map<String, String> deleteResource(@PathVariable Long id) {
        resourceRepo.deleteById(id);
        return Map.of("message", "Resource deleted.");
    }

    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    @PutMapping("/bookings/{id}/approve")
    public Booking approveBooking(@PathVariable Long id) {
        Booking b = bookingRepo.findById(id)
                .orElseThrow(() -> new ResourceUnavailableException("Booking not found."));
        b.approve();
        return bookingRepo.save(b);
    }

    @PutMapping("/bookings/{id}/reject")
    public Booking rejectBooking(@PathVariable Long id) {
        Booking b = bookingRepo.findById(id)
                .orElseThrow(() -> new ResourceUnavailableException("Booking not found."));
        b.reject();
        return bookingRepo.save(b);
    }
}
