package com.camasirhane.spring_backend.kullanici.controller;

import com.camasirhane.spring_backend.kullanici.dto.KurumKayitCevabi;
import com.camasirhane.spring_backend.kullanici.dto.KurumKayitIstegi;
import com.camasirhane.spring_backend.kullanici.service.KurumService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Örnek istek ve cevaplar: {@code arayuz/api/kurumlar.md}. */
@RestController
public class KurumController {

  private final KurumService kurumService;

  public KurumController(KurumService kurumService) {
    this.kurumService = kurumService;
  }

  @PostMapping("/api/kurumlar")
  @ResponseStatus(HttpStatus.CREATED)
  public KurumKayitCevabi kaydet(@Valid @RequestBody KurumKayitIstegi istek) {
    return kurumService.kaydet(istek);
  }
}
