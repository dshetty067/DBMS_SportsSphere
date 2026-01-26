package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Service.SportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sports")
public class SportController {

    @Autowired
    private SportService sportService;

    // ---------------- ADMIN ----------------

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Sport addSport(
            @RequestBody Sport sport,
            @RequestParam Long coordinatorId
    ) {
        return sportService.addSport(sport, coordinatorId);
    }

    @DeleteMapping("/delete/{sportId}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSport(@PathVariable Long sportId) {
        return sportService.deleteSport(sportId);
    }

    // ---------------- COMMON ----------------

    @GetMapping("/all")
    public List<Sport> getAllSports() {
        return sportService.getAllSports();
    }

    @GetMapping("/get/{sportId}")
    public Sport getSport(@PathVariable Long sportId) {
        return sportService.getSport(sportId);
    }

    // ---------------- MEMBERSHIP ----------------

    @PostMapping("/{sportId}/add-member/{userId}")
    public Sport addMember(
            @PathVariable Long sportId,
            @PathVariable Long userId,
            @RequestBody HealthProfile hp
    ) {
        return sportService.addMember(sportId, userId, hp);
    }

    @DeleteMapping("/{sportId}/remove-member/{userId}")
    public Sport removeMember(
            @PathVariable Long sportId,
            @PathVariable Long userId
    ) {
        return sportService.removeMember(sportId, userId);
    }

    // ---------------- HEALTH ----------------

    @PutMapping("/update-health/{userId}")
    public HealthProfile updateHealth(
            @PathVariable Long userId,
            @RequestBody HealthProfile hp
    ) {
        return sportService.updateHealthProfile(userId, hp);
    }

    // ---------------- PROGRESS ----------------

    @GetMapping("/{sportId}/progress/{studentId}")
    public List<Booking> getProgress(
            @PathVariable Long sportId,
            @PathVariable Long studentId
    ) {
        return sportService.getStudentProgress(sportId, studentId);
    }
}
