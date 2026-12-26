package com.camasirhane.spring_backend.rezervasyon.service;

import com.camasirhane.spring_backend.rezervasyon.dto.RezervasyonCevabi;

/** Komutların çağırdığı ve rezervasyon servisinin uyguladığı işlemler. */
public interface RezervasyonIslemleri {

    RezervasyonCevabi olustur(long kullaniciId, long slotId);

    void iptalEt(long kullaniciId, long rezervasyonId);
}
