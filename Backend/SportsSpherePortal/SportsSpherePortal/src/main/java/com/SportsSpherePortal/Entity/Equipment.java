package com.SportsSpherePortal.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "equipments")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String sportsType;

    @Column(name = "quantity_total")
    private int quantityTotal;

    @Column(name = "quantity_available")
    private int quantityAvailable;

    @Column(name = "rent_amount")
    private Double rentAmount;

    @Column(name = "rent_per_hour")
    private Double rentPerHour;

    @Column(name = "is_active")
    private boolean isActive;

    // --- Relationships ---
    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference(value = "equipment-rentals")
    private List<EquipmentRental> rentals = new ArrayList<>();
}