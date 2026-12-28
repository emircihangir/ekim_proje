package com.camasirhane.spring_backend.ariza.repository;

import java.util.OptionalLong;

/** SQL 05 tablolarıyla çalışan, çağıran servisin transaction'ına katılan kayıt işlemleri. */
public interface ArizaKayitlari {

    long arizaOlustur(long makineId, long bildirenId, String aciklama);

    /** Arızalı makinenin çamaşırhanesini ve kurumunu bulur, bulunmayan arızada HTTP 404 üretir. */
    ArizaYeri yeriBul(long arizaId);

    /**
     * Açık arızayı kilitleyip bakım prosedürünü çağırır ve makine kimliğini döndürür.
     * Kapanmış arızada boş sonuç döndürür, bulunmayan arızada HTTP 404 üretir.
     */
    OptionalLong bakimKaydet(long arizaId, long gorevliId, String aciklama);

    record ArizaYeri(long camasirhaneId, long yurtId) {
    }
}
