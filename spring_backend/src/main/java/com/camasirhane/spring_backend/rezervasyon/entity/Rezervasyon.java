package com.camasirhane.spring_backend.rezervasyon.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "rezervasyon")
public class Rezervasyon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private Slot slot;
    @Column(name = "kullanici_id", nullable = false)
    private long kullaniciId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RezervasyonDurumu durum;
    @Column(name = "olusturma_zamani", nullable = false)
    private OffsetDateTime olusturmaZamani;

    protected Rezervasyon() { }

    public Rezervasyon(Slot slot, long kullaniciId) {
        this.slot = slot;
        this.kullaniciId = kullaniciId;
        this.durum = RezervasyonDurumu.AKTIF;
        this.olusturmaZamani = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Slot getSlot() { return slot; }
    public long getKullaniciId() { return kullaniciId; }
    public RezervasyonDurumu getDurum() { return durum; }

    public void iptalEt() {
        durum = RezervasyonDurumu.IPTAL;
    }
}
