package com.camasirhane.spring_backend.kullanici.repository;

import com.camasirhane.spring_backend.kullanici.KullaniciRolu;
import com.camasirhane.spring_backend.kullanici.dto.DavetHedefleriCevabi;

import java.sql.Types;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Metotlar kendi transaction'ını açmaz, çağıran servisin transaction'ına katılır. */
@Repository
public class DavetRepository {

  private final JdbcClient jdbc;

  public DavetRepository(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public List<DavetHedefleriCevabi.Oda> kurumunOdalari(long yurtId) {
    return jdbc.sql(
            """
            select o.id, b.ad as blok_adi, o.oda_no
            from oda o
            join blok b on b.id = o.blok_id
            where b.yurt_id = :yurtId
            order by b.ad, o.oda_no, o.id
            """)
        .param("yurtId", yurtId)
        .query((rs, rowNum) ->
            new DavetHedefleriCevabi.Oda(
                rs.getLong("id"), rs.getString("blok_adi"), rs.getString("oda_no")))
        .list();
  }

  public List<DavetHedefleriCevabi.Camasirhane> kurumunCamasirhaneleri(long yurtId) {
    return jdbc.sql(
            """
            select c.id, b.ad as blok_adi, c.ad
            from camasirhane c
            join blok b on b.id = c.blok_id
            where b.yurt_id = :yurtId
            order by b.ad, c.ad, c.id
            """)
        .param("yurtId", yurtId)
        .query((rs, rowNum) ->
            new DavetHedefleriCevabi.Camasirhane(
                rs.getLong("id"), rs.getString("blok_adi"), rs.getString("ad")))
        .list();
  }

  public boolean odaKurumda(long odaId, long yurtId) {
    return jdbc.sql(
            """
            select exists (select 1
                           from oda o
                           join blok b on b.id = o.blok_id
                           where o.id = :odaId and b.yurt_id = :yurtId)
            """)
        .param("odaId", odaId)
        .param("yurtId", yurtId)
        .query(Boolean.class)
        .single();
  }

  public boolean camasirhaneKurumda(long camasirhaneId, long yurtId) {
    return jdbc.sql(
            """
            select exists (select 1
                           from camasirhane c
                           join blok b on b.id = c.blok_id
                           where c.id = :camasirhaneId and b.yurt_id = :yurtId)
            """)
        .param("camasirhaneId", camasirhaneId)
        .param("yurtId", yurtId)
        .query(Boolean.class)
        .single();
  }

  /**
   * Süre veritabanı saatiyle hesaplanır, {@link #kilitle} de aynı saatle karşılaştırır.
   *
   * @return davetin son kullanım zamanı
   */
  public OffsetDateTime ekle(
      long yurtId,
      KullaniciRolu rol,
      Long odaId,
      Long camasirhaneId,
      String kodOzeti,
      Duration gecerlilik) {
    return jdbc.sql(
            """
            insert into davet
              (yurt_id, rol_id, oda_id, camasirhane_id, kod_ozeti, son_kullanim_zamani)
            values (:yurtId, (select id from rol where ad = :rol), :odaId, :camasirhaneId, :kodOzeti,
                    now() + make_interval(secs => :saniye))
            returning son_kullanim_zamani
            """)
        .param("yurtId", yurtId)
        .param("rol", rol.name())
        .param("odaId", odaId, Types.BIGINT)
        .param("camasirhaneId", camasirhaneId, Types.BIGINT)
        .param("kodOzeti", kodOzeti)
        .param("saniye", (double) gecerlilik.toSeconds())
        .query((rs, rowNum) -> rs.getObject("son_kullanim_zamani", OffsetDateTime.class))
        .single();
  }

  /**
   * Daveti transaction bitene kadar kilitler. Aynı kodla gelen ikinci istek burada bekler ve
   * davetin güncel halini görür.
   */
  public Optional<DavetKaydi> kilitle(String kodOzeti) {
    return jdbc.sql(
            """
            select d.id, r.ad as rol, d.oda_id, d.camasirhane_id,
                   d.tuketim_zamani is not null as kullanilmis,
                   d.son_kullanim_zamani <= now() as suresi_dolmus
            from davet d
            join rol r on r.id = d.rol_id
            where d.kod_ozeti = :kodOzeti
            for update of d
            """)
        .param("kodOzeti", kodOzeti)
        .query((rs, rowNum) ->
            new DavetKaydi(
                rs.getLong("id"),
                KullaniciRolu.valueOf(rs.getString("rol")),
                rs.getObject("oda_id", Long.class),
                rs.getObject("camasirhane_id", Long.class),
                rs.getBoolean("kullanilmis"),
                rs.getBoolean("suresi_dolmus")))
        .optional();
  }

  /** @return davet kullanılmamışsa ve şimdi tüketildiyse {@code true} */
  public boolean tuket(long davetId) {
    return jdbc.sql(
                """
                update davet
                set tuketim_zamani = now()
                where id = :davetId and tuketim_zamani is null
                """)
            .param("davetId", davetId)
            .update()
        == 1;
  }

  /**
   * @param odaId öğrenci davetinin odası, görevli davetinde {@code null}
   * @param camasirhaneId görevli davetinin çamaşırhanesi, öğrenci davetinde {@code null}
   */
  public record DavetKaydi(
      long id,
      KullaniciRolu rol,
      Long odaId,
      Long camasirhaneId,
      boolean kullanilmis,
      boolean suresiDolmus) {}
}
