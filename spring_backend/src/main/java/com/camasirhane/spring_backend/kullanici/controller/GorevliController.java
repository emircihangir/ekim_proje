package com.camasirhane.spring_backend.kullanici.controller;

import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitIstegi;
import com.camasirhane.spring_backend.kullanici.service.GorevliKayitService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Örnek istek ve cevaplar: {@code arayuz/api/kayit.md}. */
@RestController
public class GorevliController {

  private final GorevliKayitService gorevliKayitService;

  public GorevliController(GorevliKayitService gorevliKayitService) {
    this.gorevliKayitService = gorevliKayitService;
  }

  @PostMapping("/api/gorevliler")
  @ResponseStatus(HttpStatus.CREATED)
  public DavetliKayitCevabi kaydet(@Valid @RequestBody DavetliKayitIstegi istek) {
    return gorevliKayitService.kaydet(istek);
  }
}
