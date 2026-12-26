package com.camasirhane.spring_backend.makine.service;

import com.camasirhane.spring_backend.makine.MakineListeSorgusu;
import com.camasirhane.spring_backend.makine.repository.MakineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MakineService implements MakineListeSorgusu {
  private final MakineRepository makineRepository;

  public MakineService(MakineRepository makineRepository) {
    this.makineRepository = makineRepository;
  }

  @Override
  public List<MakineOzeti> listele(Long camasirhaneId) {
    return makineRepository.camasirhaneyeGoreListele(camasirhaneId).stream()
        .map(makine ->
            new MakineOzeti(
                makine.getId(), makine.getKod(), makine.getTur().getAd(), makine.getDurum().name()))
        .toList();
  }
}
