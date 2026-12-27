# Kurum kaydı API'si

> **Durum:** Bu uç nokta henüz yazılmadı. Belge, K2 görevinde uygulanacak sözleşmedir.

Yönetici, yurdunu veya kurumunu ilk blok, oda ve çamaşırhanesiyle birlikte kaydeder. Çağrı oturum istemez.

## Kurum kaydet

```http
POST /api/kurumlar HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "tur": "YURT",
  "ad": "Örnek Kız Yurdu",
  "adres": "Örnek Mahallesi, Örnek Sokak No: 5",
  "kapasite": 200,
  "yoneticiAd": "Deniz",
  "yoneticiSoyad": "Örnek",
  "eposta": "deniz@example.com",
  "sifre": "OrnekParola2026!",
  "blokAdi": "A Blok",
  "odaNo": "101",
  "camasirhaneAdi": "A Blok Çamaşırhanesi"
}
```

Bütün alanlar zorunludur ve metin alanları yalnızca boşluktan oluşamaz.

| Alan | Kural |
|---|---|
| `tur` | `YURT` veya `KURUM` |
| `ad` | En fazla 150 karakter |
| `adres` | Üst sınır yok |
| `kapasite` | Pozitif tam sayı |
| `yoneticiAd`, `yoneticiSoyad` | Her biri en fazla 100 karakter |
| `eposta` | Geçerli e-posta, en fazla 254 karakter |
| `sifre` | 8–128 karakter |
| `blokAdi` | En fazla 50 karakter |
| `odaNo` | En fazla 20 karakter |
| `camasirhaneAdi` | En fazla 100 karakter |

`201 Created`

```json
{
  "yurtId": 2,
  "kullaniciId": 104
}
```

`kullaniciId`, yeni yöneticinin kimliğidir. Yönetici ardından [`POST /api/oturum`](oturum.md) ile giriş yapar.

Kurum, blok, oda, çamaşırhane ve yönetici tek transaction içinde eklenir. Biri eklenemezse hiçbiri kaydedilmez.

### Sunucunun yazdığı varsayılanlar

Şemada zorunlu olan bu değerler istekte gönderilmez, sunucu yazar.

| Kayıt | Değer |
|---|---|
| Blok | 1 katlı |
| Oda | Kat 0, 1 kişilik |
| Çamaşırhane | Kat 0, çalışma saatleri 08:00–22:00 |

## Hata cevapları

`400 Bad Request`: alan eksik veya kurala uymuyor ya da JSON bozuk.

```json
{ "mesaj": "Parola 8 ile 128 karakter arasında olmalıdır." }
```

`409 Conflict`: e-posta başka bir hesapta kayıtlı. Büyük ve küçük harf ayrımı yapılmaz.

```json
{ "kod": "EPOSTA_KAYITLI", "mesaj": "Bu e-posta adresi zaten kayıtlı." }
```

`mesaj` kullanıcıya gösterilebilir. İstemci 409 durumunu `kod` alanından tanır.
