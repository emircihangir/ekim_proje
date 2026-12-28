package com.camasirhane.spring_backend.kullanici.controller;

import com.camasirhane.spring_backend.kullanici.repository.EpostaKayitliException;
import com.camasirhane.spring_backend.kullanici.service.GecersizIstekException;
import com.camasirhane.spring_backend.kullanici.service.OdaDoluException;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Kayıt uç noktalarının hata gövdeleri. Yalnızca {@code assignableTypes} içindeki controller'ları
 * kapsar, diğer uç noktalar Spring'in varsayılan gövdesini döner. Yeni kayıt controller'ları bu
 * listeye eklenir.
 */
@RestControllerAdvice(
    assignableTypes = {
      KurumController.class,
      DavetController.class,
      OgrenciController.class,
      GorevliController.class
    })
public class KayitHataYakalayici {

  /** Birden fazla alan hatalıysa istekteki sıraya göre ilkinin mesajı döner. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> gecersizAlan(MethodArgumentNotValidException hata) {
    List<String> alanSirasi =
        Arrays.stream(hata.getParameter().getParameterType().getRecordComponents())
            .map(RecordComponent::getName)
            .toList();
    String mesaj =
        hata.getFieldErrors().stream()
            .min(
                Comparator.comparingInt((FieldError alan) -> alanSirasi.indexOf(alan.getField()))
                    .thenComparing(FieldError::getDefaultMessage))
            .map(FieldError::getDefaultMessage)
            .orElse("İstek geçersiz.");
    return Map.of("mesaj", mesaj);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> okunamayanGovde() {
    return Map.of("mesaj", "İstek gövdesi geçerli bir JSON değil veya bir alanın türü yanlış.");
  }

  @ExceptionHandler(GecersizIstekException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> gecersizIstek(GecersizIstekException hata) {
    return Map.of("mesaj", hata.getMessage());
  }

  @ExceptionHandler(EpostaKayitliException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public Map<String, String> epostaKayitli() {
    return Map.of(
        "kod", EpostaKayitliException.KOD, "mesaj", "Bu e-posta adresi zaten kayıtlı.");
  }

  @ExceptionHandler(OdaDoluException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public Map<String, String> odaDolu() {
    return Map.of("kod", OdaDoluException.KOD, "mesaj", "Bu odada boş yer yok.");
  }
}
