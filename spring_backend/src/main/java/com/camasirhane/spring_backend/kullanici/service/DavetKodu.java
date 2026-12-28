package com.camasirhane.spring_backend.kullanici.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Pattern;

/** Davet kodunun biçimi ve veritabanında saklanan özeti. */
final class DavetKodu {

  /** Birbirine karışan I, O, 0 ve 1 yoktur. */
  private static final String ALFABE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

  private static final int UZUNLUK = 16;
  private static final int GRUP_UZUNLUGU = 4;

  /** Klavyelerin otomatik koyduğu uzun tire ve bölünemez boşluk da ayraç sayılır. */
  private static final Pattern AYRACLAR = Pattern.compile("[\\s\\p{Z}\\p{Pd}]+");

  private static final SecureRandom RASTGELE = new SecureRandom();

  private DavetKodu() {}

  /** Örnek biçim: {@code ABCD-EFGH-JKLM-NPQR}. */
  static String uret() {
    var kod = new StringBuilder();
    for (int i = 0; i < UZUNLUK; i++) {
      if (i > 0 && i % GRUP_UZUNLUGU == 0) {
        kod.append('-');
      }
      kod.append(ALFABE.charAt(RASTGELE.nextInt(ALFABE.length())));
    }
    return kod.toString();
  }

  /** Kodun ayraçsız, büyük harfli halinin küçük harfli onaltılık SHA-256 özeti. */
  static String ozetle(String kod) {
    String yalin = AYRACLAR.matcher(kod).replaceAll("").toUpperCase(Locale.ROOT);
    try {
      byte[] ozet =
          MessageDigest.getInstance("SHA-256").digest(yalin.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(ozet);
    } catch (NoSuchAlgorithmException hata) {
      throw new IllegalStateException(hata);
    }
  }
}
