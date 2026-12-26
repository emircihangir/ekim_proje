package com.camasirhane.spring_backend.rezervasyon.entity;

import com.camasirhane.spring_backend.common.SlotYapilandirmasi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "slot")
public class Slot {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "makine_id", nullable = false)
  private Long makineId;

  @Column(nullable = false)
  private OffsetDateTime baslangic;

  @Column(nullable = false)
  private OffsetDateTime bitis;

  protected Slot() {}

  public Slot(long makineId, OffsetDateTime baslangic) {
    this.makineId = makineId;
    this.baslangic = baslangic;
    this.bitis = baslangic.plus(SlotYapilandirmasi.ornek().varsayilanSlotSuresi());
  }

  public Long getId() {
    return id;
  }

  public Long getMakineId() {
    return makineId;
  }

  public OffsetDateTime getBaslangic() {
    return baslangic;
  }

  public OffsetDateTime getBitis() {
    return bitis;
  }
}
