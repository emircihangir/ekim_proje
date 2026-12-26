package com.camasirhane.spring_backend.rezervasyon;

import com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonDurumu;
import com.camasirhane.spring_backend.rezervasyon.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AktifRezervasyonSorgusu {

    private final RezervasyonRepository rezervasyonRepository;

    public AktifRezervasyonSorgusu(RezervasyonRepository rezervasyonRepository) {
        this.rezervasyonRepository = rezervasyonRepository;
    }

    @Transactional(readOnly = true)
    public Map<Long, List<RezervasyonSaati>> makineyeGoreListele(Collection<Long> makineIdleri) {
        if (makineIdleri.isEmpty()) {
            return Map.of();
        }

        var satirlar = rezervasyonRepository.aktifMakineSlotlariniListele(
                makineIdleri, RezervasyonDurumu.AKTIF, OffsetDateTime.now());

        Map<Long, List<RezervasyonSaati>> makineyeGore = new HashMap<>();
        for (var satir : satirlar) {
            var saat = new RezervasyonSaati(satir.getSlotId(), satir.getBaslangic(), satir.getBitis());
            makineyeGore.computeIfAbsent(satir.getMakineId(), id -> new ArrayList<>()).add(saat);
        }
        return makineyeGore;
    }

    public record RezervasyonSaati(Long slotId, OffsetDateTime baslangic, OffsetDateTime bitis) {}
}
