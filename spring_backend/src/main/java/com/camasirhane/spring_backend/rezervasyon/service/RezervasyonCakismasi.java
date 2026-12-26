package com.camasirhane.spring_backend.rezervasyon.service;

public final class RezervasyonCakismasi extends RuntimeException {
    private final String kod;

    RezervasyonCakismasi(String kod) {
        super(kod);
        this.kod = kod;
    }

    public String kod() { return kod; }
}
