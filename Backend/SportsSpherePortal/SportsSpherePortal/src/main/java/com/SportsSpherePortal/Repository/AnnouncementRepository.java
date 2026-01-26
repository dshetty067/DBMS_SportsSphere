package com.SportsSpherePortal.Repository;

import com.SportsSpherePortal.Entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface AnnouncementRepository
        extends JpaRepository<Announcement, Long> {

    // 🔹 Get all announcements for a sport (latest first)
    List<Announcement> findBySportIdOrderByCreatedAtDesc(Long sportId);

}
