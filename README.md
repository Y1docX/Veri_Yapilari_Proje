# AirBridge — Uçuş Planlama ve Takip Sistemi

Java ile geliştirilmiş; özel veri yapıları, `.abg` dosya tabanlı veri kalıcılığı ve modern JavaFX arayüzü içeren uçuş, pist ve yolcu yönetim sistemi.

## Veri Yapıları Mimarisi

| Yapı | Sınıf | Kullanım Alanı |
| :--- | :--- | :--- |
| **Tek Yönlü Bağlı Liste** | `UcusBagliListe` | Tüm uçuş kayıtlarının yönetimi ve kalıcılığı |
| **Tek Yönlü Bağlı Liste** | `YolcuBagliListe` | Her uçuşa özel yolcu listesi, koltuk ve kimlik çakışma kontrolü |
| **Hash Tablosu (Separate Chaining)** | `UcusHashTable` | Uçuş koduna göre ortalama $O(1)$ arama ve dinamik yeniden boyutlandırma |
| **İkili Arama Ağacı (BST)** | `UcusAgaci` | Tarih ve kalkış saatine göre sıralama (In-Order gezinme) |
| **Dinamik Dizi** | `DinamikDizi`, `PistVeDiziler` | Pist yönetimi ile havayolu, şehir ve uçak tanımlarının saklanması |
| **Kuyruk (FIFO)** | `PistKuyrugu` | Kalkış ve iniş izni bekleyen uçuşların sıralanması; `kuyruk.abg` dosyasında saklanır |

`UcusAgaci` her uçuşu `YYYYAAGGSSDD` biçiminde bir sayıya çevirip (tarih + kalkış saati) buna göre yerleştirir. Bu yüzden `9:30`, `10:00`'dan, `01.01.2027`, `02.01.2027`'den önce gelir. Tarihi veya saati bozuk olan uçuş hata vermez, listenin sonuna gider.

