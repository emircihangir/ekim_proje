package com.camasirhane.spring_backend.makine.entity;

/** Kurutma makinesi üreten somut fabrika. */
public final class KurutmaMakinesiFabrikasi extends MakineFabrikasi {

    @Override
    public MakineTipi tipOlustur() {
        return new KurutmaMakinesi();
    }
}
