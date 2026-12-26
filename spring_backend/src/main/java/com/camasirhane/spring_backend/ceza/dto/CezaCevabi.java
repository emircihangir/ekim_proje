package com.camasirhane.spring_backend.ceza.dto;

import com.camasirhane.spring_backend.ceza.entity.Ceza;

import java.time.OffsetDateTime;

/** API'nin döndürdüğü ceza. Alanlar {@code arayuz/api/ceza_rapor.md} ile aynıdır. */
public record CezaCevabi(
        Long id,
        Long kullaniciId,
        Long cezaTuruId,
        String aciklama,
        OffsetDateTime olusturmaZamani) {

    public static CezaCevabi from(Ceza ceza) {
        return new CezaCevabi(
                ceza.getId(),
                ceza.getKullaniciId(),
                ceza.getCezaTuruId(),
                ceza.getAciklama(),
                ceza.getOlusturmaZamani());
    }
}
