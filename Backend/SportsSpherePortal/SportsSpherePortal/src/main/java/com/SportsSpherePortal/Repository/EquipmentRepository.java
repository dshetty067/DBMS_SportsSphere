package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.Equipment;
import com.SportsSpherePortal.Entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment,Long> {
}
