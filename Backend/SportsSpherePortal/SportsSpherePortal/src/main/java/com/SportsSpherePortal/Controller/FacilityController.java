package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Entity.HealthProfile;
import com.SportsSpherePortal.Repository.FacilityRepository;
import com.SportsSpherePortal.Service.FacilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    @Autowired
    private FacilityService facilityService;

    @Autowired
    private FacilityRepository facilityRepository;

    // --- Admin Endpoints ---

    // Add new facility
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Facility addFacility(
            @RequestBody Facility facility,
            @RequestParam Long coordinatorId
    ) {
        return facilityService.addFacility(facility, coordinatorId);
    }

    // ADMIN/COORDINATOR changes coordinator
    @PutMapping("/{facilityId}/change-coordinator")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COORDINATOR')")
    public Facility changeCoordinator(
            @PathVariable Long facilityId,
            @RequestParam Long newCoordinatorId
    ) {
        return facilityService.changeCoordinator(facilityId, newCoordinatorId);
    }

    // Delete a facility
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteFacility(@PathVariable Long id) {
        return facilityService.deleteFacility(id);
    }

    // Update facility
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Facility updateFacility(@PathVariable Long id, @RequestBody Facility updatedFacility) {
        return facilityService.updateFacility(id, updatedFacility);
    }

    // --- Common Endpoint (All users) ---

    // List all facilities / sports available
    @GetMapping("/all")
    public List<Facility> getAllFacilities() {
        return facilityService.getAllFacilities();
    }

    //Get a facility by id
    @GetMapping("/get/{facilityId}")
    public Facility getAllFacilities(@PathVariable Long facilityId) {
        return facilityService.getFacility(facilityId);
    }

    // to get all sports
    @GetMapping("/sports")
    public ResponseEntity<List<String>> getAllSports() {
        return ResponseEntity.ok(facilityService.getAllSports());
    }


    // ADD A MEMBER
    @PostMapping("/{facilityId}/add-member/{userId}")
    public ResponseEntity<?> addMember(
            @PathVariable Long facilityId,
            @PathVariable Long userId,
            @RequestBody HealthProfile hpData) {

        return ResponseEntity.ok(
                facilityService.addMember(facilityId, userId, hpData)
        );
    }

    //UPDATE HEALTH PROFILE
    @PutMapping("/update-health/{userId}")
    public ResponseEntity<?> updateHealth(
            @PathVariable Long userId,
            @RequestBody HealthProfile hpData) {

        return ResponseEntity.ok(
                facilityService.updateHealthProfile(userId, hpData)
        );
    }

    // SEND ANNOUNCEMENTS
    @PostMapping("/{facilityId}/announce/{creatorId}")
    public ResponseEntity<?> announce(
            @PathVariable Long facilityId,
            @PathVariable Long creatorId,
            @RequestBody Map<String, String> req) {

        return ResponseEntity.ok(
                facilityService.createAnnouncement(
                        facilityId, creatorId, req.get("message"))
        );
    }

    // REMOVE A MEMBER
    @DeleteMapping("/{facilityId}/remove-member/{userId}")
    public ResponseEntity<?> removeMember(
            @PathVariable Long facilityId,
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                facilityService.removeMember(facilityId, userId)
        );
    }

    // GET STUDENT PROGRESS THROUGH BOOKINGS
    @GetMapping("/{facilityId}/progress/{studentId}")
    public ResponseEntity<?> getProgress(
            @PathVariable Long facilityId,
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                facilityService.getStudentProgress(facilityId, studentId)
        );
    }





}
