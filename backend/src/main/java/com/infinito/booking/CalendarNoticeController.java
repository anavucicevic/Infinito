package com.infinito.booking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CalendarNoticeController {

    private final CalendarNoticeRepository notices;
    private final LessonSlotRepository slots;

    @Value("${app.admin.password}")
    private String adminPassword;

    public CalendarNoticeController(
            CalendarNoticeRepository notices,
            LessonSlotRepository slots
    ) {
        this.notices = notices;
        this.slots = slots;
    }

    // Prikaz obaveštenja

    @GetMapping("/notices")
    public List<CalendarNotice> getNotices() {
        return notices.findAll();
    }

    // Dodavanje i izmena obaveštenja

    @PostMapping("/admin/notices")
    public synchronized ResponseEntity<?> saveNotice(
            @RequestHeader(
                    value = "X-Admin-Password",
                    required = false
            ) String password,
            @RequestBody CalendarNotice request
    ) {

        if (password == null
                || !password.equals(adminPassword)) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Pogrešna admin lozinka.")
            );
        }

        if (request.message == null
                || request.message.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Unesite tekst obaveštenja.")
            );
        }

        if (request.message.trim().length() > 500) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Obaveštenje je predugačko.")
            );
        }

        LocalDate date = request.date;

        CalendarNotice notice;

        if (request.slotId != null) {

            var slot = slots.findById(request.slotId);

            if (slot.isEmpty()) {
                return ResponseEntity.status(404).body(
                        Map.of("message", "Termin nije pronađen.")
                );
            }

            date = slot.get().startTime.toLocalDate();

            notice = notices
                    .findBySlotId(request.slotId)
                    .orElseGet(CalendarNotice::new);

        } else {

            if (date == null) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "Datum je obavezan.")
                );
            }

            notice = notices
                    .findByDateAndSlotIdIsNull(date)
                    .orElseGet(CalendarNotice::new);
        }

        notice.date = date;
        notice.slotId = request.slotId;
        notice.message = request.message.trim();

        return ResponseEntity.ok(notices.save(notice));
    }

    // Brisanje obaveštenja

    @DeleteMapping("/admin/notices/{id}")
    public ResponseEntity<?> deleteNotice(
            @PathVariable Long id,
            @RequestHeader(
                    value = "X-Admin-Password",
                    required = false
            ) String password
    ) {

        if (password == null
                || !password.equals(adminPassword)) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Pogrešna admin lozinka.")
            );
        }

        if (!notices.existsById(id)) {
            return ResponseEntity.status(404).body(
                    Map.of("message", "Obaveštenje nije pronađeno.")
            );
        }

        notices.deleteById(id);

        return ResponseEntity.ok(
                Map.of("message", "Obaveštenje je obrisano.")
        );
    }
}
