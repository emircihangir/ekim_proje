package com.camasirhane.spring_backend.kullanici.service;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.OturumKimligi;
import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.kullanici.dto.OturumCevabi;
import com.camasirhane.spring_backend.kullanici.repository.KullaniciRepository;
import com.camasirhane.spring_backend.kullanici.repository.KullaniciRepository.GirisKaydi;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OturumService implements OturumSorgusu {

  private static final Pattern PAROLA_OZETI = Pattern.compile("[0-9a-f]{96}");

  private final KullaniciRepository kullanicilar;
  private final Pbkdf2PasswordEncoder parolalar;
  private final String yedekParolaOzeti;
  private final SecureRandom rastgele = new SecureRandom();
  private final Cache<String, OturumKimligi> oturumlar =
      Caffeine.newBuilder().expireAfterWrite(Duration.ofHours(8)).maximumSize(10_000).build();

  public OturumService(KullaniciRepository kullanicilar, Pbkdf2PasswordEncoder parolalar) {
    this.kullanicilar = kullanicilar;
    this.parolalar = parolalar;
    this.yedekParolaOzeti = parolalar.encode("");
  }

  public OturumCevabi girisYap(String eposta, String sifre) {
    var kayit = kullanicilar.epostayaGoreBul(eposta.strip());
    var parolaOzeti =
        kayit.map(GirisKaydi::sifreHash).filter(ozet -> PAROLA_OZETI.matcher(ozet).matches());

    boolean parolaDogru = parolalar.matches(sifre, parolaOzeti.orElse(yedekParolaOzeti));
    if (!parolaDogru || parolaOzeti.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    GirisKaydi kullanici = kayit.orElseThrow();
    var kimlik = new OturumKimligi(
        kullanici.kullaniciId(),
        KullaniciRolu.valueOf(kullanici.rol()),
        kullanici.camasirhaneId(),
        kullanici.yurtId());

    byte[] tokenVerisi = new byte[32];
    rastgele.nextBytes(tokenVerisi);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenVerisi);
    oturumlar.put(token, kimlik);

    return new OturumCevabi(
        token,
        kimlik.kullaniciId(),
        kimlik.rol().name(),
        kimlik.camasirhaneId(),
        kullanici.kurumAdi());
  }

  @Override
  public long ogrenciId(String authorization) {
    OturumKimligi kimlik = kimlikGetir(authorization);
    kimlik.rolDogrula(KullaniciRolu.OGRENCI);
    return kimlik.kullaniciId();
  }

  @Override
  public OturumKimligi kimlikGetir(String authorization) {
    String bearer = "Bearer ";
    if (authorization == null
        || !authorization.regionMatches(true, 0, bearer, 0, bearer.length())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    String token = authorization.substring(bearer.length());
    OturumKimligi kimlik = oturumlar.getIfPresent(token);
    if (kimlik == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    return kimlik;
  }
}
