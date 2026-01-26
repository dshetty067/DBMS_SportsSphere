package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private SportRepository sportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ObjectMapper mapper;

    // ---------------- CREATE ANNOUNCEMENT ----------------

    @Transactional
    public Announcement createAnnouncement(
            Long sportId,
            Long senderId,
            String title,
            String message
    ) {
        Sport sport = sportRepository.findById(sportId)
                .orElseThrow(() -> new NoSuchElementException("Sport not found"));

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new NoSuchElementException("Sender not found"));

        Announcement a = new Announcement();
        a.setSport(sport);
        a.setSender(sender);
        a.setTitle(title);
        a.setMessage(message);
        a.setCreatedAt(new Date());

        a = announcementRepository.save(a);

        notifySportMembers(sport, a);

        return a;
    }

    // ---------------- GET ANNOUNCEMENTS ----------------

    public List<Announcement> getAnnouncementsBySportId(Long sportId) {
        if (!sportRepository.existsById(sportId)) {
            throw new NoSuchElementException("Sport not found");
        }

        return announcementRepository
                .findBySportIdOrderByCreatedAtDesc(sportId);
    }

    // ---------------- NOTIFICATION + EMAIL ----------------

    private void notifySportMembers(Sport sport, Announcement a) {

        String emailSubject =
                "[Announcement] " + sport.getName() + " – " + a.getTitle();

        String emailBody = formatAnnouncementEmailBody(a);

        for (User member : sport.getMembers()) {

            // --- PUSH NOTIFICATION ---
            try {
                ArrayNode arr;

                if (member.getNotifications() == null ||
                        member.getNotifications().equals("[]")) {

                    arr = mapper.createArrayNode();
                } else {
                    arr = (ArrayNode) mapper.readTree(member.getNotifications());
                }

                ObjectNode note = mapper.createObjectNode();
                note.put("type", "announcement");
                note.put("sportId", sport.getId());
                note.put("sportName", sport.getName());
                note.put("announcementId", a.getId());
                note.put("title", a.getTitle());
                note.put("message", a.getMessage());
                note.put("createdAt", a.getCreatedAt().getTime());
                note.put("seen", false);

                arr.insert(0, note);

                member.setNotifications(arr.toString());
                member.setUpdatedAt(new Date());
                userRepository.save(member);

            } catch (Exception e) {
                e.printStackTrace();
            }

            // --- EMAIL ---
            try {
                emailService.sendEmail(
                        member.getEmail(),
                        emailSubject,
                        emailBody
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ---------------- EMAIL FORMAT ----------------

    private String formatAnnouncementEmailBody(Announcement a) {
        return String.format(
                "Hello!\n\n" +
                        "A new announcement has been posted for the sport: %s\n\n" +
                        "Title: %s\n\n" +
                        "Message:\n%s\n\n" +
                        "Sender: %s\n" +
                        "Date: %s\n\n" +
                        "Please login to SportsSphere Portal.\n",
                a.getSport().getName(),
                a.getTitle(),
                a.getMessage(),
                a.getSender().getName(),
                a.getCreatedAt()
        );
    }

    // ---------------- MARK NOTIFICATION SEEN ----------------

    @Transactional
    public void markNotificationSeen(Long userId, Long announcementId) {

        User user = userRepository.findById(userId)
                .orElseThrow();

        try {
            ArrayNode arr =
                    (ArrayNode) mapper.readTree(user.getNotifications());

            boolean changed = false;

            for (int i = 0; i < arr.size(); i++) {
                ObjectNode n = (ObjectNode) arr.get(i);
                if (n.has("announcementId") &&
                        n.get("announcementId").asLong() == announcementId) {

                    n.put("seen", true);
                    changed = true;
                }
            }

            if (changed) {
                user.setNotifications(arr.toString());
                user.setUpdatedAt(new Date());
                userRepository.save(user);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
