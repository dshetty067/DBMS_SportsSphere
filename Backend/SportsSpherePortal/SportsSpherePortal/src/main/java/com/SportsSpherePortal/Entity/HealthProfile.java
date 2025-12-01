package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "health_profiles")
public class HealthProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // owner
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonBackReference(value = "user-health")
    private User user;

    private Double weightKg; // kg
    private Double heightCm; // cm
    private String bloodGroup;
    private Double bmi; // computed
    private Integer staminaScore; // e.g., 0-100
    @Column(length = 1000)
    private String injuryReports; // text or JSON string with injuries
    @Column(name = "updated_at")
    private Date updatedAt = new Date();
}
