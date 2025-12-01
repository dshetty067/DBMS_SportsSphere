package com.SportsSpherePortal.Util;

import com.SportsSpherePortal.Entity.Event;

public class EventFormatterUtil {

    public static String formatEventDetails(Event event) {
        return """
📢 Sports Event Update!

Title: %s

Description:
%s

Sport Type: %s
Date: %s
Time: %s
Venue: %s

Registration Link:
%s
""".formatted(
                event.getTitle(),
                event.getDescription(),
                event.getSportType(),
                event.getDate(),
                event.getTime(),
                event.getVenue(),
                event.getRegistrationLink()
        );
    }

    public static String formatNotification(Event event, String action) {
        return """
[%s] Event %s: %s on %s at %s
""".formatted(
                java.time.LocalDateTime.now(),
                action,
                event.getTitle(),
                event.getDate(),
                event.getVenue()
        );
    }
}
