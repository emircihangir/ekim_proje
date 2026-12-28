package com.camasirhane.spring_backend.rezervasyon.service;

import com.camasirhane.spring_backend.makine.MakineDurumSorgusu;
import com.camasirhane.spring_backend.rezervasyon.RezervasyonDegisti;
import com.camasirhane.spring_backend.rezervasyon.RezervasyonDegisti.Islem;
import com.camasirhane.spring_backend.rezervasyon.SlotBosaldi;
import com.camasirhane.spring_backend.rezervasyon.dto.RezervasyonCevabi;
import com.camasirhane.spring_backend.rezervasyon.entity.Rezervasyon;
import com.camasirhane.spring_backend.rezervasyon.entity.RezervasyonDurumu;
import com.camasirhane.spring_backend.rezervasyon.entity.Slot;
import com.camasirhane.spring_backend.rezervasyon.repository.RezervasyonRepository;
import com.camasirhane.spring_backend.rezervasyon.repository.SlotRepository;

import java.sql.SQLException;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RezervasyonServisi implements RezervasyonIslemleri, RezervasyonSahibiSorgusu {
    private final SlotRepository slotlar;
    private final RezervasyonRepository rezervasyonlar;
    private final MakineDurumSorgusu makineDurumlari;
    private final ApplicationEventPublisher olaylar;

    public RezervasyonServisi(SlotRepository slotlar, RezervasyonRepository rezervasyonlar,
                             MakineDurumSorgusu makineDurumlari, ApplicationEventPublisher olaylar) {
        this.slotlar = slotlar;
        this.rezervasyonlar = rezervasyonlar;
        this.makineDurumlari = makineDurumlari;
        this.olaylar = olaylar;
    }

    @Override
    @Transactional
    public RezervasyonCevabi olustur(long kullaniciId, long slotId) {
        // Aynı slot için oluşturma istekleri sırayla ilerler; indeks son güvenceyi sağlar.
        Slot slot = slotlar.kilitle(slotId).orElseThrow(() -> bulunamadi("Slot"));
        // Makine arızaya alınırken yapılan UPDATE ile rezervasyon aynı anda geçemez.
        var durum = makineDurumlari.rezervasyonIcinKilitle(slot.getMakineId());
        if (durum == MakineDurumSorgusu.Sonuc.BULUNAMADI) {
            throw bulunamadi("Makine");
        }
        if (durum == MakineDurumSorgusu.Sonuc.ARIZALI) {
            throw new RezervasyonCakismasi("MAKINE_ARIZALI");
        }
        if (rezervasyonlar.existsBySlotIdAndDurum(slotId, RezervasyonDurumu.AKTIF)) {
            throw new RezervasyonCakismasi("SLOT_DOLU");
        }
        try {
            Rezervasyon rezervasyon = rezervasyonlar.saveAndFlush(new Rezervasyon(slot, kullaniciId));
            commitSonrasiYayinla(slot, Islem.OLUSTURULDU);
            return RezervasyonCevabi.from(rezervasyon);
        } catch (DataIntegrityViolationException hata) {
            // Slot kilidini kullanmayan başka bir yazıcı olsa da indeks hatası 409 olur.
            if (hata.getMostSpecificCause() instanceof SQLException sql
                    && "23505".equals(sql.getSQLState())
                    && sql.getMessage().contains("uq_rezervasyon_aktif_slot")) {
                throw new RezervasyonCakismasi("SLOT_DOLU");
            }
            throw hata;
        }
    }

    @Transactional(readOnly = true)
    public List<RezervasyonCevabi> rezervasyonlarim(long kullaniciId) {
        return rezervasyonlar.findByKullaniciIdOrderByIdDesc(kullaniciId).stream()
                .map(RezervasyonCevabi::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long sahipIdGetir(long rezervasyonId) {
        return rezervasyonlar.sahip(rezervasyonId).orElseThrow(() -> bulunamadi("Rezervasyon"));
    }

    @Override
    @Transactional
    public void iptalEt(long kullaniciId, long rezervasyonId) {
        Rezervasyon rezervasyon = rezervasyonlar.kilitle(rezervasyonId)
                .orElseThrow(() -> bulunamadi("Rezervasyon"));
        if (rezervasyon.getKullaniciId() != kullaniciId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (rezervasyon.getDurum() != RezervasyonDurumu.AKTIF) {
            return;
        }
        rezervasyon.iptalEt();
        rezervasyonlar.flush();
        commitSonrasiYayinla(rezervasyon.getSlot(), Islem.IPTAL_EDILDI);
    }

    private void commitSonrasiYayinla(Slot slot, Islem islem) {
        long makineId = slot.getMakineId();
        long camasirhaneId = makineDurumlari.camasirhaneIdGetir(makineId)
                .orElseThrow(() -> bulunamadi("Makine"));
        var olay = new RezervasyonDegisti(camasirhaneId, makineId, slot.getId(), islem);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (olay.islem() == Islem.IPTAL_EDILDI) {
                    olaylar.publishEvent(new SlotBosaldi(olay.slotId()));
                }
                olaylar.publishEvent(olay);
            }
        });
    }

    private static ResponseStatusException bulunamadi(String kaynak) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, kaynak + " bulunamadı.");
    }
}
