package com.camasirhane.spring_backend.rezervasyon.controller;

import com.camasirhane.spring_backend.kullanici.OgrenciOturumu;
import com.camasirhane.spring_backend.rezervasyon.dto.OlusturmaIstegi;
import com.camasirhane.spring_backend.rezervasyon.dto.RezervasyonCevabi;
import com.camasirhane.spring_backend.rezervasyon.service.RezervasyonCakismasi;
import com.camasirhane.spring_backend.rezervasyon.service.RezervasyonServisi;
import com.camasirhane.spring_backend.rezervasyon.service.command.RezervasyonIptalCommand;
import com.camasirhane.spring_backend.rezervasyon.service.command.RezervasyonOlusturCommand;
import com.camasirhane.spring_backend.rezervasyon.service.command.RezervasyonYetkiProxy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RezervasyonController {
    private final RezervasyonServisi servis;
    private final OgrenciOturumu oturumlar;

    public RezervasyonController(RezervasyonServisi servis, OgrenciOturumu oturumlar) {
        this.servis = servis;
        this.oturumlar = oturumlar;
    }

    @PostMapping("/rezervasyonlar")
    @ResponseStatus(HttpStatus.CREATED)
    public RezervasyonCevabi olustur(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @Valid @RequestBody OlusturmaIstegi istek) {
        long kullaniciId = oturumlar.ogrenciId(authorization);
        return new RezervasyonOlusturCommand(servis, kullaniciId, istek.slotId()).calistir();
    }

    @GetMapping("/rezervasyonlarim")
    public List<RezervasyonCevabi> rezervasyonlarim(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return servis.rezervasyonlarim(oturumlar.ogrenciId(authorization));
    }

    @DeleteMapping("/rezervasyonlar/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void iptal(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable("id") @Positive long id) {
        var komut = new RezervasyonIptalCommand(servis, oturumlar.ogrenciId(authorization), id);
        new RezervasyonYetkiProxy(komut, servis).calistir();
    }

    @ExceptionHandler(RezervasyonCakismasi.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> cakisma(RezervasyonCakismasi hata) {
        return Map.of("kod", hata.kod());
    }
}
