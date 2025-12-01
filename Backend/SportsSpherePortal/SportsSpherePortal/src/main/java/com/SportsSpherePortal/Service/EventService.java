package com.SportsSpherePortal.Service;

import com.SportsSpherePortal.Entity.Event;
import com.SportsSpherePortal.Entity.User;
import com.SportsSpherePortal.Repository.EventRepository;
import com.SportsSpherePortal.Repository.UserRepository;
import com.SportsSpherePortal.Util.NotificationUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ObjectMapper mapper;

    // Regex for event log timestamps: Captures the ISO date-time string
    private static final Pattern EVENT_LOG_DATE_PATTERN = Pattern.compile("^\\[(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.\\d+)\\]");

    // DateTimeFormatter for the ISO date string found in your logs: 2025-11-15T19:21:16.637660700
    private static final DateTimeFormatter FLEXIBLE_LOG_FORMATTER =
            new DateTimeFormatterBuilder()
                    .appendPattern("yyyy-MM-dd'T'HH:mm:ss")
                    .appendLiteral('.')
                    .appendFraction(ChronoField.NANO_OF_SECOND, 3, 9, false)
                    .toFormatter();



    // --- CRUD Methods (Kept as is) ---

    public Event createEvent(Event event, Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        event.setCreatedBy(admin);
        Event savedEvent = eventRepository.save(event);

        sendEventUpdateToAll(savedEvent, "Created");

        return savedEvent;
    }

    public Event updateEvent(Long eventId, Event updatedEvent) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        event.setTitle(updatedEvent.getTitle());
        event.setDescription(updatedEvent.getDescription());
        event.setSportType(updatedEvent.getSportType());
        event.setDate(updatedEvent.getDate());
        event.setTime(updatedEvent.getTime());
        event.setVenue(updatedEvent.getVenue());
        event.setRegistrationLink(updatedEvent.getRegistrationLink());

        Event saved = eventRepository.save(event);

        sendEventUpdateToAll(saved, "Updated");

        return saved;
    }

    public String deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        sendEventUpdateToAll(event, "Deleted");

        eventRepository.delete(event);

        return "Event deleted successfully";
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // --- Notification Helper Class (Updated for consistent sorting key) ---

    private static class NotificationItem {
        // Use Long for the consistent sorting key (Unix milliseconds)
        private final Long sortKey;
        private final String formattedMessage;

        public NotificationItem(Long sortKey, String formattedMessage) {
            this.sortKey = sortKey;
            this.formattedMessage = formattedMessage;
        }

        public String getFormattedMessage() {
            return formattedMessage;
        }

        // Returns a consistent Long for comparison
        public Long getSortKey() {
            return sortKey;
        }
    }

    // --- GET ALL NOTIFICATIONS OF A USER (Fixed sorting logic) ---

    public List<String> getUserNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String json = user.getNotifications();

        if (json == null || json.trim().isEmpty() || json.equals("[]")) {
            return List.of();
        }

        try {
            // 1. Read the JSON array as a list of generic JsonNode elements.
            List<JsonNode> notificationsNodes = mapper.readValue(
                    json,
                    new TypeReference<List<JsonNode>>() {}
            );

            // 2. Process each JsonNode, convert it to a NotificationItem
            List<NotificationItem> notificationItems = notificationsNodes.stream()
                    .map(node -> {
                        if (node.isObject()) {
                            // --- Process Announcement Object ---
                            return createAnnouncementItem(node);
                        } else if (node.isTextual()) {
                            // --- Process Event Log String ---
                            return createEventLogItem(node.asText());
                        } else {
                            // Handle other unexpected types gracefully.
                            return new NotificationItem(
                                    0L, // Low sort key for unknowns
                                    "⚠️ Unknown notification format: " + node.toString()
                            );
                        }
                    })
                    .collect(Collectors.toList());

            // 3. Sort the NotificationItems by the Long sort key in descending order (latest first)
            // This now works without a ClassCastException because all keys are Long.
            notificationItems.sort(Comparator.comparing(NotificationItem::getSortKey).reversed());

            // 4. Convert the sorted NotificationItems back to a list of strings for display
            return notificationItems.stream()
                    .map(NotificationItem::getFormattedMessage)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("Failed to parse notifications JSON for user " + userId + ": " + json);
            throw new RuntimeException("Error fetching user notifications", e);
        }
    }

    /**
     * Converts an announcement JSON node into a formatted NotificationItem.
     */
    private NotificationItem createAnnouncementItem(JsonNode node) {
        // createdAt is already a Long (Unix milliseconds) and is used as the sort key.
        Long createdAt = node.has("createdAt") ? node.get("createdAt").asLong() : 0L;
        String type = node.has("type") ? node.get("type").asText() : "N/A";
        String title = node.has("title") ? node.get("title").asText() : "N/A";
        String facilityName = node.has("facilityName") ? node.get("facilityName").asText() : "Unknown Facility";
        String sportType = node.has("sportType") ? node.get("sportType").asText() : "";
        String message = node.has("message") ? node.get("message").asText().replace("\n", " ") : "";

        // Improved formatting
        String formattedMessage = String.format(
                "📣 %s for Sport: %s %s\n - Title: %s\n - Message: %s",
                capitalize(type),
                sportType,
                facilityName,
                title,
                message.length() > 50 ? message.substring(0, 50) + "..." : message
        );

        return new NotificationItem(createdAt, formattedMessage);
    }

    /**
     * Converts an event log string into a formatted NotificationItem and extracts/parses the timestamp to Long.
     */
    private NotificationItem createEventLogItem(String logString) {
        Matcher matcher = EVENT_LOG_DATE_PATTERN.matcher(logString.trim());
        Long unixTimestamp = 0L;

        if (matcher.find()) {
            String isoTimestamp = matcher.group(1);
            try {
                LocalDateTime ldt = LocalDateTime.parse(isoTimestamp, FLEXIBLE_LOG_FORMATTER);
                unixTimestamp = ldt.toInstant(ZoneOffset.systemDefault().getRules().getOffset(ldt)).toEpochMilli();
            } catch (Exception e) {
                System.err.println("Failed to parse date from log string: " + logString + ". Error: " + e.getMessage());
            }
        }

        // CLEAN THE DISPLAY MESSAGE
        String cleanedMessage = logString
                .replaceFirst("^\\[[^]]+\\]\\s*", "")  // remove first [timestamp]
                .replaceFirst("^\\[[^]]+\\]\\s*", ""); // remove second [timestamp]

        String formatted = "📣 " + cleanedMessage.trim();

        return new NotificationItem(unixTimestamp, formatted);
    }


    /**
     * Simple helper to capitalize the first letter of a string.
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }


    // --- SEND NOTIFICATION + EMAIL TO ALL USERS (Kept as is) ---

    private void sendEventUpdateToAll(Event event, String action) {
        List<User> allUsers = userRepository.findAll();

        for (User user : allUsers) {

            try {
                // FULL MAIL
                emailService.sendEventEmail(
                        user.getEmail(),
                        event,
                        action
                );

                // DETAILED NOTIFICATION (Util class implementation is assumed)
                String updatedNotifications =
                        NotificationUtil.addEventNotification(
                                user.getNotifications(),
                                event,
                                action
                        );

                user.setNotifications(updatedNotifications);
                userRepository.save(user);

            } catch (Exception ignored) {
            }
        }
    }
}