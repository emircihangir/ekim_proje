package com.camasirhane.spring_backend.bildirim.service;

import com.camasirhane.spring_backend.bildirim.entity.BildirimTuru;
import com.camasirhane.spring_backend.bildirim.repository.BildirimRepository;
import com.camasirhane.spring_backend.bildirim.repository.BildirimTuruRepository;

import com.camasirhane.spring_backend.kuyruk.SiraGeldi;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link SiraGeldi} olayını dinleyerek ilgili öğrenciye sıra bildirimi kaydeden somut Observer.
 * <p>
 * Aynı {@code (kullaniciId, slotId)} çifti için olay tekrar işlendiğinde yeni satır oluşturmaz,
 * öğrenci ve slot için tek bildirim korunur.
 */
@Component
public class SiraBildirimiGozlemcisi implements SiraGeldiGozlemcisi {

    public static final String SIRA_BILDIRIMI_KODU = "SIRA_GELDI";
    public static final String SIRA_BILDIRIMI_ADI = "Sıra Geldi";
    public static final String SIRA_BILDIRIMI_MESAJI = "Beklediğiniz saat boşaldı.";

    private final BildirimTuruRepository bildirimTuruRepository;
    private final BildirimRepository bildirimRepository;

    public SiraBildirimiGozlemcisi(
            BildirimTuruRepository bildirimTuruRepository,
            BildirimRepository bildirimRepository) {
        this.bildirimTuruRepository = bildirimTuruRepository;
        this.bildirimRepository = bildirimRepository;
    }

    @Override
    @EventListener
    @Transactional
    public void siraGeldi(SiraGeldi olay) {
        BildirimTuru tur = siraBildirimTuruGetir();
        if (bildirimRepository.existsByKullaniciIdAndSlotIdAndBildirimTuruId(
                olay.kullaniciId(), olay.slotId(), tur.getId())) {
            return;
        }
        bildirimRepository.bildirimEkle(
                olay.kullaniciId(), olay.slotId(), tur.getId(), SIRA_BILDIRIMI_MESAJI);
    }

    private BildirimTuru siraBildirimTuruGetir() {
        return bildirimTuruRepository.findByKod(SIRA_BILDIRIMI_KODU).orElseGet(() -> {
            bildirimTuruRepository.turuEkle(SIRA_BILDIRIMI_KODU, SIRA_BILDIRIMI_ADI);
            return bildirimTuruRepository.findByKod(SIRA_BILDIRIMI_KODU).orElseThrow();
        });
    }
}
