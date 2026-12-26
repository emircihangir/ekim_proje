package com.camasirhane.spring_backend.bildirim.service;

import com.camasirhane.spring_backend.bildirim.dto.BildirimCevabi;
import com.camasirhane.spring_backend.bildirim.repository.BildirimSorgulari;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class BildirimService {
    private final BildirimSorgulari sorgular;

    public BildirimService(BildirimSorgulari sorgular) {
        this.sorgular = sorgular;
    }

    public List<BildirimCevabi> bildirimleriGetir(long kullaniciId) {
        return sorgular.bildirimleriGetir(kullaniciId);
    }
}
