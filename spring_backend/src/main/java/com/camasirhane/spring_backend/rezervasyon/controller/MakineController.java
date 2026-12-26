package com.camasirhane.spring_backend.rezervasyon.controller;

import com.camasirhane.spring_backend.makine.MakineListeSorgusu;
import com.camasirhane.spring_backend.rezervasyon.AktifRezervasyonSorgusu;
import com.camasirhane.spring_backend.rezervasyon.dto.MakineCevabi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MakineController {
  private final MakineListeSorgusu makineListeSorgusu;
  private final AktifRezervasyonSorgusu aktifRezervasyonSorgusu;

  public MakineController(
      MakineListeSorgusu makineListeSorgusu, AktifRezervasyonSorgusu aktifRezervasyonSorgusu) {
    this.makineListeSorgusu = makineListeSorgusu;
    this.aktifRezervasyonSorgusu = aktifRezervasyonSorgusu;
  }

  @GetMapping("/api/makineler")
  public List<MakineCevabi> listele(@RequestParam("camasirhaneId") Long camasirhaneId) {
    var makineler = makineListeSorgusu.listele(camasirhaneId);
    var makineIdleri = makineler.stream().map(MakineListeSorgusu.MakineOzeti::id).toList();
    var makineyeGoreSaatler = aktifRezervasyonSorgusu.makineyeGoreListele(makineIdleri);

    return makineler.stream()
        .map(makine -> {
          var saatler = makineyeGoreSaatler.getOrDefault(makine.id(), List.of());
          return new MakineCevabi(
              makine.id(), makine.ad(), makine.tur(), makine.durum(),
              saatler.stream().map(MakineCevabi.SaatCevabi::from).toList());
        })
        .toList();
  }
}
