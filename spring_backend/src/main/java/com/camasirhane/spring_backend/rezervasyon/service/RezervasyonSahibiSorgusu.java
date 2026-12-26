package com.camasirhane.spring_backend.rezervasyon.service;

@FunctionalInterface
public interface RezervasyonSahibiSorgusu {

    /** Kayıtlı sahibin kimliğini döndürür. Kayıt bulunamazsa sorgu hata verir. */
    long sahipIdGetir(long rezervasyonId);
}
