package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Transactional
public class EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentRentalRepository equipmentRentalRepository;

    @Autowired
    private UserRepository userRepository;

    // -------------------- ADMIN METHODS --------------------

    public Equipment createEquipment(Equipment equipment) {
        equipment.setQuantityAvailable(equipment.getQuantityTotal());
        equipment.setActive(true);
        return equipmentRepository.save(equipment);
    }

    public Equipment updateEquipment(Long id, Equipment updatedEquipment) {
        Equipment existing = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if(updatedEquipment.getName()!=null) existing.setName(updatedEquipment.getName());
        if(updatedEquipment.getSportsType()!=null) existing.setSportsType(updatedEquipment.getSportsType());
        existing.setQuantityTotal(updatedEquipment.getQuantityTotal()+updatedEquipment.getQuantityAvailable()- existing.getQuantityAvailable());
        existing.setQuantityAvailable(updatedEquipment.getQuantityAvailable());
        if(updatedEquipment.getRentAmount()!=null )existing.setRentAmount(updatedEquipment.getRentAmount());
        if(updatedEquipment.getRentPerHour()!=null) existing.setRentPerHour(updatedEquipment.getRentPerHour());
        existing.setActive(updatedEquipment.isActive());

        return equipmentRepository.save(existing);
    }

    public void deleteEquipment(Long id) {
        Equipment eq = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
        equipmentRepository.delete(eq);
    }

    // -------------------- STUDENT METHODS --------------------

    public EquipmentRental rentEquipment(Long userId, Long equipmentId, int quantity, int hours) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if (!equipment.isActive()) {
            throw new RuntimeException("Equipment is not available for rent");
        }

        if (equipment.getQuantityAvailable() < quantity) {
            throw new RuntimeException("Not enough equipment available for rent");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        double totalCost = equipment.getRentPerHour() * hours * quantity;

        if (user.getWalletBalance() < totalCost) {
            throw new RuntimeException("Insufficient wallet balance");
        }

        // Deduct money
        user.setWalletBalance(user.getWalletBalance() - totalCost);
        userRepository.save(user);

        // Update equipment quantity
        equipment.setQuantityAvailable(equipment.getQuantityAvailable() - quantity);
        equipmentRepository.save(equipment);

        // Create rental record
        EquipmentRental rental = new EquipmentRental();
        rental.setUser(user);
        rental.setEquipment(equipment);
        rental.setQuantity(quantity);
        rental.setRentAmount(totalCost);
        rental.setPaymentStatus("paid");
        rental.setRentalStatus("approved");
        rental.setRentedAt(new Date());

        return equipmentRentalRepository.save(rental);
    }

    public List<EquipmentRental> getRentalsByUser(Long userId) {
        return equipmentRentalRepository.findByUserId(userId);
    }

    public List<EquipmentRental>  getRentalsByEquimentId(Long equipmentId) {
        return equipmentRentalRepository.findByEquipmentId(equipmentId);
    }

    public List<EquipmentRental> getRentalByUserAndEquipment(Long userId, Long equipmentId) {
        return equipmentRentalRepository.findByUserIdAndEquipmentId(userId, equipmentId);
    }

    // -------------------- VIEW METHODS --------------------

    public List<Equipment> getAllEquipments() {
        return equipmentRepository.findAll();
    }

    public List<EquipmentRental> getUserRentals(Long userId) {
        return equipmentRentalRepository.findByUserId(userId);
    }

    // -------------------- ADMIN RETURN METHOD --------------------

    public String markEquipmentAsReturned(Long rentalId) {
        EquipmentRental rental = equipmentRentalRepository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Rental not found"));

        // Check if already returned or cancelled
        if ("returned".equalsIgnoreCase(rental.getRentalStatus())) {
            return "This equipment rental has already been marked as returned.";
        }
        if ("cancelled".equalsIgnoreCase(rental.getRentalStatus())) {
            return "Cancelled rental cannot be marked as returned.";
        }

        Equipment equipment = rental.getEquipment();

        // Increase available quantity
        equipment.setQuantityAvailable(
                equipment.getQuantityAvailable() + rental.getQuantity()
        );
        equipmentRepository.save(equipment);

        // Set return status + timestamp
        rental.setRentalStatus("returned");
        rental.setReturnedAt(new Date());
        equipmentRentalRepository.save(rental);

        // NOW delete the rental record
        equipmentRentalRepository.delete(rental);

        return "Equipment returned successfully and rental record removed.";
    }

}
