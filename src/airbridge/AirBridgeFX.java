package airbridge;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.DinamikDizi;
import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.fx.GirisEkrani;
import airbridge.fx.Ikon;
import airbridge.fx.KontrolKulesiEkrani;
import airbridge.fx.SorgulamaEkrani;
import airbridge.fx.UcusOperasyonEkrani;
import airbridge.fx.YolcuIslemleriEkrani;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.Oturum;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import airbridge.model.UcusNode;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSource;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;

public class AirBridgeFX extends Application {

    private static final DateTimeFormatter SAAT_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final String STIL_YOLU = "src/airbridge/fx/stil.css";
    // Bu pencere genisliginin altinda Genel Bakis kartlari yan yana sigmaz (yatay tasma olurdu),
    // bu yuzden iki satira dagitilir. 1340 = kenar cubugu + bosluklar + liste ve dagilim kartinin en dar hali
    private static final double DAR_PENCERE = 1340;

    private final UcusBagliListe ucusListesi = new UcusBagliListe();
    private final UcusHashTable ucusHashTablosu = new UcusHashTable();
    private final PistVeDiziler kule = new PistVeDiziler(4);
    private final PistKuyrugu pistKuyrugu = new PistKuyrugu();
    // yeni olay sona eklenir, ekranda sondan basa dogru gosterilir
    private final DinamikDizi<String[]> olayGunlugu = new DinamikDizi<>();

    private Scene sahne;
    private Oturum oturum; // null: henuz giris yapilmadi
    private String seciliYolcuUcusKodu = null;
    private int aktifSayfa = -1; // -1: giris ekrani
    private boolean koyuTema = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        verileriYukle();

        sahne = new Scene(girisEkrani(), 1360, 840);
        String cssYolu = stilYolunuBul();
        if (cssYolu != null) {
            sahne.getStylesheets().add(cssYolu);
        }
        // Genel Bakis dar/genis duzen arasinda gecince yeniden cizilir
        sahne.widthProperty().addListener((obs, eski, yeni) -> {
            boolean eskiDar = eski.doubleValue() < DAR_PENCERE;
            boolean yeniDar = yeni.doubleValue() < DAR_PENCERE;
            if (aktifSayfa == 0 && eskiDar != yeniDar) {
                sayfaAc(0);
            }
        });

        stage.setTitle("AirBridge - Uçuş Planlama ve Takip Sistemi");
        stage.setScene(sahne);
        stage.setMinWidth(1180);
        stage.setMinHeight(740);
        stage.show();

