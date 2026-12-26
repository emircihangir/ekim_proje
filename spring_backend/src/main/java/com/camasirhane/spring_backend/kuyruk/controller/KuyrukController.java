package com.camasirhane.spring_backend.kuyruk.controller;

import com.camasirhane.spring_backend.kullanici.OgrenciOturumu;
import com.camasirhane.spring_backend.kuyruk.dto.BeklemeKaydiCevabi;
import com.camasirhane.spring_backend.kuyruk.dto.KatilmaIstegi;
import com.camasirhane.spring_backend.kuyruk.service.KuyrukServisi;
import com.camasirhane.spring_backend.kuyruk.service.ZatenKuyruktaException;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Örnek istek ve cevaplar: {@code arayuz/api/kuyruk_bildirim.md}. */
@RestController
@RequestMapping("/api")
public class KuyrukController {

    private final KuyrukServisi kuyrukServisi;
    private final OgrenciOturumu oturumServisi;

    public KuyrukController(KuyrukServisi kuyrukServisi, OgrenciOturumu oturumServisi) {
        this.kuyrukServisi = kuyrukServisi;
        this.oturumServisi = oturumServisi;
    }

    @PostMapping("/kuyruk")
    @ResponseStatus(HttpStatus.CREATED)
    public BeklemeKaydiCevabi katil(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @Valid @RequestBody KatilmaIstegi istek) {
        return kuyrukServisi.katil(oturumServisi.ogrenciId(authorization), istek.slotId());
    }

    @GetMapping("/kuyrugum")
    public List<BeklemeKaydiCevabi> kuyrugum(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return kuyrukServisi.kuyrugum(oturumServisi.ogrenciId(authorization));
    }

    @DeleteMapping("/kuyruk/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ayril(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable("id") long id) {
        kuyrukServisi.ayril(oturumServisi.ogrenciId(authorization), id);
    }

    @ExceptionHandler(ZatenKuyruktaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> zatenKuyrukta() {
        return Map.of("kod", ZatenKuyruktaException.KOD);
    }
}
