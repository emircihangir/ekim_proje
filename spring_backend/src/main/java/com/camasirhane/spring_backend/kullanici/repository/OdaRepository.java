package com.camasirhane.spring_backend.kullanici.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Metotlar kendi transaction'ını açmaz, çağıran servisin transaction'ına katılır. */
@Repository
public class OdaRepository {

  private final JdbcClient jdbc;

  public OdaRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  /**
   * Odayı transaction bitene kadar kilitler, böylece aynı odaya kayıtlar sırayla yapılır.
   *
   * @return odanın kapasitesi
   */
  public int kilitle(long odaId) {
    return jdbc.sql("select kapasite from oda where id = :odaId for update")
        .param("odaId", odaId)
        .query(Integer.class)
        .single();
  }

  /**
   * {@link #kilitle} çağrısından sonra ayrı sorguyla çalışmalıdır. Aynı sorguda sayılsaydı kilit
   * beklenirken eklenen öğrenci görülmezdi.
   */
  public int ogrenciSayisi(long odaId) {
    return jdbc.sql("select count(*) from kullanici where oda_id = :odaId")
        .param("odaId", odaId)
        .query(Integer.class)
        .single();
  }
}
