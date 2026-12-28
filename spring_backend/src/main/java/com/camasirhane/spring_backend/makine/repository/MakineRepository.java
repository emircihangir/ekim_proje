package com.camasirhane.spring_backend.makine.repository;

import com.camasirhane.spring_backend.makine.entity.Makine;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MakineRepository extends JpaRepository<Makine, Long> {

  @Query("select m.camasirhaneId from Makine m where m.id = :id")
  Optional<Long> camasirhaneIdGetir(@Param("id") long id);

  @Query(
      """
      select m
      from Makine m
      join fetch m.tur
      where m.camasirhaneId = :camasirhaneId
      order by m.id
      """)
  List<Makine> camasirhaneyeGoreListele(@Param("camasirhaneId") Long camasirhaneId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select m from Makine m where m.id = :id")
  Optional<Makine> degisiklikIcinKilitle(@Param("id") long id);

  @Lock(LockModeType.PESSIMISTIC_READ)
  @Query("select m from Makine m where m.id = :id")
  Optional<Makine> rezervasyonIcinKilitle(@Param("id") long id);
}
