package com.camasirhane.spring_backend.rezervasyon.service.command;

/** Rezervasyon isteğini çalıştıran komut. {@code Void}, gövdesiz sonucu temsil eder. */
public interface RezervasyonCommand<Sonuc> {

    Sonuc calistir();
}
