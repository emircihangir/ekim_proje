package com.camasirhane.spring_backend.kullanici.controller;

import com.camasirhane.spring_backend.kullanici.dto.GirisIstegi;
import com.camasirhane.spring_backend.kullanici.dto.OturumCevabi;
import com.camasirhane.spring_backend.kullanici.service.OturumService;

import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OturumController {

  private final OturumService oturumService;

  public OturumController(OturumService oturumService) {
    this.oturumService = oturumService;
  }

  @PostMapping("/api/oturum")
  public ResponseEntity<OturumCevabi> girisYap(@Valid @RequestBody GirisIstegi istek) {
    OturumCevabi cevap = oturumService.girisYap(istek.eposta(), istek.sifre());
    return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(cevap);
  }
}