package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.CourtSlot;
import com.SportsSpherePortal.Service.CourtSlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/courtslots")
public class CourtSlotController {

    @Autowired
    private CourtSlotService courtSlotService;

    // --- Only Admin can add slots ---
    @PostMapping("/add/{facilityId}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourtSlot addCourtSlot(@PathVariable Long facilityId, @RequestBody CourtSlot slotDetails) {
        return courtSlotService.addCourtSlot(facilityId, slotDetails);
    }

    // --- Only Admin can update slots ---
    @PutMapping("/update/{slotId}")
    @PreAuthorize("hasRole('ADMIN')")
    public CourtSlot updateCourtSlot(@PathVariable Long slotId, @RequestBody CourtSlot updatedSlot) {
        return courtSlotService.updateCourtSlot(slotId, updatedSlot);
    }

    // --- Only Admin can delete slots ---
    @DeleteMapping("/delete/{slotId}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCourtSlot(@PathVariable Long slotId) {
        courtSlotService.deleteCourtSlot(slotId);
        return "Court slot deleted successfully.";
    }

    // --- Anyone can view available slots for a facility ---
    @GetMapping("/active/facility/{facilityId}")
    public List<CourtSlot> getAvailableSlots(@PathVariable Long facilityId) {
        return courtSlotService.getAvailableSlots(facilityId);
    }

    @GetMapping("/facility/{facilityId}")
    public List<CourtSlot> getCourtSlotsByFacility(@PathVariable Long facilityId) {
        List<CourtSlot> slots = courtSlotService.getSlotsByFacilityId(facilityId);
        return slots;
    }
}
