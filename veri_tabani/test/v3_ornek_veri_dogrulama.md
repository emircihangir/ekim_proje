# V3 — Örnek veri doğrulaması

28 Aralık 2026'da `development` dalının `197a76e` commit'i ile, boş bir yerel veritabanında yapıldı. U2'nin bakım yetkisi kısmı (PR #57) birleşince giriş, makine ve slot `1001` kontrolleri `b34fcd8` ile yeni bir boş veritabanında tekrarlandı.

**Durum:** Örnek veride hata bulunmadı, planlanan kontrollerin hepsi geçti.

## Ortam ve yükleme

- macOS, PostgreSQL 16.16, yalnız bu deneme için açılan ayrı bir sunucu ve boş `camasirhane_v3` veritabanı. Mevcut veritabanlarına dokunulmadı.
- Bilgisayarda JDK 25 olmadığı için `spring_backend`, JDK 21 ile `-Djava.version=21` verilerek derlendi ve ayrı bir başlatıcı sınıfla çalıştırıldı. JDK 25 ile deneme yapılmadı.

```bash
psql -v ON_ERROR_STOP=1 -d camasirhane_v3 -f veri_tabani/schema.sql
psql -v ON_ERROR_STOP=1 -d camasirhane_v3 -f veri_tabani/ornek_veri.sql
```

İki dosya da hatasız yüklendi.

## SQL kontrolleri

| Kontrol | Beklenen | Gözlenen |
| --- | --- | --- |
| Yurt / blok / çamaşırhane / makine | 2 / 4 / 4 / 16 | 2 / 4 / 4 / 16 |
| Öğrenci / yönetici / görevli | 6 / 1 / 1 | 6 / 1 / 1 |
| Makine başına slot | Bugün ve yarın 08.00–22.00, günde 14 | Her makinede 14 + 14, toplam 448 |
| Makine başına boş slot | En az 1 | Makine 3, 5, 9, 13'te 27, diğerlerinde 28 |
| Çamaşırhane başına aktif rezervasyon | En az 1 | Her birinde 1 (yarın 08.00–09.00) |
| Aynı makinede çakışan slot | 0 | 0 |
| 60 dakika olmayan veya çalışma saati dışındaki slot | 0 | 0 |
| Öğrencisi başka bloktan olan rezervasyon | 0 | 0 |
| Slot `1001` | Makine 1, yarın 10.00–11.00, tek ve boş | 29.12.2026 10.00–11.00, tek ve boş |
| Kimlik sayaçları (20 tablo) | En büyük kimlikten büyük | Hepsi uygun; kullanıcı 109, makine 17, slot 1449 |
| `ornek_kuyruk_verisi.sql` sonradan çalıştırılınca | C tekrar eklenmez | Kullanıcı sayısı 8, C hesabı 1, sayaç 109 kaldı |

## Hesaplarla giriş

Parolalar [oturum.md](../../arayuz/api/oturum.md) belgesinden alındı. Sekiz hesap da `200` ile giriş yaptı, yanlış parola hepsinde `401` verdi.

| Hesap | Oda / blok | Beklenen `camasirhaneId` | Gözlenen | `GET /api/makineler` |
| --- | --- | --- | --- | --- |
| A `101` | 1 / 1 | 1 | 1 | 1–4 |
| B `102` | 1 / 1 | 1 | 1 | 1–4 |
| C `104` | 1 / 1 | 1 | 1 | 1–4 |
| D `106` | 2 / 2 | 2 | 2 | 5–8 |
| E `107` | 3 / 3 | 3 | 3 | 9–12 |
| F `108` | 4 / 4 | 4 | 4 | 13–16 |
| Yönetici `103` | Yurt 1 | `null`, kurum "Örnek Öğrenci Yurdu" | Aynı | — |
| Görevli `105` | Çamaşırhane 1 | 1, kurum "Örnek Öğrenci Yurdu" | Aynı (`b34fcd8`) | — |

- Her öğrenci, kendi dört makinesinin bugünkü ve yarınki boş saatlerini aldı. Sayılar SQL ile aynıdır.
- A, B ve C yarın 10.00–11.00 aralığındaki `1001` slotunu boş gördü. Slot ayrılmadı.
- C, D, E ve F `GET /api/rezervasyonlarim` çağrısında kendi tek rezervasyonunu gördü. A ve B'nin listesi boştur.

## Görevlinin çamaşırhanesi

İlk denemede (`197a76e`) görevlinin giriş yanıtında `camasirhaneId` `null` geldi. Veritabanındaki atama doğruydu, sorgu çamaşırhaneyi yalnız öğrencinin odasından buluyordu. PR #57 bunu düzeltti. `b34fcd8` ile yapılan denemede değer `1` geldi.

## D1 ve D2 için notlar

1. **Yükleme sırası:** boş veritabanı, `schema.sql`, `ornek_veri.sql`. `ornek_kuyruk_verisi.sql` gerekmez.
2. **Demo tarihi:** Saatler yükleme gününe göre üretilir. Veriyi demo günü yükleyin. `1001` ertesi gün 10.00–11.00 olur. Örneğin 28 Aralık'ta yüklenen veride 29 Aralık'tır. Veri iki günlüktür, daha eski yüklemede boş saat kalmaz.
3. **Oda 1 doludur (3/3).** Sözleşmeye göre bu odaya davet edilen yeni öğrenci `409 ODA_DOLU` alacaktır. D2'de yeni öğrenci için oda 2 kullanılabilir, ama bu öğrenci çamaşırhane 2'yi görür. Yeni öğrencinin A, B ve C ile aynı çamaşırhanede olması isteniyorsa V2 sahibi `ornek_veri.sql` 19. satırdaki kapasiteyi artırmalıdır.
4. **Bugünün geçmiş saatleri de boş saat listesinde görünür.** 13.47'de 08.00 slotu hâlâ listedeydi. Veri hatası değildir, API geçmiş saatleri elemez. Demoda yarının saatlerini kullanın.

## Yapılmayan kontroller

- Telefon ve Flutter ekranları denenmedi.
- Rezervasyon oluşturma, iptal, davet, kayıt ve bakım akışları bu görevin dışındadır.
