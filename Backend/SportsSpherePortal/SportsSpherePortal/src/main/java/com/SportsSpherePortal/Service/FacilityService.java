package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FacilityService {

    @Autowired
    private FacilityRepository facilityRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HealthProfileRepository healthRepo;
    @Autowired
    private AnnouncementRepository announcementRepo;
    @Autowired
    private BookingRepository bookingRepository;

    public Facility getFacility(Long id) {
        return facilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facility not found"));
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // --- Add new facility (Admin only) ---
    public Facility addFacility(Facility facility, Long coordinatorId) {
        User coordinator = userRepository.findById(coordinatorId)
                .orElseThrow(() -> new RuntimeException("Coordinator not found"));

        facility.setCoordinator(coordinator);

        return facilityRepository.save(facility);
    }


    // Change facility coordinator
    public Facility changeCoordinator(Long facilityId, Long newCoordinatorId) {

        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new RuntimeException("Facility not found"));

        User coordinator = userRepository.findById(newCoordinatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        facility.setCoordinator(coordinator);

        return facilityRepository.save(facility);
    }

    // --- Delete facility (Admin only) ---
    public String deleteFacility(Long id) {
        if (facilityRepository.existsById(id)) {
            facilityRepository.deleteById(id);
            return "Facility deleted successfully";
        }
        return "Facility not found";
    }

    // --- Update facility (Admin only) ---
    public Facility updateFacility(Long id, Facility updatedFacility) {
        return facilityRepository.findById(id)
                .map(facility -> {
                    if (updatedFacility.getName() != null)
                        facility.setName(updatedFacility.getName());
                    if (updatedFacility.getSportsType() != null)
                        facility.setSportsType(updatedFacility.getSportsType());
                    if (updatedFacility.getLocation() != null)
                        facility.setLocation(updatedFacility.getLocation());
                    if (updatedFacility.getDescription() != null)
                        facility.setDescription(updatedFacility.getDescription());

                    facility.setActive(updatedFacility.isActive());
                    return facilityRepository.save(facility);
                })
                .orElseThrow(() -> new RuntimeException("Facility not found with ID: " + id));
    }

    // --- Get all facilities (All users) ---
    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();

    }

    // to get all sports (only)
    public List<String> getAllSports() {
        return facilityRepository.findAllDistinctSportsTypes();
    }


    //  ADD MEMBERS TO A FACILITY
    public Facility addMember(Long facilityId, Long userId, HealthProfile hpData) {

        Facility facility = getFacility(facilityId);
        User user = getUser(userId);

        if (!facility.getMembers().contains(user)) {
            facility.getMembers().add(user);
            user.getFacilities().add(facility);
            userRepository.save(user);
        }

        // Create or update HealthProfile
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

        return facilityRepository.save(facility);
    }

    //REMOVE A MEMBER
    public Facility removeMember(Long facilityId, Long userId) {
        Facility facility = getFacility(facilityId);
        User user = getUser(userId);

        facility.getMembers().remove(user);
        user.getFacilities().remove(facility);

        userRepository.save(user);
        return facilityRepository.save(facility);
    }


    //UPDATE HEALTH OF A MEMBER
    public HealthProfile updateHealthProfile(Long userId, HealthProfile data) {
        // 1. Get the User and existing HealthProfile
        User user = getUser(userId); // Assuming getUser method exists and fetches User
        HealthProfile hp = user.getHealthProfile();

        if (hp == null) {
            // If profile doesn't exist, you might want to create one instead of throwing an error
            throw new RuntimeException("Health profile not found for user with ID: " + userId);
        }

        // 2. Conditionally update fields based on the provided 'data' object

        // Weight
        if (data.getWeightKg() != null) {
            hp.setWeightKg(data.getWeightKg());
        }

        // Height
        if (data.getHeightCm() != null) {
            hp.setHeightCm(data.getHeightCm());
        }

        // BMI (It's generally best practice to recalculate this in the service, but
        // we'll update based on the request body if present, or recalculate if weight/height changed)
        if (data.getBmi() != null) {
            hp.setBmi(data.getBmi());
        }
        // RECOMMENDED: Recalculate BMI if weight or height was updated
        else if (data.getWeightKg() != null || data.getHeightCm() != null) {
            if (hp.getWeightKg() != null && hp.getHeightCm() != null && hp.getHeightCm() > 0) {
                double heightM = hp.getHeightCm() / 100.0;
                double calculatedBmi = hp.getWeightKg() / (heightM * heightM);
                hp.setBmi(Math.round(calculatedBmi * 100.0) / 100.0); // Round to 2 decimal places
            }
        }

        // Blood Group
        if (data.getBloodGroup() != null) {
            hp.setBloodGroup(data.getBloodGroup());
        }

        // Stamina Score
        if (data.getStaminaScore() != null) {
            hp.setStaminaScore(data.getStaminaScore());
        }

        // Injury Reports (Allows null to clear the field if the admin sends null)
        if (data.getInjuryReports() != null) {
            hp.setInjuryReports(data.getInjuryReports());
        }

        // Update timestamp
        hp.setUpdatedAt(new Date());

        // 3. Save and return the updated profile
        return healthRepo.save(hp);
    }

    //CREATE ANNOUNCEMENT OF A FACILITY
    public Announcement createAnnouncement(Long facilityId, Long creatorId, String message) {

        Facility facility = getFacility(facilityId);
        User creator = getUser(creatorId);

        Announcement announcement = new Announcement();
        announcement.setFacility(facility);
        announcement.setSender(creator);
        announcement.setMessage(message);

        announcementRepo.save(announcement);

        return announcement;
    }

    // GET STUDENT PROGRESS BASED ON BOOKINGS
    public List<Booking> getStudentProgress(Long facilityId, Long studentId) {
        return bookingRepository.findByFacilityIdAndUserIdOrderByCreatedAtDesc(facilityId, studentId);
    }




}
