package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitCevabi;
import com.camasirhane.spring_backend.kullanici.dto.DavetliKayitIstegi;
import com.camasirhane.spring_backend.kullanici.repository.DavetRepository.DavetKaydi;
import com.camasirhane.spring_backend.kullanici.repository.KullaniciRepository;

import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GorevliKayitService {

  private final DavetKullanimService davetler;
  private final KullaniciRepository kullanicilar;
  private final Pbkdf2PasswordEncoder parolalar;

  public GorevliKayitService(
      DavetKullanimService davetler,
      KullaniciRepository kullanicilar,
      Pbkdf2PasswordEncoder parolalar) {
    this.davetler = davetler;
    this.kullanicilar = kullanicilar;
    this.parolalar = parolalar;
  }

  /** Hesabı davetteki çamaşırhaneye açar ve daveti tüketir. Hata olursa davet kullanılabilir kalır. */
  @Transactional
  public DavetliKayitCevabi kaydet(DavetliKayitIstegi istek) {
    // Yavaş olan parola özeti, kilit kısa sürsün diye önce hesaplanır.
    String sifreHash = parolalar.encode(istek.sifre());

    DavetKaydi davet = davetler.kilitleVeDogrula(istek.davetKodu(), KullaniciRolu.GOREVLI);
    long kullaniciId =
        kullanicilar.gorevliEkle(
            davet.camasirhaneId(), istek.ad(), istek.soyad(), istek.eposta(), sifreHash);
    davetler.tuket(davet);

    return new DavetliKayitCevabi(kullaniciId);
  }
}
