package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.Event;
import com.SportsSpherePortal.Entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacilityRepository extends JpaRepository<Facility,Long> {
    @Query("SELECT DISTINCT f.sportsType FROM Facility f")
    List<String> findAllDistinctSportsTypes();

}
