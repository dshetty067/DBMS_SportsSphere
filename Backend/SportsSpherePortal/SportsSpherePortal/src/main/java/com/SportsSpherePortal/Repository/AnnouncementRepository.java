package com.SportsSpherePortal.Repository;
import com.SportsSpherePortal.Entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByFacilityIdOrderByCreatedAtDesc(Long facilityId);
}
