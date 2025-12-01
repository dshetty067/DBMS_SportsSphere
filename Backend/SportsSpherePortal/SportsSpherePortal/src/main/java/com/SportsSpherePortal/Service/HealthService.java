package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;

@Service
public class HealthService {

    @Autowired
    private HealthProfileRepository healthProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FacilityRepository facilityRepository;

    public HealthProfile getHealthForUser(Long userId) {
        return healthProfileRepository.findByUserId(userId).orElse(null);
    }

    @Transactional
    public HealthProfile upsertHealthProfile(Long userId,Double weightKg, Double heightCm, Integer staminaScore, String injuryReports,String bloodGroup) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Facility facility = null;


        HealthProfile profile = healthProfileRepository.findByUserId(userId).orElse(new HealthProfile());
        profile.setUser(user);
        profile.setWeightKg(weightKg);
        profile.setHeightCm(heightCm);
        profile.setBloodGroup(bloodGroup);
        // compute BMI if both values present (height in cm)
        if (weightKg != null && heightCm != null && heightCm > 0) {
            double heightM = heightCm / 100.0;
            profile.setBmi(Math.round((weightKg / (heightM * heightM)) * 100.0) / 100.0);
        } else {
            profile.setBmi(null);
        }
        profile.setStaminaScore(staminaScore);
        profile.setInjuryReports(injuryReports);
        profile.setUpdatedAt(new Date());
        return healthProfileRepository.save(profile);
    }

    @Transactional
    public void deleteHealthProfile(Long userId) {
        healthProfileRepository.findByUserId(userId).ifPresent(p -> healthProfileRepository.delete(p));
    }
}
