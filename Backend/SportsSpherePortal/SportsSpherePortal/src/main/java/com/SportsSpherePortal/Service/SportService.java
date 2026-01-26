package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SportService {

    @Autowired private SportRepository sportRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private HealthProfileRepository healthRepo;
    @Autowired private AnnouncementRepository announcementRepo;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private FacilityRepository facilityRepository;

    public List<Sport> getAllSports() {
        return sportRepository.findAll();
    }

    // ADD SPORT (ADMIN)
    public Sport addSport(Sport sport, Long coordinatorId) {

        User coordinator = userRepository.findById(coordinatorId)
                .orElseThrow(() -> new RuntimeException("Coordinator not found"));

        sport.setCoordinator(coordinator);
        return sportRepository.save(sport);
    }

    // GET SPORT BY ID
    public Sport getSport(Long sportId) {
        return sportRepository.findById(sportId)
                .orElseThrow(() -> new RuntimeException("Sport not found"));
    }

    // DELETE SPORT (ADMIN)
    public String deleteSport(Long sportId) {

        if (!sportRepository.existsById(sportId)) {
            throw new RuntimeException("Sport not found");
        }

        sportRepository.deleteById(sportId);
        return "Sport deleted successfully";
    }

    public Sport addMember(Long sportId, Long userId, HealthProfile hpData) {
        Sport sport = sportRepository.findById(sportId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        if (!sport.getMembers().contains(user)) {
            sport.getMembers().add(user);
            user.getSports().add(sport);
        }

        HealthProfile hp = user.getHealthProfile();
        if (hp == null) {
            hp = new HealthProfile();
            hp.setUser(user);
        }

        hp.setWeightKg(hpData.getWeightKg());
        hp.setHeightCm(hpData.getHeightCm());
        hp.setBmi(hpData.getBmi());
        hp.setBloodGroup(hpData.getBloodGroup());
        hp.setStaminaScore(hpData.getStaminaScore());
        hp.setInjuryReports(hpData.getInjuryReports());

        healthRepo.save(hp);
        return sportRepository.save(sport);
    }

    public Sport removeMember(Long sportId, Long userId) {
        Sport sport = sportRepository.findById(sportId).orElseThrow();
        User user = userRepository.findById(userId).orElseThrow();

        sport.getMembers().remove(user);
        user.getSports().remove(sport);

        userRepository.save(user);
        return sportRepository.save(sport);
    }

    public HealthProfile updateHealthProfile(Long userId, HealthProfile data) {
        User user = userRepository.findById(userId).orElseThrow();
        HealthProfile hp = user.getHealthProfile();

        if (hp == null) throw new RuntimeException("Health profile not found");

        if (data.getWeightKg() != null) hp.setWeightKg(data.getWeightKg());
        if (data.getHeightCm() != null) hp.setHeightCm(data.getHeightCm());
        if (data.getBmi() != null) hp.setBmi(data.getBmi());
        if (data.getBloodGroup() != null) hp.setBloodGroup(data.getBloodGroup());
        if (data.getStaminaScore() != null) hp.setStaminaScore(data.getStaminaScore());
        if (data.getInjuryReports() != null) hp.setInjuryReports(data.getInjuryReports());

        return healthRepo.save(hp);
    }

    public List<Booking> getStudentProgress(Long sportId, Long studentId) {

        Sport sport = sportRepository.findById(sportId)
                .orElseThrow(() -> new RuntimeException("Sport not found"));

        List<Booking> allBookings = new ArrayList<>();

        for (Facility facility : sport.getFacilities()) {
            List<Booking> bookings =
                    bookingRepository.findByFacilityIdAndUserIdOrderByCreatedAtDesc(
                            facility.getId(), studentId
                    );
            allBookings.addAll(bookings);
        }

        // Optional: sort again by date (safety)
        allBookings.sort(
                (b1, b2) -> b2.getCreatedAt().compareTo(b1.getCreatedAt())
        );

        return allBookings;
    }

}
