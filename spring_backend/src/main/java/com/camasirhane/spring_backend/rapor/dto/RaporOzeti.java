package com.camasirhane.spring_backend.rapor.dto;

import java.util.List;

/** Yönetici raporunda gösterilen üç sorgunun birleşik sonucu. */
public record RaporOzeti(
        List<MakineRezervasyonSayisi> makineRezervasyonSayilari,
        long acikArizaSayisi,
        long toplamCezaSayisi) {

    public RaporOzeti {
        makineRezervasyonSayilari = List.copyOf(makineRezervasyonSayilari);
    }

    public record MakineRezervasyonSayisi(long makineId, long aktifRezervasyonSayisi) {
    }
}
