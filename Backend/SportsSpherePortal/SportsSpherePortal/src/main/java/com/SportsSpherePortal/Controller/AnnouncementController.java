package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Announcement;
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

    // DTO
    public static class CreateAnnouncementRequest {
        public Long sportId;
        public Long senderId;
        public String title;
        public String message;
    }

    // CREATE ANNOUNCEMENT (SPORT LEVEL)
    @PostMapping("/create")
    public ResponseEntity<?> createAnnouncement(
            @RequestBody CreateAnnouncementRequest request
    ) {
        try {
            if (request.sportId == null ||
                    request.senderId == null ||
                    request.title == null ||
                    request.message == null) {

                return new ResponseEntity<>("Missing required fields.", HttpStatus.BAD_REQUEST);
            }

            Announcement a = announcementService.createAnnouncement(
                    request.sportId,
                    request.senderId,
                    request.title,
                    request.message
            );

            return new ResponseEntity<>(a, HttpStatus.CREATED);

        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(
                    "Error while creating announcement",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    // GET ANNOUNCEMENTS BY SPORT
    @GetMapping("/sport/{sportId}")
    public ResponseEntity<List<Announcement>> getAnnouncementsBySport(
            @PathVariable Long sportId
    ) {
        try {
            return ResponseEntity.ok(
                    announcementService.getAnnouncementsBySportId(sportId)
            );
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
