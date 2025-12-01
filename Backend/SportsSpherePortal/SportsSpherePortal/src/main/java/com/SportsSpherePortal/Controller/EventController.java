package com.SportsSpherePortal.Controller;

import com.SportsSpherePortal.Entity.Event;
import com.SportsSpherePortal.Service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    // CREATE EVENT (ADMIN ONLY)
    @PostMapping("/create/{adminId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Event> createEvent(@RequestBody Event event,
                                             @PathVariable Long adminId) {
        Event createdEvent = eventService.createEvent(event, adminId);
        return ResponseEntity.ok(createdEvent);
    }

    // UPDATE EVENT (ADMIN ONLY)
    @PutMapping("/update/{eventId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Event updateEvent(
            @PathVariable Long eventId,
            @RequestBody Event updatedEvent) {
        return eventService.updateEvent(eventId, updatedEvent);
    }

    // DELETE EVENT (ADMIN ONLY)
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteEvent(@PathVariable Long id) {
        return eventService.deleteEvent(id);
    }

    //GET ALL NOTIFICATONS OF A USER
    @GetMapping("/{userId}/notifications")
    public ResponseEntity<List<String>> getNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(eventService.getUserNotifications(userId));
    }

    //GET ALL EVENTS
    @GetMapping("/all")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }
}
