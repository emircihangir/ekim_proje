package com.camasirhane.spring_backend.rezervasyon.dto;

import com.camasirhane.spring_backend.rezervasyon.entity.Rezervasyon;
import com.camasirhane.spring_backend.rezervasyon.entity.Slot;

import java.time.OffsetDateTime;

/** Başarıyla oluşturulan rezervasyonun API alanları. */
public record RezervasyonCevabi(
        long id,
        long slotId,
        long makineId,
        OffsetDateTime baslangic,
        OffsetDateTime bitis,
        String durum) {

    public static RezervasyonCevabi from(Rezervasyon rezervasyon) {
        Slot slot = rezervasyon.getSlot();
        return new RezervasyonCevabi(rezervasyon.getId(), slot.getId(), slot.getMakineId(),
                slot.getBaslangic(), slot.getBitis(), rezervasyon.getDurum().name());
    }
}
