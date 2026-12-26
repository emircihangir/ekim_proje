package com.camasirhane.spring_backend.bildirim.controller;

import com.camasirhane.spring_backend.bildirim.dto.BildirimCevabi;
import com.camasirhane.spring_backend.bildirim.service.BildirimService;
import com.camasirhane.spring_backend.kullanici.OgrenciOturumu;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Örnek cevaplar: {@code arayuz/api/kuyruk_bildirim.md}. */
@RestController
public class BildirimController {

    private final BildirimService bildirimService;
    private final OgrenciOturumu oturumServisi;

    public BildirimController(BildirimService bildirimService, OgrenciOturumu oturumServisi) {
        this.bildirimService = bildirimService;
        this.oturumServisi = oturumServisi;
    }

    @GetMapping("/api/bildirimlerim")
    public List<BildirimCevabi> bildirimlerim(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return bildirimService.bildirimleriGetir(oturumServisi.ogrenciId(authorization));
    }
}
