package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.EquipmentRepository;
import com.SportsSpherePortal.Service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private EquipmentRepository equipmentRepository;

    // -------------------- ADMIN APIs --------------------

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Equipment createEquipment(@RequestBody Equipment equipment) {
        return equipmentService.createEquipment(equipment);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Equipment updateEquipment(@PathVariable Long id, @RequestBody Equipment updatedEquipment) {
        return equipmentService.updateEquipment(id, updatedEquipment);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return "Equipment deleted successfully";
    }

    // -------------------- STUDENT APIs --------------------

    @PostMapping("/rent/{equipmentId}/user/{userId}")
    public EquipmentRental rentEquipment(@PathVariable Long equipmentId,@PathVariable  Long userId ,@RequestBody Map<String, Object> request) {
        int quantity = (int) request.get("quantity");
        int hours = (int) request.get("hours");
        return equipmentService.rentEquipment(userId, equipmentId, quantity, hours);
    }



    // -------------------- COMMON APIs --------------------

    @GetMapping("/all")
    public List<Equipment> getAllEquipments() {
        return equipmentService.getAllEquipments();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getRentalsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(equipmentService.getRentalsByUser(userId));
    }

    @GetMapping("/get/{equipmentId}")
    public Equipment getEquipmentById(@PathVariable Long equipmentId) {
        return equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found"));
    }

    @GetMapping("/user/{userId}/rentals")
    public List<EquipmentRental> getUserRentals(@PathVariable Long userId) {
        return equipmentService.getUserRentals(userId);
    }

    @GetMapping("/equipment/{equipmentId}/rentals")
    public List<EquipmentRental> getEquipmentRentals(@PathVariable Long equipmentId) {
        return equipmentService.getRentalsByEquimentId(equipmentId);
    }

    @GetMapping("/user/{userId}/equipment/{equipmentId}")
    public List<EquipmentRental> getRentalByUserAndEquipment(
            @PathVariable Long userId,
            @PathVariable Long equipmentId) {

        return equipmentService.getRentalByUserAndEquipment(userId,equipmentId);
    }

    @PutMapping("/return/{rentalId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> markAsReturned(@PathVariable Long rentalId) {
        String message = equipmentService.markEquipmentAsReturned(rentalId);
        return ResponseEntity.ok(message);
    }
}
