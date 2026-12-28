package com.camasirhane.spring_backend.kullanici.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Metotlar kendi transaction'ını açmaz, çağıran servisin transaction'ına katılır. */
@Repository
public class KurumRepository {

  private final JdbcClient jdbc;

  public KurumRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public long yurtEkle(String tur, String ad, String adres, int kapasite) {
    return jdbc.sql(
            """
            insert into yurt (tur, ad, adres, kapasite)
            values (:tur, :ad, :adres, :kapasite)
            returning id
            """)
        .param("tur", tur)
        .param("ad", ad)
        .param("adres", adres)
        .param("kapasite", kapasite)
        .query(Long.class)
        .single();
  }

  /** İlk blok 1 katlı eklenir. */
  public long ilkBlokEkle(long yurtId, String ad) {
    return jdbc.sql(
            """
            insert into blok (yurt_id, ad, kat_sayisi)
            values (:yurtId, :ad, 1)
            returning id
            """)
        .param("yurtId", yurtId)
        .param("ad", ad)
        .query(Long.class)
        .single();
  }

  /** İlk oda kat 0'da ve 1 kişilik eklenir. */
  public void ilkOdaEkle(long blokId, String odaNo) {
    jdbc.sql(
            """
            insert into oda (blok_id, oda_no, kat, kapasite)
            values (:blokId, :odaNo, 0, 1)
            """)
        .param("blokId", blokId)
        .param("odaNo", odaNo)
        .update();
  }

  /** İlk çamaşırhane kat 0'da, 08:00–22:00 saatleriyle eklenir. */
  public void ilkCamasirhaneEkle(long blokId, String ad) {
    jdbc.sql(
            """
            insert into camasirhane (blok_id, ad, kat, acilis_saati, kapanis_saati)
            values (:blokId, :ad, 0, time '08:00', time '22:00')
            """)
        .param("blokId", blokId)
        .param("ad", ad)
        .update();
  }
}
