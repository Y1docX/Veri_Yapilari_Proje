# AirBridge — Uçuş Planlama ve Takip Sistemi

Java ile geliştirilmiş; özel veri yapıları, `.abg` dosya tabanlı veri kalıcılığı ve modern JavaFX arayüzü içeren uçuş, pist ve yolcu yönetim sistemi.

## Veri Yapıları Mimarisi

| Yapı | Sınıf | Kullanım Alanı |
| :--- | :--- | :--- |
| **Tek Yönlü Bağlı Liste** | `UcusBagliListe` | Tüm uçuş kayıtlarının yönetimi ve kalıcılığı |
| **Tek Yönlü Bağlı Liste** | `YolcuBagliListe` | Her uçuşa özel yolcu listesi, koltuk ve kimlik çakışma kontrolü |
| **Hash Tablosu (Separate Chaining)** | `UcusHashTable` | Uçuş koduna göre ortalama $O(1)$ arama ve dinamik yeniden boyutlandırma |
| **İkili Arama Ağacı (BST)** | `UcusAgaci` | Kalkış saatine göre sıralama (In-Order gezinme) |
| **Dinamik Dizi** | `DinamikDizi`, `PistVeDiziler` | Pist yönetimi ile havayolu, şehir ve uçak tanımlarının saklanması |
| **Kuyruk (FIFO)** | `PistKuyrugu` | Kalkış ve iniş izni bekleyen uçuşların sıralanması |

## Öne Çıkan Özellikler
- **Genel Bakış:** Canlı KPI kartları, uçuş durum dağılımı grafiği, pist özeti ve kuyruktan hızlı pist atama.
- **Uçuş Operasyon:** Uçuş ekleme, durum güncelleme, saat erteleme, silme, anlık filtreleme ve CSV (Excel) dışa aktarma.
- **Kontrol Kulesi:** Pist ekleme/silme, bakım modu, FIFO bekleme kuyruğu görselleştirmesi ve canlı işlem günlüğü.
- **Yolcu İşlemleri:** Etkileşimli 72 koltuklu kabin haritası, yolcu ekleme/arama/silme, CSV aktarma ve QR kodlu Biniş Kartı (2x PNG kaydetme + yazdırma).
- **Sorgulama & Sıralama:** Canlı Hash tablosu kova/zincir görünümü, BST ağaç diyagramı ve rota filtresi.
- **Kalıcılık & Tema:** Veriler `ucuslar.abg`, `yolcular.abg`, `tanimlar.abg` ve `kullanicilar.abg` dosyalarında saklanır; Aydınlık ve Koyu tema desteği bulunur.

## Çalıştırma Seçenekleri

### 1. Modern Arayüz — JavaFX (Önerilen)
1. **Java 25** (veya uyumlu JDK) ve **JavaFX SDK 25.0.5.1** sürümünü [Gluon JavaFX](https://gluonhq.com/products/javafx/) üzerinden indirip sabit bir klasöre çıkarın (örnek: `D:/Software/javafx-sdk-25.0.5.1`).
2. IDE üzerinden `javafx-sdk-25.0.5.1/lib` klasöründeki tüm `.jar` dosyalarını projeye **Referenced Libraries** olarak ekleyin.
3. Aşağıdaki VM argümanlarıyla `airbridge.AirBridgeFX` sınıfını çalıştırın:

```text
--module-path D:/Software/javafx-sdk-25.0.5.1/lib --add-modules javafx.controls,javafx.graphics,javafx.fxml,javafx.swing