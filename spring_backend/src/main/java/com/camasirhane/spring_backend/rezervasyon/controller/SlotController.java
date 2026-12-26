package com.camasirhane.spring_backend.rezervasyon.controller;

import com.camasirhane.spring_backend.kullanici.OgrenciOturumu;
import com.camasirhane.spring_backend.rezervasyon.dto.SlotCevabi;
import com.camasirhane.spring_backend.rezervasyon.service.SlotService;

import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SlotController {

  private final OgrenciOturumu ogrenciOturumu;
  private final SlotService slotService;

  public SlotController(OgrenciOturumu ogrenciOturumu, SlotService slotService) {
    this.ogrenciOturumu = ogrenciOturumu;
    this.slotService = slotService;
  }

  @GetMapping("/api/makineler/{makineId}/slotlar")
  public List<SlotCevabi> bosSlotlar(
          @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
          @PathVariable("makineId") @Positive Long makineId,
          @RequestParam("tarih") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tarih) {
    ogrenciOturumu.ogrenciId(authorization);
    return slotService.bosSlotlariListele(makineId, tarih);
  }
}