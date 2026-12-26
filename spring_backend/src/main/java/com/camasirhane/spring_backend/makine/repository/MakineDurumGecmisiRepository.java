package com.camasirhane.spring_backend.makine.repository;

import com.camasirhane.spring_backend.makine.entity.MakineDurumGecmisi;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MakineDurumGecmisiRepository extends JpaRepository<MakineDurumGecmisi, Long> {

    List<MakineDurumGecmisi> findByMakineIdOrderByDegisiklikZamaniAscIdAsc(Long makineId);
}
