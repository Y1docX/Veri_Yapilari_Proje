package airbridge;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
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
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import airbridge.model.UcusNode;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.application.Application;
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

    private final UcusBagliListe ucusListesi = new UcusBagliListe();
    private final UcusHashTable ucusHashTablosu = new UcusHashTable();
    private final PistVeDiziler kule = new PistVeDiziler(4);
    private final PistKuyrugu pistKuyrugu = new PistKuyrugu();
    private final List<String[]> olayGunlugu = new ArrayList<>();

    private Scene sahne;
    private String aktifKullanici = "admin@airbridge.com";
    private String seciliYolcuUcusKodu = null;
    private int aktifSayfa = 0;
    private boolean koyuTema = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        DosyaYoneticisi.dosyalariKontrolEt();
        ucusListesi.dosyadanUcuslariYukle();
        kule.dosyadanYukle(PistVeDiziler.TANIM_DOSYASI);
        hashYenile();

        Parent giris = GirisEkrani.olustur(
                ucusListesiGetir().size(),
                kule.pistSayisi(),
                toplamYolcuSayisi(),
                eposta -> {
                    this.aktifKullanici = eposta;
                    sayfaAc(0);
                });

        sahne = new Scene(giris, 1360, 840);
        String cssYolu = Path.of("src/airbridge/fx/stil.css").toAbsolutePath().toUri().toString();
        sahne.getStylesheets().add(cssYolu);

        stage.setTitle("AirBridge - Uçuş Planlama ve Takip Sistemi");
        stage.setScene(sahne);
        stage.setMinWidth(1180);
        stage.setMinHeight(740);
        stage.show();
    }

    private void hashYenile() {
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            ucusHashTablosu.ekle(g);
            g = g.next;
        }
    }

    private List<UcusNode> ucusListesiGetir() {
        List<UcusNode> liste = new ArrayList<>();
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            liste.add(g);
            g = g.next;
        }
        return liste;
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
                    ucusListesi, ucusHashTablosu, kule,
                    pistKuyrugu.ucakSayisi(),
                    aktifKullanici, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    () -> sayfaAc(1));
            case 2 -> KontrolKulesiEkrani.olustur(
                    kule, pistKuyrugu, ucusListesi, olayGunlugu,
                    aktifKullanici, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    () -> sayfaAc(2));
            case 3 -> YolcuIslemleriEkrani.olustur(
                    ucusListesi, seciliYolcuUcusKodu, pistKuyrugu.ucakSayisi(),
                    aktifKullanici, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap,
                    yeniKod -> {
                        this.seciliYolcuUcusKodu = yeniKod;
                        sayfaAc(3);
                    });
            case 4 -> SorgulamaEkrani.olustur(
                    ucusListesi, ucusHashTablosu, kule,
                    pistKuyrugu.ucakSayisi(),
                    aktifKullanici, koyuTema,
                    this::sayfaAc, this::temaDegistir, this::cikisYap);
            default -> genelBakisEkrani();
        };
        sahne.setRoot(kok);
    }

    private void temaDegistir() {
        this.koyuTema = !this.koyuTema;
        sayfaAc(aktifSayfa);
    }

    private void cikisYap() {
        Parent giris = GirisEkrani.olustur(
                ucusListesiGetir().size(),
                kule.pistSayisi(),
                toplamYolcuSayisi(),
                eposta -> {
                    this.aktifKullanici = eposta;
                    sayfaAc(0);
                });
        sahne.setRoot(giris);
    }

    private Parent genelBakisEkrani() {
        List<UcusNode> ucuslar = ucusListesiGetir();
        int toplam = ucuslar.size();
        int aktif = (int) ucuslar.stream().filter(u -> u.durum != FlightStatus.IPTAL).count();
        int iptal = toplam - aktif;
        int yolcu = toplamYolcuSayisi();
        double ortDoluluk = aktif == 0 ? 0 : (double) yolcu / (aktif * 72);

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
            if (kg.islemTipi != null && kg.islemTipi.toLowerCase().contains("ini")) inisKuyruk++;
            else kalkisKuyruk++;
            kg = kg.next;
        }

        HBox kpiler = new HBox(20,
                buyut(kpi(Ikon.UCAK, "mavi", "Kayıtlı Uçuşlar", String.valueOf(toplam),
                        aktif + " aktif", "iyi", iptal + " iptal")),
                buyut(kpi(Ikon.YOLCU, "yesil", "Toplam Yolcu", String.valueOf(yolcu),
                        "%" + Math.round(ortDoluluk * 100), "iyi", "72 koltuk kapasite bazlı")),
                buyut(kpi(Ikon.KULE, "amber", "Müsait Pist", musaitPist + " / " + toplamPist,
                        bakimdaPist > 0 ? bakimdaPist + " bakımda" : "Dinamik Dizi",
                        bakimdaPist > 0 ? "uyari" : "iyi",
                        doluPist + " dolu · " + bakimdaPist + " bakımda")),
                buyut(kpi(Ikon.SAAT, "mor", "Bekleme Kuyruğu", String.valueOf(kuyrukSayisi),
                        "FIFO", "notr",
                        kuyrukSayisi == 0 ? "Bekleyen uçuş yok" : kalkisKuyruk + " kalkış · " + inisKuyruk + " iniş")));

        // Ucus Ozeti
        VBox liste = new VBox();
        if (ucuslar.isEmpty()) {
            liste.getChildren().add(lbl("Henüz kayıtlı uçuş yok. Uçuş Operasyon sekmesinden ekleyebilirsiniz.", "kucuk-soluk"));
        } else {
            ucuslar.stream()
                    .sorted(Comparator.comparing(u -> u.kalkisSaati == null ? "" : u.kalkisSaati))
                    .limit(5)
                    .forEach(u -> liste.getChildren().add(yaklasanSatir(u)));
        }

        Button tumunuGorBtn = btn("Tümünü gör", Ikon.SAG, "btn-hayalet", "btn-kucuk");
        tumunuGorBtn.setOnAction(e -> sayfaAc(1));
        VBox yaklasan = kart(kartBaslik("Uçuş Özeti", "İlk 5 uçuş (saat sırasıyla)", tumunuGorBtn), liste);
        buyut(yaklasan);

        VBox dagilim = durumDagilimi(ucuslar);
        genislik(dagilim, 390);

        HBox orta = new HBox(20, yaklasan, dagilim);
        dikeyBuyut(orta);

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
                boolean inisMi = gez.islemTipi != null && gez.islemTipi.toLowerCase().contains("ini");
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
                Alert uyari = new Alert(Alert.AlertType.WARNING);
                uyari.setTitle("Müsait Pist Yok");
                uyari.setHeaderText(null);
                uyari.setContentText("Şu anda müsait pist yok. Kontrol Kulesi ekranından bir pisti boşaltabilirsiniz.");
                uyari.showAndWait();
            } else {
                String saat = LocalTime.now().format(SAAT_FMT);
                boolean inisMi = ilk.islemTipi != null && ilk.islemTipi.toLowerCase().contains("ini");
                olayGunlugu.add(0, new String[]{
                        saat,
                        ilk.ucusKodu + " Pist-" + atanan + "'e atandı",
                        ilk.islemTipi + " izni verildi",
                        "mavi",
                        inisMi ? Ikon.INIS : Ikon.KALKIS
                });
                sayfaAc(0);
            }
        });

        VBox kuyrukKart = kart(kartBaslik("Bekleme Kuyruğu", null, pistVerBtn), kuyrukListe);
        kuyrukKart.setSpacing(12);
        genislik(kuyrukKart, 390);

        HBox alt = new HBox(20, pistKart, kuyrukKart);
        VBox icerik = new VBox(16, kpiler, orta, alt);

        Button yeniUcusBtn = btn("Yeni Uçuş", Ikon.ARTI, "btn-ana");
        yeniUcusBtn.setOnAction(e -> sayfaAc(1));

        return kabuk(0, toplam, kuyrukSayisi,
                aktifKullanici, koyuTema, this::sayfaAc, this::temaDegistir, this::cikisYap,
                "Genel Bakış", "Canlı veri yapıları özeti", icerik, yeniUcusBtn);
    }

    private VBox kpi(String ikon, String renk, String ad, String deger, String trend, String trendTur, String alt) {
        StackPane ik = sinif(new StackPane(Ikon.of(ikon, 20)), "kpi-ikon", "kpi-" + renk);
        HBox ust = satir(10, lbl(ad, "kpi-etiket"), esnek(), ik);
        HBox orta = satir(10, lbl(deger, "kpi-deger"), rozet(trend, trendTur));
        VBox v = new VBox(4, ust, orta, lbl(alt, "kpi-alt"));
        v.getStyleClass().addAll("kart", "kpi");
        return v;
    }

    private HBox yaklasanSatir(UcusNode u) {
        VBox saat = genislik(new VBox(1, lbl(u.kalkisSaati, "saat-buyuk"), lbl("→ " + u.varisSaati, "kucuk-soluk")), 64);
        HBox ucus = satir(12, havayoluRozeti(u, 36),
                new VBox(2, lbl(u.ucusKodu, "kalin"), lbl(u.havayolu, "kucuk-soluk")));
        genislik(ucus, 170);
        VBox rota = genislik(new VBox(2,
                lbl(sehirKodu(u.kalkisYeri) + "  →  " + sehirKodu(u.varisYeri), "kalin"),
                lbl(sehirAdi(u.kalkisYeri) + " – " + sehirAdi(u.varisYeri), "kucuk-soluk")), 140);
        int yolcuSay = u.yolcular.yolcuSayisi();
        double oran = yolcuSay / 72.0;
        VBox dol = genislik(new VBox(6,
                lbl(u.durum == FlightStatus.IPTAL ? "—" : yolcuSay + " / 72 yolcu", "kucuk"),
                cubuk(u.durum == FlightStatus.IPTAL ? 0 : oran, 104, dolulukTuru(oran))), 116);
        HBox h = satir(16, saat, ucus, rota, dol, esnek(), pill(u.durum));
        h.getStyleClass().add("liste-satir");
        return h;
    }

    private VBox durumDagilimi(List<UcusNode> ucuslar) {
        int toplam = ucuslar.size();
        int z = (int) ucuslar.stream().filter(u -> u.durum == FlightStatus.ZAMANINDA).count();
        int g = (int) ucuslar.stream().filter(u -> u.durum == FlightStatus.GECIKMELI).count();
        int h = (int) ucuslar.stream().filter(u -> u.durum == FlightStatus.HAVADA).count();
        int i = (int) ucuslar.stream().filter(u -> u.durum == FlightStatus.INDI).count();
        int ip = (int) ucuslar.stream().filter(u -> u.durum == FlightStatus.IPTAL).count();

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
        VBox v = new VBox(10, serit, satir(8, lbl(ad, "kalin"), esnek(), pill(durum, tur)), lbl(alt, "kucuk-soluk"));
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