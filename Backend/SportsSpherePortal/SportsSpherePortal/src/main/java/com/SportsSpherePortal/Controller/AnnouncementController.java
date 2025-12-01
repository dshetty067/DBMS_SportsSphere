package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Announcement;
import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Entity.User;
import com.SportsSpherePortal.Repository.FacilityRepository;
import com.SportsSpherePortal.Repository.UserRepository;
import com.SportsSpherePortal.Service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;
    @Autowired
    private FacilityRepository facilityRepository;
    @Autowired
    private UserRepository userRepository;

    // Request body DTO for cleaner controller method (recommended practice)
    public static class CreateAnnouncementRequest {
        public Long facilityId;
        public Long senderId;
        public String title;
        public String message;
    }

    /**
     * Endpoint to create a new announcement and notify members.
     * Requires facilityId, senderId, title, and message.
     */
    @PostMapping
    public ResponseEntity<?> createAnnouncement(@RequestBody CreateAnnouncementRequest request) {
        try {
            Facility facility=facilityRepository.findById(request.facilityId).orElse(null);
            request.senderId=facility.getCoordinator().getId();
            // Basic validation check
            if (request.facilityId == null || request.senderId == null ||
                    request.title == null || request.message == null) {
                return new ResponseEntity<>("Missing required fields.", HttpStatus.BAD_REQUEST);
            }

            Announcement newAnnouncement = announcementService.createAnnouncement(
                    request.facilityId,
                    request.senderId,
                    request.title,
                    request.message
            );
            return new ResponseEntity<>(newAnnouncement, HttpStatus.CREATED);

        } catch (NoSuchElementException e) {
            // Handle cases where Facility or Sender (User) is not found
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Generic error handling for other exceptions
            e.printStackTrace();
            return new ResponseEntity<>("An internal server error occurred while creating the announcement.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/facility/{facilityId}")
    public ResponseEntity<List<Announcement>> getAnnouncementsByFacility(@PathVariable Long facilityId) {
        try {
            List<Announcement> announcements = announcementService.getAnnouncementsByFacilityId(facilityId);

            if (announcements.isEmpty()) {
                // Return 204 No Content or 200 OK with empty list if the facility exists but has no announcements
                return ResponseEntity.ok(announcements);
            }
            return ResponseEntity.ok(announcements);

        } catch (NoSuchElementException e) {
            // Handle case where Facility is not found
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}