package com.camasirhane.spring_backend.kullanici.repository;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;

import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class KullaniciRepository {

  /** PostgreSQL'in benzersizlik ihlali kodu. */
  private static final String BENZERSIZLIK_IHLALI = "23505";

  private static final String EPOSTA_KISITI = "uq_kullanici_eposta";

  private final JdbcClient jdbc;

  public KullaniciRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public Optional<GirisKaydi> epostayaGoreBul(String eposta) {
    return jdbc.sql(
            """
            select k.id, r.ad as rol, k.sifre_hash, k.yurt_id, y.ad as kurum_adi,
                   coalesce(k.camasirhane_id,
                            (select min(c.id)
                             from camasirhane c
                             where c.blok_id = o.blok_id)) as camasirhane_id
            from kullanici k
            join rol r on r.id = k.rol_id
            left join oda o on o.id = k.oda_id
            left join camasirhane gc on gc.id = k.camasirhane_id
            left join blok b on b.id = coalesce(o.blok_id, gc.blok_id)
            left join yurt y on y.id = coalesce(k.yurt_id, b.yurt_id)
            where lower(k.eposta) = lower(:eposta)
            """)
        .param("eposta", eposta)
        .query((rs, rowNum) ->
            new GirisKaydi(
                rs.getLong("id"),
                rs.getString("rol"),
                rs.getObject("camasirhane_id", Long.class),
                rs.getObject("yurt_id", Long.class),
                rs.getString("kurum_adi"),
                rs.getString("sifre_hash")))
        .optional();
  }

  /**
   * Yöneticiyi yalnızca kurumuna bağlı olarak ekler.
   *
   * @throws EpostaKayitliException e-posta başka bir hesapta kayıtlıysa
   */
  public long yoneticiEkle(
      long yurtId, String ad, String soyad, String eposta, String sifreHash) {
    return ekle(KullaniciRolu.YONETICI, null, null, yurtId, ad, soyad, eposta, sifreHash);
  }

  /**
   * Öğrenciyi yalnızca odasına bağlı olarak ekler.
   *
   * @throws EpostaKayitliException e-posta başka bir hesapta kayıtlıysa
   */
  public long ogrenciEkle(
      long odaId, String ad, String soyad, String eposta, String sifreHash) {
    return ekle(KullaniciRolu.OGRENCI, odaId, null, null, ad, soyad, eposta, sifreHash);
  }

  /**
   * Görevliyi yalnızca çamaşırhanesine bağlı olarak ekler.
   *
   * @throws EpostaKayitliException e-posta başka bir hesapta kayıtlıysa
   */
  public long gorevliEkle(
      long camasirhaneId, String ad, String soyad, String eposta, String sifreHash) {
    return ekle(KullaniciRolu.GOREVLI, null, camasirhaneId, null, ad, soyad, eposta, sifreHash);
  }

  /**
   * Yinelenen e-postayı benzersiz indeks engeller, böylece aynı anda gelen iki istekten de yalnız
   * biri kayıt oluşturur.
   */
  private long ekle(
      KullaniciRolu rol,
      Long odaId,
      Long camasirhaneId,
      Long yurtId,
      String ad,
      String soyad,
      String eposta,
      String sifreHash) {
    try {
      return jdbc.sql(
              """
              insert into kullanici
                (rol_id, oda_id, camasirhane_id, yurt_id, ad, soyad, eposta, sifre_hash)
              values ((select id from rol where ad = :rol), :odaId, :camasirhaneId, :yurtId,
                      :ad, :soyad, :eposta, :sifreHash)
              returning id
              """)
          .param("rol", rol.name())
          .param("odaId", odaId, Types.BIGINT)
          .param("camasirhaneId", camasirhaneId, Types.BIGINT)
          .param("yurtId", yurtId, Types.BIGINT)
          .param("ad", ad)
          .param("soyad", soyad)
          .param("eposta", eposta)
          .param("sifreHash", sifreHash)
          .query(Long.class)
          .single();
    } catch (DataIntegrityViolationException hata) {
      if (epostaKayitli(hata)) {
        throw new EpostaKayitliException(hata);
      }
      throw hata;
    }
  }

  private static boolean epostaKayitli(DataIntegrityViolationException hata) {
    return hata.getMostSpecificCause() instanceof SQLException sql
        && BENZERSIZLIK_IHLALI.equals(sql.getSQLState())
        && sql.getMessage().contains(EPOSTA_KISITI);
  }

  public record GirisKaydi(
      long kullaniciId,
      String rol,
      Long camasirhaneId,
      Long yurtId,
      String kurumAdi,
      String sifreHash) {}
}
