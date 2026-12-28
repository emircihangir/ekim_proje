package com.camasirhane.spring_backend.makine;

import com.camasirhane.spring_backend.makine.entity.Makine;
import com.camasirhane.spring_backend.makine.entity.MakineDurumu;
import com.camasirhane.spring_backend.makine.repository.MakineRepository;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MakineDurumSorgusu {

  public enum Sonuc {
    BULUNAMADI,
    ARIZALI,
    SLOT_SORGULANABILIR
  }

  private final MakineRepository makineRepository;

  public MakineDurumSorgusu(MakineRepository makineRepository) {
    this.makineRepository = makineRepository;
  }

  public Sonuc slotSorgulamaDurumu(Long makineId) {
    return durum(makineRepository.findById(makineId));
  }

  public Optional<Long> camasirhaneIdGetir(long makineId) {
    return makineRepository.camasirhaneIdGetir(makineId);
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public Sonuc rezervasyonIcinKilitle(long makineId) {
    return durum(makineRepository.rezervasyonIcinKilitle(makineId));
  }

  private Sonuc durum(Optional<Makine> makine) {
    return makine
        .map(kayit ->
            kayit.getDurum() == MakineDurumu.ARIZALI ? Sonuc.ARIZALI : Sonuc.SLOT_SORGULANABILIR)
        .orElse(Sonuc.BULUNAMADI);
  }
}
