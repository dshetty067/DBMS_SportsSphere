package com.SportsSpherePortal.Util;

import com.SportsSpherePortal.Entity.Event;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

public class NotificationUtil {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static String addNotification(String existingJson, String message) {
        try {
            List<String> notifications;

            if (existingJson == null || existingJson.isEmpty()) {
                notifications = new ArrayList<>();
            } else {
                notifications = mapper.readValue(existingJson, new TypeReference<List<String>>() {});
            }

            notifications.add("[%s] %s".formatted(java.time.LocalDateTime.now(), message));
            return mapper.writeValueAsString(notifications);

        } catch (Exception e) {
            throw new RuntimeException("Error updating notifications", e);
        }
    }

    public static String addEventNotification(String existingJson, Event event, String action) {
        String formatted = EventFormatterUtil.formatNotification(event, action);
        return addNotification(existingJson, formatted);
    }
}
