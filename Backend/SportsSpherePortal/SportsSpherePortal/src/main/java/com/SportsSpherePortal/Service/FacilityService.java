package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.Facility;
import com.SportsSpherePortal.Entity.Sport;
import com.SportsSpherePortal.Repository.FacilityRepository;
import com.SportsSpherePortal.Repository.SportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FacilityService {

    @Autowired
    private FacilityRepository facilityRepository;

    @Autowired
    private SportRepository sportRepository;

    public Facility getFacility(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facility not found"));
    }

    public Facility addFacility(Facility facility, Long sportId) {
        Sport sport = sportRepository.findById(sportId)
                .orElseThrow(() -> new RuntimeException("Sport not found"));

        facility.setSport(sport);
        return facilityRepository.save(facility);
    }

    public Facility updateFacility(Long id, Facility updated) {
        Facility facility = getFacility(id);

        if (updated.getName() != null) facility.setName(updated.getName());
        if (updated.getLocation() != null) facility.setLocation(updated.getLocation());
        if (updated.getDescription() != null) facility.setDescription(updated.getDescription());

        facility.setActive(updated.isActive());
        return facilityRepository.save(facility);
    }

    public String deleteFacility(Long id) {
        facilityRepository.deleteById(id);
        return "Facility deleted";
    }

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public List<Facility> getFacilitiesBySport(Long sportId) {
        return facilityRepository.findBySportId(sportId);
    }
}
