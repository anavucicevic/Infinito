package com.infinito.booking;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "calendar_notices")
public class CalendarNotice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public LocalDate date;

    public Long slotId;

    @Column(nullable = false, length = 500)
    public String message;

    public CalendarNotice() {
    }

    public CalendarNotice(
            LocalDate date,
            Long slotId,
            String message
    ) {
        this.date = date;
        this.slotId = slotId;
        this.message = message;
    }
}
