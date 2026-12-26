package com.camasirhane.spring_backend.rapor.controller;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.rapor.dto.RaporOzeti;
import com.camasirhane.spring_backend.rapor.service.RaporFacade;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Yalnız yöneticiye açıktır. Örnek cevaplar: {@code arayuz/api/ceza_rapor.md}. */
@RestController
public class RaporController {

    private final RaporFacade raporFacade;
    private final OturumSorgusu oturumServisi;

    public RaporController(RaporFacade raporFacade, OturumSorgusu oturumServisi) {
        this.raporFacade = raporFacade;
        this.oturumServisi = oturumServisi;
    }

    @GetMapping("/api/raporlar/ozet")
    public RaporOzeti ozet(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        oturumServisi.kimlikGetir(authorization).rolDogrula(KullaniciRolu.YONETICI);
        return raporFacade.ozetGetir();
    }
}
