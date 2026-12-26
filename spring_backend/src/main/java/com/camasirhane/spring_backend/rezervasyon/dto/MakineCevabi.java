package com.camasirhane.spring_backend.rezervasyon.dto;

import com.camasirhane.spring_backend.rezervasyon.AktifRezervasyonSorgusu.RezervasyonSaati;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record MakineCevabi(Long id, String ad, String tur, String durum, List<SaatCevabi> rezervasyonlar) {

    public record SaatCevabi(Long slotId, String baslangic, String bitis) {

        private static final DateTimeFormatter ISTANBUL_SAATI =
                DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneId.of("Europe/Istanbul"));

        public static SaatCevabi from(RezervasyonSaati saat) {
            return new SaatCevabi(
                    saat.slotId(),
                    ISTANBUL_SAATI.format(saat.baslangic()),
                    ISTANBUL_SAATI.format(saat.bitis()));
        }
    }
}
