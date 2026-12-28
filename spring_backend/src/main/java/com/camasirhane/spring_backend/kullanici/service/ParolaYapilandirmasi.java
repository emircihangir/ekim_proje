package com.camasirhane.spring_backend.kullanici.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

/** Kayıt ve giriş aynı parola kodlayıcısını kullanır. */
@Configuration
class ParolaYapilandirmasi {

  @Bean
  Pbkdf2PasswordEncoder parolaKodlayici() {
    return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
  }
}
