# Başlatıcı Simgesi Kaynakları (I1)

Uygulama temasındaki (`lib/ortak/uygulama_temasi.dart` ve `lib/ortak/arayuz_parcalari.dart`) renklerle hazırlanmış, önden görünen yuvarlak kapaklı ve su dalgalı çamaşır makinesi simgesi.

## Kaynak Dosyalar (I2 için)

| Dosya | Boyut | Renk Uzayı | Alfa Kanalı | Kullanım |
|---|---|---|---|---|
| `arayuz/assets/launcher/icon.png` | `1024 × 1024` px | sRGB | Yok (opak, 24-bit RGB) | iOS `AppIcon` ve standart/eski Android başlatıcı simgesi (köşeler yuvarlatılmamıştır) |
| `arayuz/assets/launcher/foreground.png` | `1024 × 1024` px | sRGB | Var (saydam, 32-bit RGBA) | Android uyarlanabilir simge ön planı (`adaptive_icon_foreground`) |

## Android Uyarlanabilir Simge Arka Plan Rengi

- **Düz arka plan rengi (`adaptive_icon_background`):** `#123C32` (`koyuYesilRenk`)

## Kullanılan Tema Renkleri

- Arka plan ve tambur içi: `#123C32` (`koyuYesilRenk`)
- Makine gövdesi: `#F6F7F2` (`zeminRengi`)
- Üst kontrol paneli: `#DFEFE0` (`acikYesilRenk`)
- Kapak halkası ve kontrol öğeleri: `#245A44` (`yesilRenk`)
- Su dalgası: `#4E9272` ve `#A4DEC0`

## Maske ve Küçük Boyut Kontrolü

- `foreground.png` içindeki tüm opak pikseller Android'in 66dp güvenli dairesi (`~312,9 px` yarıçap) içinde kalır; daire, yuvarlak kare ve damla maskelerinde makine gövdesi ve kapak kırpılmaz.
- `48 × 48` ve `24 × 24` piksel önizlemelerde makine silüeti, üst panel, yuvarlak kapak ve su dalgası metinsiz ve yüksek kontrastlı olarak okunur.
