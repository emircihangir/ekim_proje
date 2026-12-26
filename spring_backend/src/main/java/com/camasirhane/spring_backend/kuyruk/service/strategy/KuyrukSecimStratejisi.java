package com.camasirhane.spring_backend.kuyruk.service.strategy;

import com.camasirhane.spring_backend.kuyruk.entity.BeklemeKaydi;

import java.util.List;
import java.util.Optional;

/** Bekleme kuyruğunda sıradaki öğrenciyi seçme kuralını tanımlayan Strategy arayüzü. */
public interface KuyrukSecimStratejisi {

    /**
     * Verilen adaylar arasından {@link BeklemeDurumu#BEKLIYOR} durumundaki sıradaki kaydı seçer.
     * Uygun kayıt yoksa boş {@link Optional} döner.
     */
    Optional<BeklemeKaydi> siradakiniSec(List<BeklemeKaydi> kayitlar);
}