        // Pencere acildiktan sonra tek uyari: kullanici bozuk satirlarin silinmedigini bilsin
        String dosyaUyarisi = dosyaUyarisiMetni();
        if (dosyaUyarisi != null) {
            Alert uyari = new Alert(Alert.AlertType.WARNING);
            uyari.initOwner(stage);
            uyari.setTitle("Veri Dosyası Uyarısı");
            uyari.setHeaderText("Bazı kayıtlar okunamadı");
            uyari.setContentText(dosyaUyarisi);
            Platform.runLater(uyari::showAndWait);
        }
    }

    // Dosyalari yukler; pencereden ayri tutuldu ki acilis sirasi pencere acmadan denenebilsin
    private void verileriYukle() {
        DosyaYoneticisi.dosyalariKontrolEt();
        ucusListesi.dosyadanUcuslariYukle();
        kule.dosyadanYukle(PistVeDiziler.TANIM_DOSYASI);
        hashYenile();
        pistKuyrugu.dosyadanYukle(PistKuyrugu.KUYRUK_DOSYASI);
        // hash dolduktan sonra: silinmis veya iptal edilmis ucuslar kuyrukta kalmasin.
        // ucuslar.abg okunamadiysa liste bostur; o zaman kuyrugun tamami "gecersiz" sayilip silinirdi
        if (ucusListesi.dosyaHatasi() == null) {
            pistKuyrugu.gecersizleriCikar(ucusHashTablosu);
        }
    }

    // Okunamayan dosya veya bozuk satir yoksa null
    private String dosyaUyarisiMetni() {
        String metin = "";
        String dosyaHatasi = ucusListesi.dosyaHatasi();
        if (dosyaHatasi != null) {
            metin += dosyaHatasi + "\n";
        }
        int bozukUcus = ucusListesi.bozukSatirSayisi();
        if (bozukUcus > 0) {
            metin += "ucuslar.abg: " + bozukUcus + " satır okunamadı.\n";
        }
        int bozukTanim = kule.bozukSatirSayisi();
        if (bozukTanim > 0) {
            metin += PistVeDiziler.TANIM_DOSYASI + ": " + bozukTanim + " satır okunamadı.\n";
        }
        // okunamayan diger dosyalar: yoksa kullanici "kaydedildi" sanip degisikliklerini kaybederdi
        String[] digerHatalar = {kule.dosyaHatasi(), pistKuyrugu.dosyaHatasi(), DosyaYoneticisi.yolcuDosyaHatasi()};
        for (String hata : digerHatalar) {
            if (hata != null) {
                metin += hata + "\n";
            }
        }
        int bozukYolcu = ucusListesi.bozukYolcuSatirSayisi();
        if (bozukYolcu > 0) {
            metin += "yolcular.abg: " + bozukYolcu + " yolcu satırı yüklenemedi, silinmedi, dosyada korunuyor.\n";
        }
        if (metin.isEmpty()) {
            return null;
        }
        return metin + "Bu satırlar silinmedi, dosyada korunuyor. Dosyayı düzeltip programı yeniden açabilirsiniz.";
    }

    // Stil dosyasini calisma dizininden bagimsiz bulur (IDE baska klasorden baslatabilir).
    // Sira: calisma dizini, derlenmis siniflarin 4 ust dizini, classpath. Bulunamazsa null.
    private static String stilYolunuBul() {
        Path calismaDizini = Path.of(STIL_YOLU);
        if (Files.exists(calismaDizini)) {
            return calismaDizini.toAbsolutePath().toUri().toString();
        }

        try {
            CodeSource kod = AirBridgeFX.class.getProtectionDomain().getCodeSource();
            Path dizin = kod == null ? null : Path.of(kod.getLocation().toURI());
            // ornek: IntelliJ out/production/Proje -> 3 ust dizin proje koku
            for (int i = 0; i <= 4 && dizin != null; i++) {
                Path aday = dizin.resolve(STIL_YOLU);
                if (Files.exists(aday)) {
                    return aday.toUri().toString();
                }
                dizin = dizin.getParent();
            }
        } catch (URISyntaxException | RuntimeException e) {
            // konum okunamazsa classpath denenir
        }

        URL kaynak = AirBridgeFX.class.getResource("/airbridge/fx/stil.css");
        if (kaynak != null) {
            return kaynak.toExternalForm();
        }
        System.err.println("UYARI: stil.css bulunamadı (" + STIL_YOLU + "). Arayüz stilsiz açılacak; "
                + "programı proje kök dizininden çalıştırın.");
        return null;
    }

    private void hashYenile() {
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            ucusHashTablosu.ekle(g);
            g = g.next;
        }
    }

    private int ucusSayisi() {
        int sayi = 0;
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            sayi++;
            g = g.next;
        }
        return sayi;
    }

    // bagli listeyi once sayar, sonra tam boyutlu diziye doldurur
    private UcusNode[] ucusListesiGetir() {
        UcusNode[] liste = new UcusNode[ucusSayisi()];
        UcusNode g = ucusListesi.getHead();
        int i = 0;
        while (g != null) {
            liste[i] = g;
            i++;
            g = g.next;
        }
        return liste;
    }

    private static int durumSay(UcusNode[] ucuslar, FlightStatus durum) {
        int sayi = 0;
        for (UcusNode u : ucuslar) {
            if (u.durum == durum) {
                sayi++;
            }
        }
        return sayi;
    }

    private int toplamYolcuSayisi() {
        int toplam = 0;
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            toplam += g.yolcular.yolcuSayisi();
            g = g.next;
        }
        return toplam;
    }

    private void sayfaAc(int sayfa) {
        this.aktifSayfa = sayfa;
        Parent kok = switch (sayfa) {
            case 0 -> genelBakisEkrani();
            case 1 -> UcusOperasyonEkrani.olustur(
                    ucusListesi, ucusHashTablosu, kule, pistKuyrugu,
                    pistKuyrugu.ucakSayisi(),
                    oturum, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    () -> sayfaAc(1));
            case 2 -> KontrolKulesiEkrani.olustur(
                    kule, pistKuyrugu, ucusListesi, olayGunlugu,
                    oturum, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    () -> sayfaAc(2));
            case 3 -> YolcuIslemleriEkrani.olustur(
                    ucusListesi, seciliYolcuUcusKodu, pistKuyrugu.ucakSayisi(),
                    oturum, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    yeniKod -> {
                        this.seciliYolcuUcusKodu = yeniKod;
                        sayfaAc(3);
                    });
            case 4 -> SorgulamaEkrani.olustur(
                    ucusListesi, ucusHashTablosu, kule,
                    pistKuyrugu.ucakSayisi(),
                    oturum, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap);
            default -> genelBakisEkrani();
        };
        sahne.setRoot(kok);
    }

    private void temaDegistir() {
        this.koyuTema = !this.koyuTema;
        sayfaAc(aktifSayfa);
    }

    // Oturum ve kullaniciya ait secim temizlenir: sonraki kisi oncekinin ekranini gormesin
    private void cikisYap() {
        this.oturum = null;
        this.seciliYolcuUcusKodu = null;
        this.aktifSayfa = -1; // giris ekraninda pencere boyutu degisince Genel Bakis acilmasin
        sahne.setRoot(girisEkrani());
    }

    private Parent girisEkrani() {
        Parent giris = GirisEkrani.olustur(
                ucusSayisi(),
                kule.pistSayisi(),
                toplamYolcuSayisi(),
                yeniOturum -> {
                    this.oturum = yeniOturum;
                    sayfaAc(0);
                });
        if (koyuTema) {
            giris.getStyleClass().add("dark"); // giris ekrani da secili temada acilsin
        }
        return giris;
    }

    private Parent genelBakisEkrani() {
        UcusNode[] ucuslar = ucusListesiGetir();
        int toplam = ucuslar.length;
        int iptal = durumSay(ucuslar, FlightStatus.IPTAL);
        int aktif = toplam - iptal;
        int yolcu = toplamYolcuSayisi();
        double ortDoluluk = aktif == 0 ? 0 : (double) yolcu / (aktif * YolcuKurallari.KAPASITE);

        int toplamPist = kule.pistSayisi();
        int musaitPist = kule.musaitPistSayisi();
        int doluPist = 0;
        int bakimdaPist = 0;
        for (int i = 0; i < toplamPist; i++) {
            Pist p = kule.pistGetir(i);
            if (p == null) continue;
            if (p.durum == PistDurumu.DOLU) doluPist++;
            else if (p.durum == PistDurumu.BAKIMDA) bakimdaPist++;
        }

        int kuyrukSayisi = pistKuyrugu.ucakSayisi();
        int kalkisKuyruk = 0;
        int inisKuyruk = 0;
        KuyrukNode kg = pistKuyrugu.siradakiUcus();
        while (kg != null) {
            // islem tipi veri katmaninda KALKIS/INIS sabitine cevrilir; toLowerCase yerele gore yanlis sayardi
            if (PistKuyrugu.INIS.equals(kg.islemTipi)) inisKuyruk++;
            else kalkisKuyruk++;
            kg = kg.next;
        }

        boolean dar = sahne != null && sahne.getWidth() < DAR_PENCERE;

        HBox kpiler = new HBox(dar ? 16 : 20,
                buyut(kpi(Ikon.UCAK, "mavi", "Kayıtlı Uçuşlar", String.valueOf(toplam),
                        aktif + " aktif", "iyi", iptal + " iptal")),
                buyut(kpi(Ikon.YOLCU, "yesil", "Toplam Yolcu", String.valueOf(yolcu),
                        "%" + Math.round(ortDoluluk * 100), "iyi", YolcuKurallari.KAPASITE + " koltuk kapasite bazlı")),
                buyut(kpi(Ikon.KULE, "amber", "Müsait Pist", musaitPist + " / " + toplamPist,
                        bakimdaPist > 0 ? bakimdaPist + " bakımda" : "Dinamik Dizi",
                        bakimdaPist > 0 ? "uyari" : "iyi",
                        doluPist + " dolu · " + bakimdaPist + " bakımda")),
                buyut(kpi(Ikon.SAAT, "mor", "Bekleme Kuyruğu", String.valueOf(kuyrukSayisi),
                        "FIFO", "notr",
                        kuyrukSayisi == 0 ? "Bekleyen uçuş yok" : kalkisKuyruk + " kalkış · " + inisKuyruk + " iniş")));

        // Ucus Ozeti
        VBox liste = new VBox();
        if (ucuslar.length == 0) {
            liste.getChildren().add(lbl("Henüz kayıtlı uçuş yok. Uçuş Operasyon sekmesinden ekleyebilirsiniz.", "kucuk-soluk"));
        } else {
            // BST'nin in-order dizisi tarih + saate gore siralidir ("9:30" > "10:00" metin hatasi olmaz)
            UcusAgaci agac = new UcusAgaci();
            for (UcusNode u : ucuslar) {
                agac.ekle(u);
            }
            UcusNode[] sirali = agac.siraliDizi();
            for (int k = 0; k < sirali.length && k < 5; k++) {
                liste.getChildren().add(yaklasanSatir(sirali[k]));
            }
        }

        Button tumunuGorBtn = btn("Tümünü gör", Ikon.SAG, "btn-hayalet", "btn-kucuk");
        tumunuGorBtn.setOnAction(e -> sayfaAc(1));
        VBox yaklasan = kart(kartBaslik("Uçuş Özeti", "İlk 5 uçuş (tarih ve saat sırasıyla)", tumunuGorBtn), liste);
        buyut(yaklasan);

        VBox dagilim = durumDagilimi(ucuslar);
        genislik(dagilim, 390);

        // Alt satir: Pist Durumu + Bekleme Kuyrugu ozet kartlari
        HBox pistlerSatir = new HBox(12);
        int gosterilecekPist = Math.min(4, toplamPist);
        if (gosterilecekPist == 0) {
            pistlerSatir.getChildren().add(lbl("Tanımlı pist yok.", "kucuk-soluk"));
        } else {
            for (int i = 0; i < gosterilecekPist; i++) {
                Pist p = kule.pistGetir(i);
                if (p == null) continue;
                String tur = switch (p.durum) {
                    case DOLU -> "dolu";
                    case BAKIMDA -> "bakimda";
                    default -> "musait";
                };
                String altBilgi = switch (p.durum) {
                    case DOLU -> p.aktifUcusKodu + " · pistte";
                    case BAKIMDA -> "Bakımda";
                    default -> "Atamaya hazır";
                };
                pistlerSatir.getChildren().add(buyut(pistMini("Pist " + p.pistNo, p.durum.getLabel(), tur, altBilgi)));
            }
        }
        Button kuleyeGitBtn = btn("Kontrol Kulesi", Ikon.SAG, "btn-hayalet", "btn-kucuk");
        kuleyeGitBtn.setOnAction(e -> sayfaAc(2));
        VBox pistKart = kart(
                kartBaslik("Pist Durumu", toplamPist + " pist · dinamik dizi", kuleyeGitBtn),
                pistlerSatir);
        buyut(pistKart);

        VBox kuyrukListe = new VBox(6);
        KuyrukNode siradaki = pistKuyrugu.siradakiUcus();
        if (siradaki == null) {
            kuyrukListe.getChildren().add(lbl("Kuyrukta bekleyen uçuş yok.", "kucuk-soluk"));
        } else {
            int sira = 1;
            KuyrukNode gez = siradaki;
            while (gez != null && sira <= 3) {
                UcusNode u = ucusListesi.ucusBul(gez.ucusKodu);
                String altDetay = (u == null) ? "Kayıtlı uçuş"
                        : sehirKodu(u.kalkisYeri) + " → " + sehirKodu(u.varisYeri) + " · " + u.kalkisSaati;
                boolean inisMi = PistKuyrugu.INIS.equals(gez.islemTipi);
                kuyrukListe.getChildren().add(kuyrukMini(
                        sira, gez.ucusKodu, inisMi ? "İniş" : "Kalkış",
                        inisMi ? "inis" : "kalkis", altDetay));
                gez = gez.next;
                sira++;
            }
        }

        Button pistVerBtn = btn("Sıradakine Pist Ver", Ikon.KALKIS, "btn-ana", "btn-kucuk");
        pistVerBtn.setDisable(siradaki == null);
        pistVerBtn.setOnAction(e -> {
            KuyrukNode ilk = pistKuyrugu.siradakiUcus();
            if (ilk == null) return;
            int atanan = kule.siradakineIzinVer(pistKuyrugu);
            if (atanan == -1) {
                // pist varken -1: ucak zaten bir pistte ya da kod gecersiz, "pist yok" demek yanlis olur
                boolean pistVar = kule.bosPistBul() != -1;
                int mevcutPist = kule.ucusunPistNo(ilk.ucusKodu);
                String mesaj;
                if (!pistVar) {
                    mesaj = "Şu anda müsait pist yok. Kontrol Kulesi ekranından bir pisti boşaltabilirsiniz.";
                } else if (mevcutPist != -1) {
                    mesaj = ilk.ucusKodu + " zaten Pist-" + mevcutPist + " üzerinde; önce o pisti boşaltın.";
                } else {
                    mesaj = ilk.ucusKodu + " uçuşuna pist atanamadı; uçuş kodu geçersiz.";
                }
                Alert uyari = new Alert(Alert.AlertType.WARNING);
                uyari.setTitle(pistVar ? "Pist Atanamadı" : "Müsait Pist Yok");
                uyari.setHeaderText(null);
                uyari.setContentText(mesaj);
                uyari.showAndWait();
            } else {
                String saat = LocalTime.now().format(SAAT_FMT);
                boolean inisMi = PistKuyrugu.INIS.equals(ilk.islemTipi);
                olayGunlugu.ekle(new String[]{
                        saat,
                        ilk.ucusKodu + " Pist-" + atanan + "'e atandı",
                        (inisMi ? "İniş" : "Kalkış") + " izni verildi",
                        "mavi",
                        inisMi ? Ikon.INIS : Ikon.KALKIS
                });
                sayfaAc(0);
            }
        });

        VBox kuyrukKart = kart(kartBaslik("Bekleme Kuyruğu", null, pistVerBtn), kuyrukListe);
        kuyrukKart.setSpacing(12);

        VBox icerik;
        if (dar) {
            // Dar pencere: liste ve pistler tam satir, ikisi arasinda dagilim + kuyruk yan yana
            buyut(kuyrukKart);
            HBox orta = new HBox(20, dagilim, kuyrukKart);
            icerik = new VBox(16, kpiler, yaklasan, orta, pistKart);
        } else {
            genislik(kuyrukKart, 390);
            HBox orta = new HBox(20, yaklasan, dagilim);
            dikeyBuyut(orta);
            HBox alt = new HBox(20, pistKart, kuyrukKart);
            icerik = new VBox(16, kpiler, orta, alt);
        }

        Button yeniUcusBtn = btn("Yeni Uçuş", Ikon.ARTI, "btn-ana");
        yeniUcusBtn.setOnAction(e -> sayfaAc(1));

        return kabuk(0, toplam, kuyrukSayisi,
                oturum, koyuTema, this::sayfaAc, this::temaDegistir, this::cikisYap,
                "Genel Bakış", "Canlı veri yapıları özeti", icerik, yeniUcusBtn);
    }

    private VBox kpi(String ikon, String renk, String ad, String deger, String trend, String trendTur, String alt) {
        StackPane ik = sinif(new StackPane(Ikon.of(ikon, 20)), "kpi-ikon", "kpi-" + renk);
        HBox ust = satir(10, lbl(ad, "kpi-etiket"), esnek(), ik);
        HBox orta = satir(10, lbl(deger, "kpi-deger"), rozet(trend, trendTur));
        VBox v = new VBox(4, ust, orta, lbl(alt, "kpi-alt"));
        v.getStyleClass().addAll("kart", "kpi");
        // ayni tercih genisligi: HBox bos alani esit dagitir, 4 kart esit genislikte olur
        v.setPrefWidth(200);
        return v;
    }

    private HBox yaklasanSatir(UcusNode u) {
        VBox saat = genislik(new VBox(1, lbl(u.kalkisSaati, "saat-buyuk"), lbl("→ " + u.varisSaati, "kucuk-soluk")), 64);
        // ucus ve rota sutunlari dar pencerede kisalir (uzun adlar "..." ile biter)
        HBox ucus = satir(12, havayoluRozeti(u, 36),
                new VBox(2, lbl(u.ucusKodu, "kalin"), lbl(u.havayolu, "kucuk-soluk")));
        esnekGenislik(ucus, 100, 170);
        VBox rota = esnekGenislik(new VBox(2,
                lbl(sehirKodu(u.kalkisYeri) + "  →  " + sehirKodu(u.varisYeri), "kalin"),
                lbl(sehirAdi(u.kalkisYeri) + " – " + sehirAdi(u.varisYeri), "kucuk-soluk")), 80, 140);
        int yolcuSay = u.yolcular.yolcuSayisi();
        double oran = (double) yolcuSay / YolcuKurallari.KAPASITE;
        VBox dol = genislik(new VBox(6,
                lbl(u.durum == FlightStatus.IPTAL ? "—" : yolcuSay + " / " + YolcuKurallari.KAPASITE + " yolcu", "kucuk"),
                cubuk(u.durum == FlightStatus.IPTAL ? 0 : oran, 104, dolulukTuru(oran))), 116);
        // durum kutusu sabit genislikte: her satir ayni sekilde daralir, sutunlar hizali kalir
        HBox durum = genislik(satir(0, pill(u.durum)), 130);
        durum.setAlignment(Pos.CENTER_RIGHT);
        HBox h = satir(16, saat, ucus, rota, dol, esnek(), durum);
        h.getStyleClass().add("liste-satir");
        return h;
    }

    private static <T extends Region> T esnekGenislik(T r, double min, double tercih) {
        r.setMinWidth(min);
        r.setPrefWidth(tercih);
        r.setMaxWidth(tercih);
        return r;
    }

    private VBox durumDagilimi(UcusNode[] ucuslar) {
        int toplam = ucuslar.length;
        int z = durumSay(ucuslar, FlightStatus.ZAMANINDA);
        int g = durumSay(ucuslar, FlightStatus.GECIKMELI);
        int h = durumSay(ucuslar, FlightStatus.HAVADA);
        int i = durumSay(ucuslar, FlightStatus.INDI);
        int ip = durumSay(ucuslar, FlightStatus.IPTAL);

        Object[][] dilim = {
                {"Zamanında", z, "yesil"}, {"Gecikmeli", g, "amber"}, {"Havada", h, "mavi"},
                {"İndi", i, "gri"}, {"İptal", ip, "kirmizi"}};

        Pane halka = new Pane();
        double r = 74, cx = 90, cy = 90;
        halka.setPrefSize(180, 180);
        halka.setMinSize(180, 180);
        Circle iz = new Circle(cx, cy, r);
        iz.getStyleClass().add("halka-iz");
        halka.getChildren().add(iz);

        if (toplam > 0) {
            double bas = 90;
            for (Object[] d : dilim) {
                int adet = (int) d[1];
                if (adet == 0) continue;
                double uzunluk = (double) adet / toplam * 360.0;
                Arc a = new Arc(cx, cy, r, r, bas - 1.5, -Math.max(1, uzunluk - 3));
                a.setType(ArcType.OPEN);
                a.setFill(null);
                a.setStrokeWidth(20);
                a.setStrokeLineCap(StrokeLineCap.BUTT);
                a.getStyleClass().addAll("halka-dilim", "halka-" + d[2]);
                halka.getChildren().add(a);
                bas -= uzunluk;
            }
        }

        VBox merkez = new VBox(0, lbl(String.valueOf(toplam), "halka-sayi"), lbl("uçuş", "kucuk-soluk"));
        merkez.setAlignment(Pos.CENTER);
        StackPane donut = new StackPane(halka, merkez);
        donut.setMinSize(180, 180);
        donut.setMaxSize(180, 180);

        VBox lejant = new VBox(12);
        for (Object[] d : dilim) {
            Circle c = sinif(new Circle(5), "lejant-" + d[2]);
            int adet = (int) d[1];
            int yuzde = toplam == 0 ? 0 : (int) Math.round((double) adet / toplam * 100);
            Label ad = lbl((String) d[0], "kucuk");
            ad.setMinWidth(Region.USE_PREF_SIZE);
            lejant.getChildren().add(satir(10, c, ad, esnek(),
                    lbl(String.valueOf(adet), "kalin"),
                    genislik(lbl("%" + yuzde, "kucuk-soluk"), 38)));
        }
        buyut(lejant);
        lejant.setAlignment(Pos.CENTER_LEFT);

        HBox govde = satir(18, donut, lejant);
        return kart(kartBaslik("Durum Dağılımı", "Toplam " + toplam + " uçuş"), govde);
    }

    private VBox pistMini(String ad, String durum, String tur, String alt) {
        Region serit = sinif(new Region(), "pist-mini-serit", "serit-" + tur);
        serit.setPrefHeight(4);
        serit.setMinHeight(4);
        // ad ve durum alt alta: 1360 genislikte dort kart yan yana iken ayni satirda "Pist 1" -> "Pis..." oluyordu
        VBox v = new VBox(10, serit, new VBox(6, lbl(ad, "kalin"), pill(durum, tur)), lbl(alt, "kucuk-soluk"));
        v.getStyleClass().add("pist-mini");
        return v;
    }

    private HBox kuyrukMini(int sira, String kod, String tur, String turCss, String alt) {
        StackPane no = sinif(new StackPane(lbl(String.valueOf(sira))), "sira-no", sira == 1 ? "sira-no-ilk" : "sira-no-x");
        HBox h = satir(12, no, new VBox(1, lbl(kod, "kalin"), lbl(alt, "kucuk-soluk")), esnek(), pill(tur, turCss));
        h.getStyleClass().add("kuyruk-mini");
        if (sira == 1) {
            h.getStyleClass().add("kuyruk-mini-ilk");
        }
        return h;
    }
}