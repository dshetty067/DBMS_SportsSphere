package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.EquipmentRental;
import com.SportsSpherePortal.Entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRentalRepository extends JpaRepository<EquipmentRental,Long> {
    List<EquipmentRental> findByUserId(Long userId);
    List<EquipmentRental> findByEquipmentId(Long equipmentId);
    List<EquipmentRental> findByUserIdAndEquipmentId(Long userId, Long equipmentId);
}
