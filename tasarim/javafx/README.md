# AirBridge – JavaFX Arayüz Önerisi

Bu klasör, mevcut Swing arayüzü (`src/airbridge/gui`, `AirBridgeGUI`, `LoginGUI`) için hazırlanmış bir **JavaFX tasarım önerisidir**.
Uygulamanın parçası değildir: `src/` altındaki kod, derleme ve `.abg` dosyaları bu klasörden etkilenmez.
Ekranlar örnek verilerle kurulur ve pencere açılmadan PNG olarak kaydedilir.

## Ekranlar

| Dosya | İçerik |
|---|---|
| `ekranlar/1_giris.png` | Giriş: rota haritalı marka paneli, ikonlu alanlar, "Beni hatırla" |
| `ekranlar/2_genel_bakis.png` | Genel bakış: özet kartları, yaklaşan kalkışlar, durum dağılımı, pist ve kuyruk özeti |
| `ekranlar/3_ucus_operasyon.png` | Uçuş tablosu, durum filtreleri, seçili satır işlemleri, satır içi doğrulamalı yeni uçuş formu |
| `ekranlar/4_kontrol_kulesi.png` | Pist kartları, FIFO kuyruk görünümü, "Sıradakine Pist Ver", pist zaman çizelgesi, işlem günlüğü |
| `ekranlar/5_yolcu_islemleri.png` | Uçuş kartı, koltuk haritası, maskeli TC'li yolcu tablosu, yolcu ekleme formu |
| `ekranlar/6_sorgulama_siralama.png` | Hash tablosu kova/zincir görünümü, BST çizimi ve in-order sırası, rota arama |
| `ekranlar/7_binis_karti.png` | Biniş kartı penceresi (QR'da kimlik no yok) |
| `ekranlar/8_genel_bakis_koyu.png` | Aynı genel bakış, koyu tema |
| `karsilastirma/*.png` | Mevcut Swing ekranı ile önerinin yan yana karşılaştırması |

## Mevcut işlevler ve yeni fikirler

- **Bugün var olan işlevlerin yeni görünümü:** uçuş ekle/sil/durum güncelle/ertele, pist ekle/sil/durum değiştir,
  kuyruğa ekle ve sıradakine pist ver, yolcu ekle/sil/ara, bilet QR, hash/BST/rota sorgusu, Excel'e aktarma.
- **Yeni fikirler (karar ekibin):** genel bakış ekranı, doluluk/kapasite, koltuk haritası, pist zaman çizelgesi,
  işlem günlüğü, trend rozetleri, koyu tema. Doluluk ve kapasite için `UcusNode`'a bir kapasite alanı gerekir.

## Çalıştırma

Gerekenler: JDK 17 veya üstü, JavaFX 17 (OpenJFX SDK ya da Maven önbelleğindeki jar'lar).

```bash
cd tasarim/javafx
./yap.sh                                    # tüm ekranları ekranlar/ klasörüne yazar
./yap.sh kule                               # sadece adında "kule" geçen ekran
JAVAFX_LIB=/yol/javafx-sdk-17/lib ./yap.sh  # JavaFX başka bir yerdeyse
```

IntelliJ ile: `src` klasörünü kaynak olarak işaretle, ana sınıf `tasarim.Calistir`,
VM seçenekleri `--module-path /yol/javafx-sdk-17/lib --add-modules javafx.controls`,
program argümanları `ekranlar src/tasarim/stil.css`.

## Dosyalar

- `src/tasarim/Veri.java` – örnek uçuş ve yolcu verisi
- `src/tasarim/Ikon.java` – Material ikon yolları (Region + shape, rengi CSS'ten)
- `src/tasarim/B.java` – ortak bileşenler: kart, durum rozeti, buton, form alanı, tablo kolonu, kenar çubuğu, üst çubuk
- `src/tasarim/Ekranlar.java` – 8 ekranın kurulumu
- `src/tasarim/Calistir.java` – ekranları 1440×900 boyutunda kurup 2x PNG olarak kaydeder
- `src/tasarim/stil.css` – açık/koyu tema renk değişkenleri ve tüm stiller

## Notlar

- Hash ekranı projedeki `UcusHashTable` ile aynı hash fonksiyonunu kullanır (16 kova). BST, uçuşların dosyadaki
  sırasıyla kurulur; saatler çoğunlukla artan sırada geldiği için ağaç sağa yatık çıkar (yükseklik 6, dengeli olsa 4).
- Biniş kartındaki QR deseni temsilidir; gerçek uygulamada bir QR kütüphanesiyle üretilmelidir.
- Örnek veride PC1453'ün kalkışı, ekranlardaki saatler tutarlı olsun diye 07:30 alınmıştır.
