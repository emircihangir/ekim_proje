# Makine listeleme API'si

`GET /api/makineler?camasirhaneId=1`

`200 OK`

Aşağıdaki örnek, `1001` ayrıldıktan sonra yanıtın ilk iki makinesini gösterir.

```json
[
  {
    "id": 1,
    "ad": "CM-01",
    "tur": "CAMASIR",
    "durum": "BOS",
    "rezervasyonlar": [
      {
        "slotId": 1001,
        "baslangic": "2026-12-14T10:00:00+03:00",
        "bitis": "2026-12-14T11:00:00+03:00"
      }
    ]
  },
  { "id": 2, "ad": "KM-01", "tur": "KURUTMA", "durum": "BOS", "rezervasyonlar": [] }
]
```

`ad`, ekranda gösterilen makine kodudur. `tur`, `makine_turu.ad` alanından gelir. `durum` `BOS`, `CALISIYOR` veya `ARIZALI` olabilir. Liste makine kimliğine göre sıralanır.

`rezervasyonlar`, makinenin bitiş zamanı henüz gelmemiş `AKTIF` rezervasyonlarını başlangıç zamanına göre sıralar. Saatler Türkiye saatiyle ve ofsetli ISO 8601 biçiminde döner. Her öğe `slotId`, `baslangic` ve `bitis` içerir. Uygun rezervasyon yoksa `[]` döner. `durum` makinenin fiziksel durumunu gösterir.

Makinesi olmayan bir çamaşırhane için `200 OK` ve `[]` döner. `camasirhaneId` eksikse veya sayı olarak okunamıyorsa `400 Bad Request` döner.

## Yerel örnek verisi

Boş bir yerel veritabanına `veri_tabani/schema.sql` ve `veri_tabani/ornek_veri.sql` dosyalarını sırayla yükleyin. Örnek veri, makine `1` için ertesi gün 10.00–11.00 aralığında boş `1001` slotunu oluşturur.

1. `GET /api/makineler?camasirhaneId=1` dört makine döndürmelidir. Makine `1` için `rezervasyonlar` boş, makine `3` için ertesi günün açılış saatinde bir örnek rezervasyon olmalıdır.
2. [Rezervasyon API'sindeki](rezervasyon.md) öğrenci oturumu ile `1001` slotunu ayırın. Aynı istekte makine `1` için rezervasyon ve `BOS` durumu görünmelidir.
3. Oluşturulan rezervasyonu iptal edin. Makine `1` için `rezervasyonlar` yeniden `[]` olmalıdır.

Bu örnek veride makinesi olmayan bir çamaşırhane kimliğiyle (örneğin `99`) yapılan listeleme `[]` döner.
