package com.camasirhane.spring_backend.kullanici.controller;

import com.camasirhane.spring_backend.kullanici.dto.DavetCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetHedefleriCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetIstegi;
import com.camasirhane.spring_backend.kullanici.service.DavetService;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** Yalnız yöneticiye açıktır. Örnek istek ve cevaplar: {@code arayuz/api/kayit.md}. */
@RestController
public class DavetController {

  private final DavetService davetService;

  public DavetController(DavetService davetService) {
    this.davetService = davetService;
  }

  @GetMapping("/api/davetler/hedefler")
  public DavetHedefleriCevabi hedefler(
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
    return davetService.hedefleriGetir(authorization);
  }

  @PostMapping("/api/davetler")
  public ResponseEntity<DavetCevabi> olustur(
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
      @RequestBody DavetIstegi istek) {
    DavetCevabi cevap = davetService.olustur(authorization, istek);
    return ResponseEntity.status(HttpStatus.CREATED)
        .cacheControl(CacheControl.noStore())
        .body(cevap);
  }
}