## Öne Çıkan Özellikler
- **Genel Bakış:** Canlı KPI kartları, uçuş durum dağılımı grafiği, pist özeti ve kuyruktan hızlı pist atama.
- **Uçuş Operasyon:** Uçuş ekleme, durum güncelleme, saat erteleme, silme, anlık filtreleme ve CSV (Excel) dışa aktarma.
- **Kontrol Kulesi:** Pist ekleme/silme, bakım modu, FIFO bekleme kuyruğu görselleştirmesi ve canlı işlem günlüğü (günlük yalnızca ekranda görünür, dosyaya yazılmaz).
- **Yolcu İşlemleri:** Etkileşimli 72 koltuklu kabin haritası, yolcu ekleme/arama/silme, CSV aktarma ve Biniş Kartı (2x PNG kaydetme + yazdırma). Biniş kartındaki kare desen **gerçek bir QR kod değildir**: bilet verisinden üretilen rastgele bir doğrulama desenidir, telefonla okutulamaz.
- **Sorgulama & Sıralama:** Canlı Hash tablosu kova/zincir görünümü, BST ağaç diyagramı ve rota filtresi.
- **Giriş & Hesap Oluşturma (JavaFX):** E-posta ve şifre ile giriş, kayıt, kurtarma koduyla şifre sıfırlama, profilde şifre değiştirme; hesaplar `hesaplar.abg` dosyasında saklanır (ayrıntı: [Hesap Sistemi](#hesap-sistemi)).
- **Kalıcılık & Tema:** Veriler `ucuslar.abg`, `yolcular.abg`, `tanimlar.abg` ve `kuyruk.abg` dosyalarında saklanır; Aydınlık ve Koyu tema desteği bulunur.

## Çalıştırma Seçenekleri

### 1. Modern Arayüz — JavaFX (Önerilen)
1. **Java 25** (veya uyumlu JDK) ve **JavaFX SDK 25.0.5.1** sürümünü [Gluon JavaFX](https://gluonhq.com/products/javafx/) üzerinden indirip sabit bir klasöre çıkarın (örnek: `D:/Software/javafx-sdk-25.0.5.1`).
2. IDE üzerinden `javafx-sdk-25.0.5.1/lib` klasöründeki tüm `.jar` dosyalarını projeye **Referenced Libraries** olarak ekleyin.
3. Aşağıdaki VM argümanlarıyla `airbridge.AirBridgeFX` sınıfını çalıştırın:

```text
--module-path D:/Software/javafx-sdk-25.0.5.1/lib --add-modules javafx.controls,javafx.graphics,javafx.fxml,javafx.swing
```

Terminalden derleyip çalıştırmak için (proje kök dizininde, `JFX` yerine kendi `lib` klasörünüzü yazın):

```bash
JFX=D:/Software/javafx-sdk-25.0.5.1/lib
javac --module-path $JFX --add-modules javafx.controls,javafx.graphics,javafx.fxml,javafx.swing -d out -sourcepath src src/airbridge/AirBridgeFX.java
java --module-path $JFX --add-modules javafx.controls,javafx.graphics,javafx.fxml,javafx.swing -cp out airbridge.AirBridgeFX
```

Stil dosyası (`src/airbridge/fx/stil.css`) önce çalışma dizininde, sonra derlenmiş sınıfların bulunduğu klasörün üst dizinlerinde aranır; bulunamazsa konsola uyarı yazılır ve arayüz stilsiz açılır.

### 2. Konsol Sürümü
JavaFX gerektirmez:

```bash
javac -d out -sourcepath src src/airbridge/Main.java
java -cp out airbridge.Main
```

Girdi biterse (ör. `Ctrl+D` veya boru ile verilen girdinin sonu) program hata vermeden "Girdi bitti, program kapatiliyor." yazıp kapanır.

### 3. Swing Arayüzü
JavaFX gerektirmez:

```bash
javac -d out -sourcepath src src/airbridge/AirBridgeGUI.java
java -cp out airbridge.AirBridgeGUI
```

> **Not (Swing eski davranışta kaldı):** Swing arayüzü bu turda değiştirilmedi. Bu yüzden JavaFX ve konsoldan farklı olarak: bekleme kuyruğunu `kuyruk.abg` dosyasına **kaydetmez** (kuyruk yalnızca bellekte tutulur); reddedilen kaydın **nedenini her yerde göstermez** (veri katmanı kuralları yine uygular, yani geçersiz kayıt dosyaya girmez; ama ör. uçuş ekleme ekranı reddedilse bile "eklendi" diyebilir); silinen uçuşun kuyruk ve pist kaydını **temizlemez**. Tam özellik için JavaFX arayüzünü kullanın.

## Testler
Testler kütüphane kullanmaz; her test sınıfının kendi `main` metodu vardır. Hepsini tek seferde derleyip çalıştırmak için (proje kök dizininde):

```bash
javac -d out -sourcepath src src/airbridge/Main.java test/airbridge/*.java
for t in DinamikDiziTest UcusHashTableTest PistKuyruguTest PistVeDizilerTest YolcuBagliListeTest YolcuKurallariTest UcusKurallariTest UcusTest UcusAgaciTest KullaniciYoneticisiTest KonsolAkisTest; do
  java -cp out airbridge.$t || break
done
```

Tek bir test için: `java -cp out airbridge.UcusHashTableTest`. (`Main.java` derleme satırında yazılıdır çünkü `KonsolAkisTest` konsol programını ayrı bir süreç olarak başlatır.)

| Test | Neyi sınar |
| :--- | :--- |
| `DinamikDiziTest` | Dinamik dizi: ekleme, büyüme, silme |
| `UcusHashTableTest` | Hash tablosu: ekleme, arama, yeniden boyutlandırma |
| `PistKuyruguTest` | Kuyruk sırası, `kuyruk.abg` kalıcılığı, bozuk satır koruma, `KALKIS`/`INIS` tipleri |
| `PistVeDizilerTest` | Pist ve tanım dosyası (`tanimlar.abg`), bozuk satır koruma, pist atama kuralları |
| `YolcuBagliListeTest` | Yolcu ekleme/silme, çakışma ve girdi kuralları |
| `YolcuKurallariTest` | TC/pasaport, bilet no ve koltuk kuralları |
| `UcusKurallariTest` | Uçuş kodu, tarih ve saat kuralları, BST zaman anahtarı |
| `UcusTest` | Uçuş listesi ve `ucuslar.abg`: kayıt, bozuk satır, okunamayan dosya, erteleme |
| `UcusAgaciTest` | BST sırası (tarih + kalkış saati; bozuk değerler sonda) |
| `KullaniciYoneticisiTest` | Hesap sistemi: kayıt, giriş, kilit, kurtarma kodu, şifre sıfırlama/değiştirme |
| `KonsolAkisTest` | Konsol programını gerçek süreç olarak çalıştırır (boş girdi, kuyruk, pist kuralları, yolcu kuralları, okunamayan dosya uyarıları) |

Ortak kurallar:
- Dosya kullanan her test **geçici bir klasörde** çalışır ve işi bitince siler; çalışma dizinine hiçbir dosya yazmaz, gerçek `.abg` dosyalarınıza dokunmaz. Testleri proje kökünden çalıştırmak güvenlidir.
- Bir test kalırsa (`kalan > 0`) program **çıkış kodu 1** ile biter; hepsi geçerse 0. Her testte `Toplam: N, gecen: G, kalan: K` satırı yazılır; `DinamikDiziTest`, `UcusHashTableTest`, `YolcuBagliListeTest` ve `YolcuKurallariTest` bu satırdan sonra bir de `Tum testler gecti.` yazar, yani onlarda son satır `Toplam` değildir.
- Testler paylaşılan bir test yolu kullandığı için **sırayla** çalıştırılmalı, aynı anda paralel çalıştırılmamalıdır.

## Veri Dosyaları
Tüm `.abg` dosyaları **UTF-8** olarak yazılır ve **katı UTF-8** okunur (baştaki BOM ve Windows satır sonu `\r\n` sorun çıkarmaz).

| Dosya | İçerik | Git'te |
| :--- | :--- | :--- |
| `ucuslar.abg` | Uçuşlar (satır başına 9 alan, `;` ile ayrılmış) | hayır |
| `yolcular.abg` | Yolcular | hayır |
| `tanimlar.abg` | Pistler, havayolları, şehirler, uçaklar | evet |
| `kuyruk.abg` | Pist bekleme kuyruğu; satır: `ucusKodu;KALKIS` veya `ucusKodu;INIS` | hayır |
| `hesaplar.abg` | JavaFX hesapları (şifre düz metin değil) | hayır |
| `kullanicilar.abg` | Yalnızca eski Swing girişi (düz metin) | hayır |
| `*.abg.tmp` | Kayıt sırasında kullanılan geçici dosya | hayır |

`.abg` dosyaları **çalışma dizinine göre** açılır; yoksa o dizinde yeniden oluşturulur. Programı her zaman **proje kök dizininden** çalıştırın (IDE'de "Working directory" proje kökü olmalı). Başka bir klasörden çalıştırılırsa veriler boş görünür ve yeni `.abg` dosyaları o klasöre yazılır.

> **Aynı dizinde aynı anda tek program çalıştırın.** İki program (ör. JavaFX ve konsol) aynı `.abg` dosyalarını paylaşır ve aralarında **kilit yoktur**. Her program dosyayı açılışta okuyup bellekteki hâlini yazar; bu yüzden diğer programın o sırada eklediği uçuş, yolcu veya pist kaydı ilk kayıtta **ezilebilir** (kaybolabilir). Yalnızca `hesaplar.abg` bunun dışındadır: her kayıt/giriş öncesi yeniden okunur ([Hesap Sistemi](#hesap-sistemi)).

### Bozuk satırlar ve okunamayan dosya
- **Bozuk satır silinmez.** Dosyada okunamayan bir satır (alan sayısı yanlış, bilinmeyen tür, tekrar eden uçuş kodu, elle bozulmuş kayıt vb.) listeye alınmaz ama uçuş ve pist/tanım dosyalarında program açılışta "silinmedi, dosyada korunuyor" uyarısı verir (kuyruk ve hesap dosyalarında uyarı yoktur, satır yine korunur) ve sonraki her kayıtta dosyaya **aynen geri yazılır**. Elle düzeltince bir sonraki açılışta normal kayıt olarak yüklenir. Bu koruma uçuş, yolcu, pist/tanım, kuyruk ve hesap dosyaları için geçerlidir. Yolcu dosyasında yüklenemeyen satır (alan sayısı yanlış, aynı koltuk veya kimlik tekrarı) gizli kalır ama silinmez; açılışta `N yolcu satiri yuklenemedi, silinmedi, dosyada korunuyor.` uyarısı çıkar. Satırı bozuk olduğu için listede görünmeyen bir uçuşun koduyla **yeni uçuş eklenemez** (eklenseydi o koda ait yolcu satırları silinirdi); önce dosyada düzeltin. Uçuşu bulunamayan yolcu satırları da silinmez; aynı kodlu yeni bir uçuş **başarıyla eklenirse** o koda ait eski yolcu satırları silinir (yeni uçuşa eski yolcular bağlanmasın diye). Bu yüzden yukarıdaki bozuk satır koduyla ekleme reddedilir.
- **Okunamayan dosyaya yazılmaz.** `ucuslar.abg`, `yolcular.abg`, `tanimlar.abg` veya `kuyruk.abg` UTF-8 değilse (ör. Not Defteri'nde ANSI olarak kaydedilmişse) ya da açılamıyorsa konsol ve JavaFX sürümü açılışta bunu `UYARI` olarak gösterir (eski Swing sürümü uyarı göstermez; konsolda `UYARI: <dosya> okunamadi ...` satırı), o dosyanın verisini yüklemez ve dosyaya **hiçbir şey yazmaz**; dosya baytı baytına olduğu gibi kalır. Bu durumda yapılan değişiklikler dosyaya kaydedilmez: yolcu ekleme `Yolcu dosyaya yazilamadi, kayit eklenmedi.` der ve yolcu eklenmez. Düzeltmek için dosyayı UTF-8 olarak yeniden kaydedin ve programı yeniden açın.
- **Yazma başarısız olursa işlem geri alınır.** Dosyaya yazılamayan (salt okunur klasör, dolu disk, okunamayan dosya) uçuş silme, uçuş ekleme ve yolcu ekleme işlemi bellekte de geri alınır; program "silindi/eklendi" demez, liste dosyayla aynı kalır.
- Yazma işlemleri önce `<dosya>.tmp` dosyasına yapılıp tek hamlede yerine taşınır; yarım kalan yazma asıl dosyayı bozmaz.
- Açılışta kuyruktaki, tabloda artık bulunmayan veya iptal edilmiş uçuşlar kuyruktan çıkarılır. Uçuş satırı bozuk olduğu için yüklenemeyen bir uçuşun kuyruk kaydı da bu yüzden silinir (uçuş satırının kendisi dosyada kalır).

## Girdi Kuralları
JavaFX ve konsol aynı kural sınıflarını (`UcusKurallari`, `YolcuKurallari`) kullanır; veri katmanı da aynı kuralları son kez denetler, yani kural dışı kayıt dosyaya yazılmaz. Reddedilen kayıtta sebep ekranda gösterilir. **Tek fark tarih girişidir:** konsol `8.12.2026` yazımını kabul eder, JavaFX tarih kutusu ise katı `GG.AA.YYYY` ister (aşağıya bakın).

**Uçuş**
- **Uçuş kodu:** Baştaki/sondaki boşluk atılır ve büyük harfe çevrilir (` tk1 ` → `TK1`). İçinde boşluk veya `;` olamaz. Aynı kod (büyük/küçük harf farksız) ikinci kez eklenemez.
- **Tarih:** `GG.AA.YYYY` ve **gerçek bir gün** olmalı. Konsolda `8.12.2026` kabul edilir ve `08.12.2026` olarak saklanır. JavaFX tarih kutusu **katıdır**: gün ve ay 2 hane, yıl 4 hane olmalıdır (`08.12.2026`); `8.12.2026` kırmızı işaretlenir ve kayıt durur (takvimden seçmek de olur). İkisinde de `31.02.2027` ve `29.02.2027` (artık yıl değil) reddedilir, `29.02.2028` geçerlidir. Geçmiş tarih serbesttir.
- **Saat:** `SS:DD`, `00:00` – `23:59`. `9:30` kabul edilir ve `09:30` olarak saklanır; `24:00` ve `12:60` reddedilir.
- Kalkış ve varış yeri aynı olamaz; tüm alanlar dolu olmalı; alanlarda `;` kullanılamaz.
- İptal edilmiş veya inmiş (`INDI`) uçuşun saati ertelenemez.

**Pist ve kuyruk**
- İptal edilmiş uçuş kuyruğa alınamaz. Konsolda iptal edilmiş uçuş elle piste de yazılamaz (`Iptal edilmis ucus piste yazilamaz`).
- Aynı uçuş iki piste yazılamaz (veri katmanı reddeder); böylece uçuş silinince hiçbir pist silinmiş uçuşla dolu kalmaz. Konsolda pistte olan uçuş kuyruğa da eklenemez (`TK100 zaten Pist-1 uzerinde`).
- `YOK` kodlu uçuş kuyruğa alınamaz, çünkü `tanimlar.abg` içinde `YOK` boş pist demektir.
- Konsolda "Siradaki Ucaga Otomatik Pist Ver" (Kontrol Kulesi, 6) izin veremezse nedenini ayrı ayrı söyler: kuyruk boş, müsait pist yok veya baştaki uçak zaten pistte. Baştaki uçak pistteyse kuyruktan çıkarılmaz; pist boşalınca sıra ona gelir.

**Yolcu**
- **Yolcu araması (JavaFX):** Ad, TC, bilet no ve koltukta aranır; Türkçe harfler katlanır: `I`, `İ`, `ı`, `i` aynı harf, `ş`/`ğ`/`ü`/`ö`/`ç` de `s`/`g`/`u`/`o`/`c` sayılır (`irem` yazınca `İrem` bulunur). Konsolda yolcu yalnız TC veya bilet no ile aranır.
- **Kimlik:** TC kimlik no tam 11 rakam **veya** pasaport no 6–9 harf/rakam (ASCII; tire ve boşluk yok).
- **Bilet no:** 2–20 karakter; yalnızca harf, rakam ve `-`.
- **Koltuk:** `1A` – `12F` (12 sıra, A–F harfleri; 72 koltuk). `7c` → `7C` olur; `07C`, `13A`, `7G` geçersizdir.
- Aynı uçuşta aynı koltuk, aynı TC/pasaport veya aynı bilet no ikinci kez kullanılamaz.

## Hesap Sistemi
JavaFX arayüzündeki giriş ekranı (`GirisEkrani`) iş mantığını `KullaniciYoneticisi` sınıfına bırakır.

- **`hesaplar.abg`:** Yeni hesap satırı 8 alanlıdır: `HESAP;eposta;adSoyad;iterasyon;salt;hash;kurtarmaSalt;kurtarmaHash`. Eski 6 alanlı satırlar (kurtarma kodu olmadan) hâlâ geçerlidir; böyle bir hesapta şifre sıfırlama yapılamaz. Şifre **düz metin olarak saklanmaz**; yalnızca PBKDF2 (HMAC-SHA256, 120.000 tekrar, rastgele salt) özeti yazılır. Kurtarma kodu da düz yazılmaz, yalnızca özeti saklanır. Dosya `.gitignore` içindedir, git'e girmez.
- **Kayıt onayı:** Kayıt formunda, ad soyad ve e-postanın yalnızca bu bilgisayardaki `hesaplar.abg` dosyasında saklanacağını kabul eden bir onay kutusu vardır; işaretlenmeden kayıt yapılmaz. Onayın kendisi dosyaya yazılmaz.
- **Kurtarma kodu:** Kayıt tamamlanınca 16 karakterlik bir kod (`XXXX-XXXX-XXXX-XXXX`; karışmasın diye `I`, `O`, `0`, `1` kullanılmaz) **yalnızca bir kez** gösterilir. Kullanıcı kodu güvenli bir yere kaydetmelidir; program kodu sonradan tekrar gösteremez (dosyada yalnızca özeti vardır). Kod büyük/küçük harf, boşluk ve tire fark etmeden kabul edilir.
- **Şifre sıfırlama:** Giriş ekranından e-posta + kurtarma kodu + yeni şifre ile yapılır. E-posta yoksa, hesapta kod yoksa veya kod yanlışsa hepsinde aynı hata verilir (hesabın var olup olmadığı belli olmaz). Yanlış kod denemesi aşağıdaki kilide sayılır. Başarılı sıfırlamadan sonra **yeni bir kurtarma kodu** üretilir ve eskisi geçersiz olur.
- **Şifre değiştirme:** Giriş yaptıktan sonra profilden yapılır; mevcut şifre doğru girilmeli, yeni şifre eskisiyle aynı olamaz. Kurtarma kodu **değişmez**.
- **Kenar çubuğu:** Giriş yapan kullanıcının gerçek adı ve e-postası gösterilir.
- **Dosya güvenliği:** Okunamayan (ör. UTF-8 olmayan) dosyanın üzerine yazılmaz; kayıt ve giriş kapatılır. Ayrıştırılamayan veya elle bozulmuş satırlar atlanır ama silinmez, sonraki kayıtta dosyaya aynen geri yazılır. Aynı klasörde iki program açıksa her kayıt/giriş öncesi dosya yeniden okunur, biri diğerinin hesabını silmez.
- **`kullanicilar.abg`:** Yalnızca eski Swing giriş penceresi (`airbridge.gui.LoginGUI`) kullanır ve düz metin tutar; JavaFX arayüzü bu dosyayı **kullanmaz**. Eski hesaplar `hesaplar.abg`'ye **taşınmaz** (düz metin şifreler yeni kurallara uymaz); JavaFX'te hesabı yeniden oluşturun.
- **Hatalı giriş kilidi:** Her e-posta için ayrı sayılır; aynı e-postaya 5 hatalı denemeden sonra o e-posta 30 sn kilitlenir (olmayan hesaplarda da aynı davranış, hesabın varlığı belli olmaz). Kilit **yalnızca bellekte** tutulur: çıkış yapıp giriş ekranına dönünce sürer, ama program kapanınca sıfırlanır. Boş veya biçimi bozuk e-posta deneme hakkından düşmez. Kilit tablosu en çok 100 e-postayı izler. Hepsinde hatalı deneme birikirse, tabloda yeri olmayan yeni e-postalar **ortak bir sayaçta** toplanır ve ortak sayaç dolunca birlikte 30 sn beklerler. Böylece 100 farklı e-posta denenerek bir kullanıcının sayacı silinemez.
- **Kayıt kuralları:**
  - *Ad Soyad:* 2–50 karakter, en az iki kelime, harfle başlar; yalnızca Latin harfleri (Türkçe harfler dahil), boşluk, tire, nokta ve kesme işareti.
  - *E-posta:* En fazla 100 karakter, tek `@`, yalnızca İngilizce harf, rakam ve `. _ % + -`; büyük/küçük harf ayrımı yoktur.
  - *Şifre:* 8–64 karakter; en az bir büyük harf, bir küçük harf ve bir rakam. Latin harfleri, rakamlar ve boşluk dışındaki tüm klavye işaretleri (`` ! " # $ % & ' ( ) * + , - . / : ; < = > ? @ [ \ ] ^ _ ` { | } ~ ``) kullanılabilir; boşluk, kontrol/görünmez karakter ve emoji kullanılamaz. Çok yaygın şifreler, adınız/soyadınız veya e-postanın `@` öncesi kısmı geçen şifreler reddedilir (I/ı/İ/i ve ş/s gibi harfler aynı sayılır).
  - Ad ve şifre kaydedilmeden önce Unicode NFC biçimine getirilir; macOS'ta ayrışık yazılan `ş`, `é` gibi harfler de doğru çalışır.
- **Sürüm uyarısı:** 8 alanlı `hesaplar.abg` satırlarını eski program sürümü bozuk satır sayar (silmez ama o hesaplarla giriş yapılamaz).

### Yapılmayanlar
Bunlar dış servis veya uydurma bilgi gerektireceği için bilerek eklenmedi:
- E-posta doğrulama / doğrulama kodu gönderme.
- "Beni hatırla" ve oturum zaman aşımı.
- Rol veya yetki ayrımı (tüm kullanıcılar aynı yetkidedir).
- Hesap silme.
- Eski `kullanicilar.abg` hesaplarının taşınması.
- İşlem günlüğünün dosyaya kaydedilmesi (günlük yalnızca ekranda görünür).
