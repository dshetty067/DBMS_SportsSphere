package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.*;
import com.SportsSpherePortal.Repository.*;
import com.fasterxml.jackson.databind.*;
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
    private FacilityRepository facilityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService; // <-- Inject the EmailService
    @Autowired
    private ObjectMapper mapper;

    /**
     * Helper method to format the email message for a new announcement.
     */

    private String formatAnnouncementEmailBody(Announcement announcement) {
        String body = String.format(
                "Hello!\n\n" +
                        "A new announcement has been posted for the facility **%s**.\n\n" +
                        "**Title:** %s\n" +
                        "**Message:** \n%s\n\n" +
                        "**Sender:** %s\n" +
                        "**Date:** %s\n\n" +
                        "Please log in to the SportsSphere Portal for more details.\n\n" +
                        "Thank you!",
                announcement.getFacility().getName(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getSender().getName(), // Assuming you use 'name' instead of 'firstName' and 'lastName' based on User entity
                announcement.getCreatedAt().toString()
        );
        return body;
    }

    @Transactional
    public Announcement createAnnouncement(Long facilityId, Long senderId, String title, String message) {
        Facility facility = facilityRepository.findById(facilityId).orElseThrow(() -> new NoSuchElementException("Facility not found"));
        User sender = userRepository.findById(senderId).orElseThrow(() -> new NoSuchElementException("Sender not found"));

        Announcement a = new Announcement();
        a.setFacility(facility);
        a.setSender(sender);
        a.setTitle(title);
        a.setMessage(message);
        a.setCreatedAt(new Date());
        a = announcementRepository.save(a);

        // Get members for both notification push and email
        List<User> members = facility.getMembers();

        // Prepare email components
        String emailSubject = "[Announcement] New message from " + facility.getName() + ": " + title;
        String emailBody = formatAnnouncementEmailBody(a);

        for (User member : members) {
            // 1. Push a notification to each member's notifications JSON
            try {
                // --- FIX STARTS HERE: Use ArrayNode for robust JSON array manipulation ---
                String existingNotificationsString = member.getNotifications();
                ArrayNode arr;

                if (existingNotificationsString == null || existingNotificationsString.trim().isEmpty() || existingNotificationsString.equals("[]")) {
                    arr = mapper.createArrayNode();
                } else {
                    // Read the existing JSON string directly as an ArrayNode
                    arr = (ArrayNode) mapper.readTree(existingNotificationsString);
                }

                // Create the new notification ObjectNode
                ObjectNode note = mapper.createObjectNode();
                note.put("type", "announcement");
                note.put("facilityId", facility.getId());
                note.put("facilityName", facility.getName());
                note.put("announcementId", a.getId());
                note.put("title", title);
                note.put("message", message);
                note.put("createdAt", a.getCreatedAt().getTime());
                note.put("seen", false);

                arr.insert(0, note); // Add the new node to the front

                // Save the updated JSON string
                member.setNotifications(arr.toString());
                member.setUpdatedAt(new Date());
                userRepository.save(member);
                // --- FIX ENDS HERE ---

            } catch (Exception ex) {
                // log error but continue
                System.err.println("Error processing notification for user " + member.getId());
                ex.printStackTrace();
            }

            // 2. Send Email Notification
            try {
                emailService.sendEmail(member.getEmail(), emailSubject, emailBody);
            } catch (Exception e) {
                // Log email error, but don't prevent the announcement from being created
                System.err.println("Failed to send announcement email to " + member.getEmail());
                e.printStackTrace();
            }
        }

        return a;
    }

    public List<Announcement> getAnnouncementsByFacilityId(Long facilityId) {
        // Check if the facility exists before querying for announcements
        if (!facilityRepository.existsById(facilityId)) {
            throw new NoSuchElementException("Facility with ID " + facilityId + " not found.");
        }

        // Use the repository method to fetch announcements by facility ID, ordered by date.
        return announcementRepository.findByFacilityIdOrderByCreatedAtDesc(facilityId);
    }

    @Transactional
    public void markNotificationSeen(Long userId, Long announcementId) {
        User user = userRepository.findById(userId).orElseThrow();
        try {
            List<ObjectNode> arr = mapper.readValue(user.getNotifications(), mapper.getTypeFactory().constructCollectionType(List.class, ObjectNode.class));
            boolean changed = false;
            for (ObjectNode n : arr) {
                if (n.has("announcementId") && n.get("announcementId").asLong() == announcementId) {
                    n.put("seen", true);
                    changed = true;
                }
            }
            if (changed) {
                user.setNotifications(mapper.writeValueAsString(arr));
                user.setUpdatedAt(new Date());
                userRepository.save(user);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
