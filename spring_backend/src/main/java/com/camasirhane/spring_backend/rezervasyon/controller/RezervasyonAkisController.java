package com.camasirhane.spring_backend.rezervasyon.controller;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.rezervasyon.service.RezervasyonAkisServisi;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class RezervasyonAkisController {
    private final OturumSorgusu oturumlar;
    private final RezervasyonAkisServisi akislar;

    public RezervasyonAkisController(OturumSorgusu oturumlar, RezervasyonAkisServisi akislar) {
        this.oturumlar = oturumlar;
        this.akislar = akislar;
    }

    @GetMapping(path = "/api/rezervasyonlar/akisi", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter akis(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        var kimlik = oturumlar.kimlikGetir(authorization);
        kimlik.rolDogrula(KullaniciRolu.OGRENCI);
        if (kimlik.camasirhaneId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return akislar.aboneOl(authorization, kimlik.camasirhaneId());
    }
}
