package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.OturumKimligi;
import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.kullanici.dto.DavetCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetHedefleriCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetIstegi;
import com.camasirhane.spring_backend.kullanici.repository.DavetRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Yöneticinin davet işlemleri. Kurum her zaman oturumdan alınır. */
@Service
public class DavetService {

  private static final Duration GECERLILIK = Duration.ofHours(24);

  private final OturumSorgusu oturumlar;
  private final DavetRepository davetler;

  public DavetService(OturumSorgusu oturumlar, DavetRepository davetler) {
    this.oturumlar = oturumlar;
    this.davetler = davetler;
  }

  @Transactional(readOnly = true)
  public DavetHedefleriCevabi hedefleriGetir(String authorization) {
    long yurtId = yoneticininKurumu(authorization);
    return new DavetHedefleriCevabi(
        davetler.kurumunOdalari(yurtId), davetler.kurumunCamasirhaneleri(yurtId));
  }

  /** Hedefin bulunmaması ile başka kuruma ait olması aynı cevabı verir. */
  @Transactional
  public DavetCevabi olustur(String authorization, DavetIstegi istek) {
    long yurtId = yoneticininKurumu(authorization);
    KullaniciRolu rol = davetRolu(istek.rol());

    Long odaId = null;
    Long camasirhaneId = null;
    boolean hedefKurumda;
    if (rol == KullaniciRolu.OGRENCI) {
      if (istek.odaId() == null || istek.camasirhaneId() != null) {
        throw new GecersizIstekException("Öğrenci daveti için yalnızca odaId gönderilmelidir.");
      }
      odaId = tamSayi(istek.odaId(), "odaId");
      hedefKurumda = davetler.odaKurumda(odaId, yurtId);
    } else {
      if (istek.camasirhaneId() == null || istek.odaId() != null) {
        throw new GecersizIstekException(
            "Görevli daveti için yalnızca camasirhaneId gönderilmelidir.");
      }
      camasirhaneId = tamSayi(istek.camasirhaneId(), "camasirhaneId");
      hedefKurumda = davetler.camasirhaneKurumda(camasirhaneId, yurtId);
    }
    if (!hedefKurumda) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    String kod = DavetKodu.uret();
    OffsetDateTime sonKullanim =
        davetler.ekle(yurtId, rol, odaId, camasirhaneId, DavetKodu.ozetle(kod), GECERLILIK);
    return new DavetCevabi(kod, sonKullanim);
  }

  private long yoneticininKurumu(String authorization) {
    OturumKimligi kimlik = oturumlar.kimlikGetir(authorization);
    kimlik.rolDogrula(KullaniciRolu.YONETICI);
    return kimlik.yurtId();
  }

  private static KullaniciRolu davetRolu(String rol) {
    if (KullaniciRolu.OGRENCI.name().equals(rol)) {
      return KullaniciRolu.OGRENCI;
    }
    if (KullaniciRolu.GOREVLI.name().equals(rol)) {
      return KullaniciRolu.GOREVLI;
    }
    throw new GecersizIstekException("Rol OGRENCI veya GOREVLI olmalıdır.");
  }

  private static long tamSayi(BigDecimal deger, String alan) {
    try {
      return deger.longValueExact();
    } catch (ArithmeticException hata) {
      throw new GecersizIstekException(alan + " geçerli bir tam sayı olmalıdır.");
    }
  }
}
