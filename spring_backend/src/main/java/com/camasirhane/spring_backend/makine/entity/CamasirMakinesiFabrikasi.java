package com.camasirhane.spring_backend.makine.entity;

/** Çamaşır makinesi üreten somut fabrika. */
public final class CamasirMakinesiFabrikasi extends MakineFabrikasi {

    @Override
    public MakineTipi tipOlustur() {
        return new CamasirMakinesi();
    }
}
