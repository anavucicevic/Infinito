package com.infinito.booking;

import jakarta.persistence.*;

@Entity
@Table(name = "general_notice")
public class GeneralNotice {

    @Id
    public Long id;

    @Column(nullable = false, length = 150)
    public String title;

    @Column(nullable = false, length = 3000)
    public String message;

    public GeneralNotice() {
    }

    public GeneralNotice(String title, String message) {
        this.id = 1L;
        this.title = title;
        this.message = message;
    }
}
