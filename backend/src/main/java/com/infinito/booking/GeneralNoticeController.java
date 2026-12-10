package com.infinito.booking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class GeneralNoticeController {

    private final GeneralNoticeRepository notices;

    @Value("${app.admin.password}")
    private String adminPassword;

    public GeneralNoticeController(
            GeneralNoticeRepository notices
    ) {
        this.notices = notices;
    }

    // Prikaz obaveštenja

    @GetMapping("/general-notice")
    public ResponseEntity<?> getNotice() {

        return notices.findById(1L)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.noContent().build()
                );
    }

    // Dodavanje obaveštenja

    @PostMapping("/admin/general-notice")
    public synchronized ResponseEntity<?> addNotice(
            @RequestHeader(
                    value = "X-Admin-Password",
                    required = false
            ) String password,
            @RequestBody GeneralNotice request
    ) {

        if (!isAdmin(password)) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Pogrešna admin lozinka.")
            );
        }

        if (notices.existsById(1L)) {
            return ResponseEntity.status(409).body(
                    Map.of("message", "Obaveštenje već postoji.")
            );
        }

        if (!isValid(request)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Neispravan naslov ili tekst.")
            );
        }

        GeneralNotice notice = new GeneralNotice(
                request.title.trim(),
                request.message.trim()
        );

        return ResponseEntity.ok(notices.save(notice));
    }

    // Izmena obaveštenja

    @PutMapping("/admin/general-notice")
    public synchronized ResponseEntity<?> updateNotice(
            @RequestHeader(
                    value = "X-Admin-Password",
                    required = false
            ) String password,
            @RequestBody GeneralNotice request
    ) {

        if (!isAdmin(password)) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Pogrešna admin lozinka.")
            );
        }

        var existing = notices.findById(1L);

        if (existing.isEmpty()) {
            return ResponseEntity.status(404).body(
                    Map.of("message", "Obaveštenje ne postoji.")
            );
        }

        if (!isValid(request)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Neispravan naslov ili tekst.")
            );
        }

        GeneralNotice notice = existing.get();

        notice.title = request.title.trim();
        notice.message = request.message.trim();

        return ResponseEntity.ok(notices.save(notice));
    }

    // Brisanje obaveštenja

    @DeleteMapping("/admin/general-notice")
    public synchronized ResponseEntity<?> deleteNotice(
            @RequestHeader(
                    value = "X-Admin-Password",
                    required = false
            ) String password
    ) {

        if (!isAdmin(password)) {
            return ResponseEntity.status(401).body(
                    Map.of("message", "Pogrešna admin lozinka.")
            );
        }

        if (!notices.existsById(1L)) {
            return ResponseEntity.status(404).body(
                    Map.of("message", "Obaveštenje ne postoji.")
            );
        }

        notices.deleteById(1L);

        return ResponseEntity.ok(
                Map.of("message", "Obaveštenje je obrisano.")
        );
    }

    // Provera admin lozinke

    private boolean isAdmin(String password) {
        return password != null
                && password.equals(adminPassword);
    }

    // Provera unetih podataka

    private boolean isValid(GeneralNotice request) {
        return request.title != null
                && !request.title.isBlank()
                && request.title.trim().length() <= 150
                && request.message != null
                && !request.message.isBlank()
                && request.message.trim().length() <= 3000;
    }
}
