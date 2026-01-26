package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Service.FacilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    @Autowired
    private FacilityService facilityService;

    // --- ADMIN ---

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Facility addFacility(
            @RequestBody Facility facility,
            @RequestParam Long sportId
    ) {
        return facilityService.addFacility(facility, sportId);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Facility updateFacility(
            @PathVariable Long id,
            @RequestBody Facility updatedFacility
    ) {
        return facilityService.updateFacility(id, updatedFacility);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteFacility(@PathVariable Long id) {
        return facilityService.deleteFacility(id);
    }

    // --- COMMON ---

    @GetMapping("/all")
    public List<Facility> getAllFacilities() {
        return facilityService.getAllFacilities();
    }

    @GetMapping("/get/{id}")
    public Facility getFacility(@PathVariable Long id) {
        return facilityService.getFacility(id);
    }

    @GetMapping("/sport/{sportId}")
    public List<Facility> getFacilitiesBySport(@PathVariable Long sportId) {
        return facilityService.getFacilitiesBySport(sportId);
    }
}
