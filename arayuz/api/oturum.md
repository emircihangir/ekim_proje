# Giriş ve oturum API'si

## Giriş

```http
POST /api/oturum HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{"eposta":"ogrenci.a@example.com","sifre":"DemoOgrenciA2026!"}
```

`200 OK`

```json
{
  "token": "<token>",
  "kullaniciId": 101,
  "rol": "OGRENCI",
  "camasirhaneId": 1,
  "kurumAdi": "Örnek Öğrenci Yurdu"
}
```

E-posta büyük ve küçük harf ayrımı olmadan aranır. Hatalı parola, bulunamayan hesap veya parola özeti olmayan hesap için `401 Unauthorized` döner. İstek alanları eksikse veya biçim doğrulamasından geçmezse `400 Bad Request` döner.

`rol` değeri `OGRENCI`, `GOREVLI` veya `YONETICI` olabilir. Görevlinin çamaşırhanesi doğrudan atamasından, öğrencininki odasının bulunduğu bloktan gelir. Öğrencinin bloğunda birden fazla çamaşırhane varsa en küçük kimlik seçilir. Çamaşırhane bulunamazsa `camasirhaneId` değeri `null` olur. Yöneticide bu değer her zaman `null` olur.

`kurumAdi`, kullanıcının bağlı olduğu yurdun veya kurumun adıdır. Öğrencide oda, görevlide çamaşırhane, yöneticide doğrudan kurum bağlantısından bulunur.

## Kimliği kullanma

Oturum isteyen API çağrılarında giriş yanıtındaki token'ı başlığa ekleyin.

```http
Authorization: Bearer <token>
```

Token, API sürecinin belleğinde sekiz saate kadar geçerlidir. Uygulama yeniden başlatıldığında tekrar giriş gerekir.

Java tarafında controller'a `OturumServisi` enjekte edin ve isteğin başlığını `@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization` ile alın. Rezervasyon ve kuyruk işlemleri örneği:

```java
OturumKimligi kimlik = oturumServisi.kimlikGetir(authorization);
kimlik.rolDogrula(KullaniciRolu.OGRENCI);
long kullaniciId = kimlik.kullaniciId();
```

`kimlik.yurtId()` yöneticinin kurum kimliğini verir, öğrenci ve görevlide `null` olur. Yöneticinin işlemlerini kendi kurumuyla sınırlamak için kullanın. Bu değer yalnızca sunucu içindedir, giriş yanıtında dönmez.

`kimlik.camasirhaneYetkisiDogrula(camasirhaneId, yurtId)` görevliyi atandığı çamaşırhaneyle, yöneticiyi kendi kurumuyla sınırlar; uymayan istekte `403` üretir. Bakım kaydı bu denetimi kullanır.

`kimlik.rol()` oturum sahibinin rolünü verir. Yöneticiye özel işlerde `rolDogrula(KullaniciRolu.YONETICI)`, bakımda `rolDogrula(KullaniciRolu.GOREVLI, KullaniciRolu.YONETICI)` çağırın. `kimlikGetir` geçersiz, eksik veya süresi dolmuş token için `401`, `rolDogrula` yetkisiz rol için `403` üretir.

## Yerel demo kullanıcıları

Tam demo için boş bir veritabanına önce [schema.sql](../../veri_tabani/schema.sql), sonra [ornek_veri.sql](../../veri_tabani/ornek_veri.sql) yükleyin. Yalnız A, B ve yönetici hesaplarına ihtiyaç duyulan eski örneklerde SQL 01'in ardından [ornek_ortak_veri.sql](../../veri_tabani/ornek_ortak_veri.sql) kullanılabilir.

| Kimlik | E-posta | Yerel demo parolası | Rol | Veritabanı ataması |
| --- | --- | --- | --- | --- |
| 101 | `ogrenci.a@example.com` | `DemoOgrenciA2026!` | `OGRENCI` | Oda 1 |
| 102 | `ogrenci.b@example.com` | `DemoOgrenciB2026!` | `OGRENCI` | Oda 1 |
| 103 | `yonetici@example.com` | `DemoYonetici2026!` | `YONETICI` | Yurt 1 |
| 104 | `ogrenci.c@example.com` | `DemoOgrenciC2026!` | `OGRENCI` | Oda 1 |
| 105 | `gorevli@example.com` | `DemoGorevli2026!` | `GOREVLI` | Çamaşırhane 1 |
| 106 | `ogrenci.d@example.com` | `DemoOgrenciD2026!` | `OGRENCI` | Oda 2 |
| 107 | `ogrenci.e@example.com` | `DemoOgrenciE2026!` | `OGRENCI` | Oda 3 |
| 108 | `ogrenci.f@example.com` | `DemoOgrenciF2026!` | `OGRENCI` | Oda 4 |

Yeni bir örnek hesap için `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8().encode(parola)` çıktısını `sifre_hash` alanına yazın. Biçim, 16 bayt rastgele tuz ve 32 bayt PBKDF2-HMAC-SHA256 özetini bu sırayla içeren 96 karakterlik küçük harfli onaltılık dizidir. Türetme 310.000 yineleme kullanır.
