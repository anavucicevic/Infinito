package com.infinito.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface CalendarNoticeRepository
        extends JpaRepository<CalendarNotice, Long> {

    Optional<CalendarNotice> findByDateAndSlotIdIsNull(
            LocalDate date
    );

    Optional<CalendarNotice> findBySlotId(Long slotId);
}
