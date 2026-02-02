package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.CourtSlot;
import com.SportsSpherePortal.Entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.Date;
import java.util.List;

@Repository
public interface CourtSlotRepository extends JpaRepository<CourtSlot,Long> {
    @Query("SELECT cs FROM CourtSlot cs WHERE cs.facility.id = :facilityId AND " +
            "(cs.date > CURRENT_DATE OR (cs.date = CURRENT_DATE AND STR_TO_DATE(cs.endTime, '%H:%i') > STR_TO_DATE(:currentTime, '%H:%i')))")
    List<CourtSlot> findActiveSlotsByFacility(Long facilityId, String currentTime);

    List<CourtSlot> findByFacilityId(Long facilityId);

    @Query("""
    SELECT COUNT(cs)
    FROM CourtSlot cs
    WHERE cs.facility.id = :facilityId
    AND cs.date BETWEEN :startDate AND :endDate
""")
    Long countSlots(Long facilityId, Date startDate, Date endDate);

}
