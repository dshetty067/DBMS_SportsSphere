package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.CourtSlot;
import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Repository.CourtSlotRepository;
import com.SportsSpherePortal.Repository.FacilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class CourtSlotService {

    @Autowired
    private CourtSlotRepository courtSlotRepository;

    @Autowired
    private FacilityRepository facilityRepository;

    // --- Admin adds new court slot ---
    public CourtSlot addCourtSlot(Long facilityId, CourtSlot slotDetails) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new RuntimeException("Facility not found"));

        slotDetails.setFacility(facility);
        slotDetails.setStatus("available");
        slotDetails.setCreatedAt(new Date());

        return courtSlotRepository.save(slotDetails);
    }

    // --- Admin updates an existing court slot ---
    public CourtSlot updateCourtSlot(Long slotId, CourtSlot updatedSlot) {
        CourtSlot existingSlot = courtSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Court slot not found"));

        // Update allowed fields
        if (updatedSlot.getDate() != null) existingSlot.setDate(updatedSlot.getDate());
        if (updatedSlot.getStartTime() != null) existingSlot.setStartTime(updatedSlot.getStartTime());
        if (updatedSlot.getEndTime() != null) existingSlot.setEndTime(updatedSlot.getEndTime());
        if (updatedSlot.getStatus() != null) existingSlot.setStatus(updatedSlot.getStatus());
        if (updatedSlot.getAmount() != null) existingSlot.setAmount(updatedSlot.getAmount());
        return courtSlotRepository.save(existingSlot);
    }

    // --- Admin deletes a court slot ---
    public void deleteCourtSlot(Long slotId) {
        CourtSlot slot = courtSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Court slot not found"));
        courtSlotRepository.delete(slot);
    }

    // --- Anyone can view active slots (whose endTime > current time) ---
    public List<CourtSlot> getAvailableSlots(Long facilityId) {
        String currentTime = new SimpleDateFormat("HH:mm").format(new Date());
        return courtSlotRepository.findActiveSlotsByFacility(facilityId, currentTime);
    }
    //get all slots
    public List<CourtSlot> getAllSlots() {
        return courtSlotRepository.findAll();
    }

    public List<CourtSlot> getSlotsByFacilityId(Long facilityId) {
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new RuntimeException("Facility not found with ID: " + facilityId));
        return courtSlotRepository.findByFacilityId(facilityId);
    }

}
