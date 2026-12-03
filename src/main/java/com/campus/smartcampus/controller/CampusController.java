
package com.campus.smartcampus.controller;

import com.campus.smartcampus.model.*;
import com.campus.smartcampus.repository.*;
import com.campus.smartcampus.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CampusController {

    private final ResourceRepository resourceRepo;
    private final BookingRepository bookingRepo;
    private final WaitlistRepository waitlistRepo;
    private final UserRepository userRepo;
    private final BookingService bookingService;

    public CampusController(ResourceRepository resourceRepo, BookingRepository bookingRepo,
                            WaitlistRepository waitlistRepo, UserRepository userRepo,
                            BookingService bookingService) {
        this.resourceRepo = resourceRepo;
        this.bookingRepo = bookingRepo;
        this.waitlistRepo = waitlistRepo;
        this.userRepo = userRepo;
        this.bookingService = bookingService;
    }

    @GetMapping("/resources")
    public List getAllResources() {
        List list = new ArrayList<>();
        for (CampusResource r : resourceRepo.findAll()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("name", r.getName());
            m.put("location", r.getLocation());
            m.put("capacity", r.getCapacity());
            m.put("description", r.getDescription());
            m.put("active", r.isActive());
            m.put("type", r.getResourceType());
            m.put("maxHours", r.getMaxBookingHours());
            m.put("requiresApproval", r.requiresAdminApproval());
            list.add(m);
        }
        return list;
    }

    @GetMapping("/bookings/my")
    public List<Booking> getMyBookings(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        return bookingRepo.findByUserIdOrderByStartTimeDesc(user.getId());
    }

    @PostMapping("/bookings")
    public Booking createBooking(@RequestBody Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        Long resourceId = Long.parseLong(body.get("resourceId"));
        LocalDateTime start = LocalDateTime.parse(body.get("startTime"));
        LocalDateTime end = LocalDateTime.parse(body.get("endTime"));
        String purpose = body.getOrDefault("purpose", "Academic Work");
        return bookingService.createBooking(user, resourceId, start, end, purpose);
    }

    @PostMapping("/bookings/{id}/cancel")
    public Map<String, String> cancelBooking(@PathVariable Long id, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        String msg = bookingService.cancelBookingAndPromoteWaitlist(id, user);
        return Map.of("message", msg);
    }

    @PostMapping("/waitlist")
    public WaitlistEntry joinWaitlist(@RequestBody Map<String, String> body, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        Long resourceId = Long.parseLong(body.get("resourceId"));
        LocalDateTime start = LocalDateTime.parse(body.get("startTime"));
        LocalDateTime end = LocalDateTime.parse(body.get("endTime"));
        String purpose = body.getOrDefault("purpose", "Waitlist Request");
        return bookingService.joinWaitlist(user, resourceId, start, end, purpose);
    }

    @GetMapping("/waitlist/my")
    public List getMyWaitlist(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        List<WaitlistEntry> myEntries = waitlistRepo.findByUserIdOrderByCreatedAtAsc(user.getId());
        List result = new ArrayList<>();
        for (WaitlistEntry entry : myEntries) {
            List<WaitlistEntry> fullQueue = waitlistRepo.findByResourceIdOrderByCreatedAtAsc(entry.getResource().getId());
            int position = 1;
            for (WaitlistEntry q : fullQueue) {
                if (q.getId().equals(entry.getId())) break;
                position++;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", entry.getId());
            m.put("resourceName", entry.getResource().getName());
            m.put("startTime", entry.getStartTime());
            m.put("endTime", entry.getEndTime());
            m.put("position", position);
            m.put("queueSize", fullQueue.size());
            result.add(m);
        }
        return result;
    }
}