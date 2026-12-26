package com.camasirhane.spring_backend.makine;

import java.util.List;

public interface MakineListeSorgusu {

    List<MakineOzeti> listele(Long camasirhaneId);

    record MakineOzeti(Long id, String ad, String tur, String durum) {}
}
