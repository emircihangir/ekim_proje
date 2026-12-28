package com.camasirhane.spring_backend.rezervasyon.service;

import com.camasirhane.spring_backend.kullanici.OturumSorgusu;
import com.camasirhane.spring_backend.rezervasyon.RezervasyonDegisti;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Rezervasyon değişikliklerini aynı çamaşırhanedeki açık bağlantılara iletir.
 * <p>
 * Her bağlantının kendi kuyruğu ve sanal thread'i vardır. Rezervasyon isteği olayı yalnızca
 * kuyruğa bırakır; yavaş veya kopmuş bir cihaz ne kaydı ne de diğer cihazları bekletir.
 */
@Service
public class RezervasyonAkisServisi {
    private static final Logger log = LoggerFactory.getLogger(RezervasyonAkisServisi.class);
    private static final Duration CANLILIK_ARALIGI = Duration.ofSeconds(20);
    private static final int KUYRUK_SINIRI = 100;

    private final OturumSorgusu oturumlar;
    private final Map<Long, Set<Abone>> aboneler = new ConcurrentHashMap<>();
    private volatile boolean kapaniyor;

    public RezervasyonAkisServisi(OturumSorgusu oturumlar) {
        this.oturumlar = oturumlar;
    }

    public SseEmitter aboneOl(String authorization, long camasirhaneId) {
        var abone = new Abone(authorization, camasirhaneId);
        // Kopma ve hata dahil, bağlantı hangi nedenle biterse bitsin çağrılır.
        abone.baglanti.onCompletion(() -> cikar(abone));
        // "hazir" gönderilmeden önce kaydedilir; aradaki değişiklikler kuyrukta bekler.
        aboneler.compute(camasirhaneId, (id, grup) -> {
            Set<Abone> sonuc = grup == null ? ConcurrentHashMap.newKeySet() : grup;
            sonuc.add(abone);
            return sonuc;
        });
        abone.gonderici.start();
        if (kapaniyor) {
            cikar(abone);
        }
        return abone.baglanti;
    }

    @EventListener
    void rezervasyonDegisti(RezervasyonDegisti olay) {
        for (Abone abone : aboneler.getOrDefault(olay.camasirhaneId(), Set.of())) {
            if (!abone.kuyruk.offer(olay)) {
                // Olay sessizce atlanmaz: bağlantı kapanır, istemci bağlanıp listeyi yeniden alır.
                cikar(abone);
            }
        }
    }

    /** Açık akışların sunucunun kapanmasını bekletmesini önler. */
    @EventListener(ContextClosedEvent.class)
    void hepsiniKapat() {
        kapaniyor = true;
        aboneler.values().forEach(grup -> grup.forEach(this::cikar));
    }

    private void cikar(Abone abone) {
        aboneler.computeIfPresent(abone.camasirhaneId, (id, grup) -> {
            if (grup.remove(abone)) {
                log.debug("Akış bağlantısı kaldırıldı: çamaşırhane {}, kalan {}", id, grup.size());
            }
            return grup.isEmpty() ? null : grup;
        });
        // Ağ yazımı kesme isteğini yutabildiği için bayrak ayrıca tutulur.
        abone.kapandi = true;
        abone.gonderici.interrupt();
    }

    private void gonder(Abone abone) {
        try {
            abone.baglanti.send(SseEmitter.event().name("hazir")
                    .data(Map.of("camasirhaneId", abone.camasirhaneId), MediaType.APPLICATION_JSON));
            while (!abone.kapandi) {
                var olay = abone.kuyruk.poll(CANLILIK_ARALIGI.toMillis(), TimeUnit.MILLISECONDS);
                // Oturum sorgusu süreyi uzatmaz; süresi dolan oturumda 401 hatası verir.
                oturumlar.kimlikGetir(abone.authorization);
                abone.baglanti.send(olay == null
                        ? SseEmitter.event().comment("canli")
                        : SseEmitter.event().name("rezervasyon-degisti")
                                .data(olay, MediaType.APPLICATION_JSON));
            }
            abone.baglanti.complete();
        } catch (InterruptedException | ResponseStatusException bitti) {
            abone.baglanti.complete();
        } catch (IOException | IllegalStateException koptu) {
            // Cihaz bağlantıyı kapatmış; isteği sunucu kendisi sonlandırır.
            log.debug("Akış bağlantısı koptu: çamaşırhane {}", abone.camasirhaneId);
        } finally {
            cikar(abone);
        }
    }

    /** Bearer başlığını taşıdığı için bilerek record değildir; toString ile günlüğe düşmez. */
    private final class Abone {
        private final String authorization;
        private final long camasirhaneId;
        // Süre sınırı yok: ömrü oturum denetimi ve canlılık iletisi belirler.
        private final SseEmitter baglanti = new SseEmitter(0L);
        private final BlockingQueue<RezervasyonDegisti> kuyruk = new ArrayBlockingQueue<>(KUYRUK_SINIRI);
        private final Thread gonderici = Thread.ofVirtual().name("rezervasyon-akisi").unstarted(() -> gonder(this));
        private volatile boolean kapandi;

        private Abone(String authorization, long camasirhaneId) {
            this.authorization = authorization;
            this.camasirhaneId = camasirhaneId;
        }
    }
}
