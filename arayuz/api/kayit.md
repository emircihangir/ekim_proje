# Davet ve kayıt API'si

Yönetici bir oda veya çamaşırhane için davet kodu üretir. Öğrenci veya görevli bu kodla kendi hesabını açar.

| Çağrı | İş | Oturum | Başarılı cevap |
|---|---|---|---|
| `GET /api/davetler/hedefler` | Davet edilebilecek oda ve çamaşırhaneleri listele | Yönetici | `200` |
| `POST /api/davetler` | Davet kodu üret | Yönetici | `201` |
| `POST /api/ogrenciler` | Öğrenci hesabı aç | Yok | `201` |
| `POST /api/gorevliler` | Görevli hesabı aç | Yok | `201` |

Yönetici çağrıları `Authorization: Bearer <token>` başlığı ister. Kurum oturumdaki yöneticiden bulunur, istekte gönderilmez. Saatler ofsetli ISO 8601 biçimindedir. Aynı an `+03:00` veya `Z` ofsetiyle gelebilir, ekranda yerel saate çevirin.

## Davet hedeflerini listele

`GET /api/davetler/hedefler`

`200 OK`

```json
{
  "odalar": [
    { "id": 1, "blokAdi": "A Blok", "odaNo": "101" }
  ],
  "camasirhaneler": [
    { "id": 1, "blokAdi": "A Blok", "ad": "A Blok Çamaşırhanesi" }
  ]
}
```

Yalnızca yöneticinin kurumundaki kayıtlar gelir. Kayıt yoksa ilgili liste `[]` olur.

## Davet oluştur

`POST /api/davetler`

Öğrenci daveti:

```json
{ "rol": "OGRENCI", "odaId": 1 }
```

Görevli daveti:

```json
{ "rol": "GOREVLI", "camasirhaneId": 1 }
```

`rol` yalnızca `OGRENCI` veya `GOREVLI` olabilir. Öğrenci davetinde yalnızca `odaId`, görevli davetinde yalnızca `camasirhaneId` gönderilir.

`201 Created`

```json
{
  "kod": "<davet_kodu>",
  "sonKullanim": "2026-12-28T14:30:00+03:00"
}
```

Kod, `ABCDEFGHJKLMNPQRSTUVWXYZ23456789` alfabesinden 16 karakterdir ve dörderli gruplar halinde tireyle ayrılır, örneğin `ABCD-EFGH-JKLM-NPQR`. Karışmaması için `I`, `O`, `0` ve `1` kullanılmaz. Kod yazılırken tire, boşluk ve harf büyüklüğü önemsizdir.

Kod 24 saat geçerlidir ve bir kez kullanılabilir. Veritabanında yalnızca SHA-256 özeti saklandığı için kod bu cevaptan sonra tekrar gösterilemez.

## Öğrenci veya görevli kaydet

Öğrenci için `POST /api/ogrenciler`, görevli için `POST /api/gorevliler` çağrılır. İki isteğin alanları aynıdır.

```json
{
  "ad": "Ali",
  "soyad": "Örnek",
  "eposta": "ali@example.com",
  "sifre": "OrnekParola2026!",
  "davetKodu": "<davet_kodu>"
}
```

Bütün alanlar zorunludur ve metin alanları yalnızca boşluktan oluşamaz.

| Alan | Kural |
|---|---|
| `ad`, `soyad` | Her biri en fazla 100 karakter |
| `eposta` | Geçerli e-posta, en fazla 254 karakter |
| `sifre` | 8–128 karakter |
| `davetKodu` | Yöneticinin verdiği kod |

`201 Created`

```json
{ "kullaniciId": 104 }
```

Oda veya çamaşırhane davetten alınır, istekte gönderilmez. Hesabın açılması ve davetin tüketilmesi tek transaction içinde yapılır. Kullanıcı ardından [`POST /api/oturum`](oturum.md) ile giriş yapar. Görevlinin giriş yanıtındaki `camasirhaneId`, davetteki çamaşırhanedir; görevli yalnızca orada [bakım kaydedebilir](ariza.md#bakım-kaydet).

## Hata cevapları

| Kod | `GET /api/davetler/hedefler` | `POST /api/davetler` | `POST /api/ogrenciler` | `POST /api/gorevliler` |
|---|---|---|---|---|
| `400 Bad Request` | — | `rol` eksik veya geçersiz; hedef eksik, yanlış veya birden fazla; JSON bozuk | Alan eksik veya kurala uymuyor; davet kodu geçersiz; JSON bozuk | Alan eksik veya kurala uymuyor; davet kodu geçersiz; JSON bozuk |
| `401 Unauthorized` | Token eksik veya geçersiz | Token eksik veya geçersiz | — | — |
| `403 Forbidden` | Yönetici olmayan oturum | Yönetici olmayan oturum; hedef yok veya başka kuruma ait | — | — |
| `409 Conflict` | — | — | `EPOSTA_KAYITLI`, `ODA_DOLU` | `EPOSTA_KAYITLI` |

### `400 Bad Request`

Örnek, `POST /api/davetler`:

```json
{ "mesaj": "Öğrenci daveti için yalnızca odaId gönderilmelidir." }
```

Örnek, `POST /api/ogrenciler` ve `POST /api/gorevliler`:

```json
{ "mesaj": "Davet kodu geçersiz veya süresi dolmuş." }
```

Kod bulunamadığında, süresi dolduğunda, daha önce kullanıldığında veya diğer role ait olduğunda aynı mesaj döner.

### `401 Unauthorized` ve `403 Forbidden`

Gövde Spring'in varsayılan biçimindedir. Token'sız `GET /api/davetler/hedefler` isteği:

```json
{
  "timestamp": "2026-12-27T11:30:00.000Z",
  "status": 401,
  "error": "Unauthorized",
  "path": "/api/davetler/hedefler"
}
```

Başka kurumun odası için `POST /api/davetler` isteği:

```json
{
  "timestamp": "2026-12-27T11:30:00.000Z",
  "status": 403,
  "error": "Forbidden",
  "path": "/api/davetler"
}
```

Hedefin hiç bulunmaması ile başka kuruma ait olması aynı cevabı verir.

### `409 Conflict`

E-posta başka bir hesapta kayıtlıysa `POST /api/ogrenciler` ve `POST /api/gorevliler` şu gövdeyi döner. Büyük ve küçük harf ayrımı yapılmaz.

```json
{ "kod": "EPOSTA_KAYITLI", "mesaj": "Bu e-posta adresi zaten kayıtlı." }
```

Davetteki odanın kapasitesi doluysa `POST /api/ogrenciler` şu gövdeyi döner. Davet tüketilmez, süresi dolana kadar kullanılabilir kalır.

```json
{ "kod": "ODA_DOLU", "mesaj": "Bu odada boş yer yok." }
```

`mesaj` kullanıcıya gösterilebilir. İstemci 409 durumlarını `kod` alanıyla ayırır.
