package tasarim;

import static tasarim.B.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.QuadCurve;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

final class Ekranlar {
    private Ekranlar() {
    }

    // ======================================================================
    // 1) GIRIS
    // ======================================================================
    static Parent giris() {
        // --- sol: marka paneli ---
        StackPane logo = sinif(new StackPane(Ikon.of(Ikon.UCAK, 22, "ikon-beyaz")), "logo", "logo-buyuk");
        HBox marka = satir(12, logo, new VBox(1, lbl("AirBridge", "marka-ad", "marka-ad-buyuk"),
                lbl("Uçuş Planlama ve Takip Sistemi", "marka-alt")));

        Label baslik = lbl("Gökyüzünü tek ekrandan\nyönetin.", "giris-manset");
        Label aciklama = lbl("Uçuşları planlayın, pistleri yönetin ve yolcuları saniyeler içinde bulun.\n"
                + "Bağlı liste, hash tablosu, BST ve kuyruk — hepsi tek bir arayüzde.", "giris-aciklama");

        Pane harita = rotaHaritasi();

        HBox istatistik = satir(40,
                girisIstatistik("8", "bugünkü uçuş"),
                girisIstatistik("4", "aktif pist"),
                girisIstatistik("388", "kayıtlı yolcu"));

        VBox sol = new VBox(28, marka, esnek(), baslik, aciklama, harita, esnek(), istatistik);
        sol.getStyleClass().add("giris-sol");
        sol.setPrefWidth(720);
        HBox.setHgrow(sol, Priority.ALWAYS);

        // --- sag: form ---
        VBox basliklar = new VBox(8, lbl("Tekrar hoş geldiniz", "giris-form-baslik"),
                lbl("Devam etmek için hesabınıza giriş yapın.", "giris-form-alt"));

        HBox eposta = alan(Ikon.POSTA, "ornek@airbridge.com", "operator@airbridge.com", "alan-buyuk", "alan-odak");
        PasswordField sifre = new PasswordField();
        sifre.setText("airbridge2026");
        sifre.setFocusTraversable(false);
        HBox.setHgrow(sifre, Priority.ALWAYS);
        HBox sifreAlan = satir(8, Ikon.of(Ikon.KILIT, 16), sifre, Ikon.of(Ikon.GOZ, 17));
        sifreAlan.getStyleClass().addAll("alan", "alan-buyuk");

        CheckBox hatirla = new CheckBox("Beni hatırla");
        hatirla.setSelected(true);
        hatirla.setFocusTraversable(false);
        HBox secenek = satir(0, hatirla, esnek(), lbl("Şifremi unuttum", "baglanti"));

        Region bos = new Region();
        bos.setMinHeight(4);
        javafx.scene.control.Button giris = btn("Giriş Yap", Ikon.ILERI, "btn-ana", "btn-buyuk");
        giris.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        giris.setMaxWidth(Double.MAX_VALUE);

        HBox yaDa = satir(12, buyut(ayirici()), lbl("ya da", "kart-alt"), buyut(ayirici()));
        javafx.scene.control.Button kayit = btn("Yeni hesap oluştur", Ikon.KISI, "btn-ikincil", "btn-buyuk");
        kayit.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(18, basliklar, bos,
                formAlani("E-posta", eposta),
                formAlani("Şifre", sifreAlan),
                secenek, giris, yaDa, kayit);
        form.setMaxWidth(380);
        form.setPrefWidth(380);

        HBox guvenli = satir(6, lbl("© 2026 AirBridge · Veri Yapıları Projesi", "giris-alt-not"));
        guvenli.setAlignment(Pos.CENTER);
        VBox sag = new VBox(esnek(), form, esnek(), guvenli);
        sag.setAlignment(Pos.CENTER);
        sag.getStyleClass().add("giris-sag");
        sag.setMinWidth(620);
        sag.setPrefWidth(620);

        HBox kok = new HBox(sol, sag);
        kok.getStyleClass().add("giris-kok");
        return kok;
    }

    private static VBox girisIstatistik(String deger, String ad) {
        return new VBox(2, lbl(deger, "giris-ist-deger"), lbl(ad, "giris-ist-ad"));
    }

    // Turkiye uzerinde stilize rota haritasi (sehirler yaklasik konumlarda)
    private static Pane rotaHaritasi() {
        Pane p = new Pane();
        p.setPrefSize(600, 260);
        p.setMinSize(600, 260);
        p.setMaxSize(600, 260);
        p.getStyleClass().add("harita");
        double[][] konum = {
                {28.97, 41.01}, {32.85, 39.93}, {27.14, 38.42}, {30.70, 36.90}, {38.31, 38.35}};
        String[] kod = {"IST", "ESB", "ADB", "AYT", "MLX"};
        double[][] xy = new double[5][];
        for (int i = 0; i < 5; i++) {
            double x = 40 + (konum[i][0] - 26.5) / 12.5 * 500;
            double y = 20 + (41.6 - konum[i][1]) / 5.0 * 220;
            xy[i] = new double[]{x, y};
        }
        int[][] hatlar = {{0, 1}, {2, 0}, {1, 3}, {3, 2}, {4, 0}, {0, 4}};
        for (int[] h : hatlar) {
            if (h[0] == 0 && h[1] == 4) {
                continue;
            }
            double[] a = xy[h[0]];
            double[] b = xy[h[1]];
            double mx = (a[0] + b[0]) / 2;
            double my = (a[1] + b[1]) / 2 - Math.hypot(b[0] - a[0], b[1] - a[1]) * 0.28;
            QuadCurve q = new QuadCurve(a[0], a[1], mx, my, b[0], b[1]);
            q.getStyleClass().add("rota-cizgi");
            q.setFill(null);
            p.getChildren().add(q);
        }
        // bir ucagi MLX -> IST hattinda goster
        double[] a = xy[4];
        double[] b = xy[0];
        double mx = (a[0] + b[0]) / 2;
        double my = (a[1] + b[1]) / 2 - Math.hypot(b[0] - a[0], b[1] - a[1]) * 0.28;
        double t = 0.45;
        double px = (1 - t) * (1 - t) * a[0] + 2 * (1 - t) * t * mx + t * t * b[0];
        double py = (1 - t) * (1 - t) * a[1] + 2 * (1 - t) * t * my + t * t * b[1];
        Region ucak = Ikon.of(Ikon.UCAK, 22, "ikon-beyaz");
        double tx = 2 * (1 - t) * (mx - a[0]) + 2 * t * (b[0] - mx);
        double ty = 2 * (1 - t) * (my - a[1]) + 2 * t * (b[1] - my);
        ucak.setRotate(Math.toDegrees(Math.atan2(ty, tx)) + 90);
        ucak.relocate(px - 11, py - 11);
        p.getChildren().add(ucak);
        Label etiket = lbl("TK2541 · MLX → IST", "harita-ucus");
        etiket.relocate(px - 50, py - 44);
        p.getChildren().add(etiket);

        for (int i = 0; i < 5; i++) {
            Circle hale = sinif(new Circle(xy[i][0], xy[i][1], 11), "sehir-hale");
            Circle nokta = sinif(new Circle(xy[i][0], xy[i][1], 4.5), "sehir-nokta");
            Label l = lbl(kod[i], "sehir-kod");
            l.relocate(xy[i][0] + 10, xy[i][1] + 4);
            p.getChildren().addAll(hale, nokta, l);
        }
        return p;
    }

    // ======================================================================
    // 2) GENEL BAKIS
    // ======================================================================
    static Parent genelBakis() {
        List<Veri.Ucus> u = Veri.UCUSLAR;
        int aktif = (int) u.stream().filter(x -> x.durum() != Veri.Durum.IPTAL).count();
        int yolcu = Veri.toplamYolcu();
        double ortDoluluk = (double) yolcu / (aktif * 72);

        HBox kpiler = new HBox(20,
                buyut(kpi(Ikon.UCAK, "mavi", "Bugünkü Uçuşlar", "8", "+2", "iyi", aktif + " aktif · 1 iptal")),
                buyut(kpi(Ikon.YOLCU, "yesil", "Toplam Yolcu", String.valueOf(yolcu), "+12%", "iyi",
                        "Ortalama doluluk %" + Math.round(ortDoluluk * 100))),
                buyut(kpi(Ikon.KULE, "amber", "Müsait Pist", "2 / 4", "1 bakımda", "uyari", "1 dolu · 1 bakımda")),
                buyut(kpi(Ikon.SAAT, "mor", "Bekleme Kuyruğu", "3", "FIFO", "notr", "2 kalkış · 1 iniş")));

        // Yaklasan kalkislar
        VBox liste = new VBox();
        u.stream().filter(x -> x.kalkis().compareTo("08:15") > 0)
                .sorted(Comparator.comparing(Veri.Ucus::kalkis)).limit(5)
                .forEach(x -> liste.getChildren().add(yaklasanSatir(x)));
        VBox yaklasan = kart(
                kartBaslik("Yaklaşan Kalkışlar", "Şu an 08:15 · sonraki 5 kalkış",
                        btn("Tümünü gör", Ikon.SAG, "btn-hayalet", "btn-kucuk")),
                liste);
        buyut(yaklasan);

        VBox dagilim = durumDagilimi();
        genislik(dagilim, 390);

        HBox orta = new HBox(20, yaklasan, dagilim);
        dikeyBuyut(orta);

        // Pist ozeti
        HBox pistler = new HBox(12,
                buyut(pistMini("Pist 1", "Dolu", "dolu", "TK2026 · kalkış")),
                buyut(pistMini("Pist 2", "Müsait", "musait", "Son: PC1453 07:30")),
                buyut(pistMini("Pist 3", "Bakımda", "bakimda", "16:00'ya kadar")),
                buyut(pistMini("Pist 4", "Müsait", "musait", "Son: TK1907 06:45")));
        VBox pistKart = kart(kartBaslik("Pist Durumu", "4 pist · dinamik dizi",
                btn("Kontrol Kulesi", Ikon.SAG, "btn-hayalet", "btn-kucuk")), pistler);
        buyut(pistKart);

        VBox kuyrukListe = new VBox(6,
                kuyrukMini(1, "AJ3071", "Kalkış", "kalkis", "ESB → AYT · 12:00"),
                kuyrukMini(2, "XQ7720", "İniş", "inis", "AYT → ADB · 14:30"),
                kuyrukMini(3, "TK2541", "Kalkış", "kalkis", "MLX → IST · 18:00"));
        javafx.scene.control.Button ver = btn("Sıradakine Pist Ver", Ikon.KALKIS, "btn-ana", "btn-kucuk");
        VBox kuyrukKart = kart(kartBaslik("Bekleme Kuyruğu", null, ver), kuyrukListe);
        kuyrukKart.setSpacing(12);
        genislik(kuyrukKart, 390);

        HBox alt = new HBox(20, pistKart, kuyrukKart);

        VBox icerik = new VBox(16, kpiler, orta, alt);
        return kabuk(0, "Genel Bakış", "8 Aralık 2026 · operasyon özeti",
                icerik,
                btn("Rapor Al", Ikon.INDIR, "btn-ikincil"),
                btn("Yeni Uçuş", Ikon.ARTI, "btn-ana"));
    }

    private static VBox kpi(String ikon, String renk, String ad, String deger, String trend, String trendTur, String alt) {
        StackPane ik = sinif(new StackPane(Ikon.of(ikon, 20)), "kpi-ikon", "kpi-" + renk);
        HBox ust = satir(10, lbl(ad, "kpi-etiket"), esnek(), ik);
        HBox orta = satir(10, lbl(deger, "kpi-deger"), rozet(trend, trendTur));
        VBox v = new VBox(4, ust, orta, lbl(alt, "kpi-alt"));
        v.getStyleClass().addAll("kart", "kpi");
        return v;
    }

    private static HBox yaklasanSatir(Veri.Ucus u) {
        VBox saat = genislik(new VBox(1, lbl(u.kalkis(), "saat-buyuk"), lbl("→ " + u.varis(), "kucuk-soluk")), 64);
        HBox ucus = satir(12, havayoluRozeti(u, 36),
                new VBox(2, lbl(u.kod(), "kalin"), lbl(u.havayolu(), "kucuk-soluk")));
        genislik(ucus, 170);
        VBox rota = genislik(new VBox(2, lbl(u.kalkisKod() + "  →  " + u.varisKod(), "kalin"),
                lbl(u.sehirler(), "kucuk-soluk")), 140);
        double oran = (double) u.yolcu() / u.kapasite();
        VBox dol = genislik(new VBox(6, lbl(u.durum() == Veri.Durum.IPTAL ? "—" : u.yolcu() + " / " + u.kapasite() + " yolcu", "kucuk"),
                cubuk(u.durum() == Veri.Durum.IPTAL ? 0 : oran, 104, dolulukTuru(oran))), 116);
        HBox h = satir(16, saat, ucus, rota, dol, esnek(), pill(u.durum()));
        h.getStyleClass().add("liste-satir");
        return h;
    }

    private static VBox durumDagilimi() {
        Object[][] dilim = {
                {"Zamanında", 4, "yesil"}, {"Gecikmeli", 1, "amber"}, {"Havada", 1, "mavi"},
                {"İndi", 1, "gri"}, {"İptal", 1, "kirmizi"}};
        Pane halka = new Pane();
        double r = 74;
        double cx = 90;
        double cy = 90;
        halka.setPrefSize(180, 180);
        halka.setMinSize(180, 180);
        Circle iz = new Circle(cx, cy, r);
        iz.getStyleClass().add("halka-iz");
        halka.getChildren().add(iz);
        double bas = 90;
        for (Object[] d : dilim) {
            double uzunluk = (int) d[1] / 8.0 * 360;
            Arc a = new Arc(cx, cy, r, r, bas - 1.5, -(uzunluk - 3));
            a.setType(ArcType.OPEN);
            a.setFill(null);
            a.setStrokeWidth(20);
            a.setStrokeLineCap(StrokeLineCap.BUTT);
            a.getStyleClass().addAll("halka-dilim", "halka-" + d[2]);
            halka.getChildren().add(a);
            bas -= uzunluk;
        }
        VBox merkez = new VBox(0, lbl("8", "halka-sayi"), lbl("uçuş", "kucuk-soluk"));
        merkez.setAlignment(Pos.CENTER);
        StackPane donut = new StackPane(halka, merkez);
        donut.setMinSize(180, 180);
        donut.setMaxSize(180, 180);

        VBox lejant = new VBox(12);
        for (Object[] d : dilim) {
            Circle c = sinif(new Circle(5), "lejant-" + d[2]);
            int adet = (int) d[1];
            Label ad = lbl((String) d[0], "kucuk");
            ad.setMinWidth(Region.USE_PREF_SIZE);
            lejant.getChildren().add(satir(10, c, ad, esnek(),
                    lbl(String.valueOf(adet), "kalin"), genislik(lbl("%" + Math.round(adet / 8.0 * 100), "kucuk-soluk"), 34)));
        }
        buyut(lejant);
        lejant.setAlignment(Pos.CENTER_LEFT);

        HBox govde = satir(18, donut, lejant);
        HBox not = satir(8, Ikon.of(Ikon.YUKARI_TREND, 16, "ikon-yesil"),
                lbl("Zamanında kalkış oranı dünden %6 daha iyi", "kucuk"));
        not.getStyleClass().add("bilgi-serit");
        return kart(kartBaslik("Durum Dağılımı", "Bugünkü 8 uçuş", ikonBtn(Ikon.DAHA, "ikon-btn-kucuk")),
                govde, esnek(), not);
    }

    private static VBox pistMini(String ad, String durum, String tur, String alt) {
        Region serit = sinif(new Region(), "pist-mini-serit", "serit-" + tur);
        serit.setPrefHeight(4);
        serit.setMinHeight(4);
        VBox v = new VBox(10, serit, satir(8, lbl(ad, "kalin"), esnek(), pill(durum, tur)), lbl(alt, "kucuk-soluk"));
        v.getStyleClass().add("pist-mini");
        return v;
    }

    private static HBox kuyrukMini(int sira, String kod, String tur, String turCss, String alt) {
        StackPane no = sinif(new StackPane(lbl(String.valueOf(sira))), "sira-no", sira == 1 ? "sira-no-ilk" : "sira-no-x");
        HBox h = satir(12, no, new VBox(1, lbl(kod, "kalin"), lbl(alt, "kucuk-soluk")), esnek(),
                pill(tur, turCss));
        h.getStyleClass().add("kuyruk-mini");
        if (sira == 1) {
            h.getStyleClass().add("kuyruk-mini-ilk");
        }
        return h;
    }

    // ======================================================================
    // 3) UCUS OPERASYON
    // ======================================================================
    static Parent ucusOperasyon() {
        HBox filtreler = satir(8,
                cip("Tümü", "8", true), cip("Zamanında", "4", false), cip("Gecikmeli", "1", false),
                cip("Havada", "1", false), cip("İndi", "1", false), cip("İptal", "1", false),
                esnek(), genislik(alan(Ikon.FILTRE, "Kod, şehir veya uçak ara", null), 240),
                btn("Excel'e Aktar", Ikon.INDIR, "btn-ikincil"));

        TableView<Veri.Ucus> tablo = new TableView<>(FXCollections.observableArrayList(Veri.UCUSLAR));
        tablo.getStyleClass().add("tablo");
        tablo.setFixedCellSize(64);
        tablo.setFocusTraversable(false);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablo.getColumns().add(B.<Veri.Ucus>kolon("UÇUŞ", 170, u -> satir(12, havayoluRozeti(u, 34),
                new VBox(2, lbl(u.kod(), "kalin"), lbl(u.havayolu(), "kucuk-soluk")))));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("ROTA", 146, u -> new VBox(2,
                lbl(u.kalkisKod() + "  →  " + u.varisKod(), "kalin"), lbl(u.sehirler(), "kucuk-soluk"))));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("UÇAK", 86, u -> lbl(u.ucak(), "mono")));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("SAAT", 128, u -> new VBox(2,
                lbl(u.kalkis() + " – " + u.varis(), "kalin"), lbl(u.tarih(), "kucuk-soluk"))));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("DOLULUK", 116, u -> {
            double oran = (double) u.yolcu() / u.kapasite();
            boolean iptal = u.durum() == Veri.Durum.IPTAL;
            return new VBox(6, lbl(iptal ? "—" : "%" + Math.round(oran * 100) + "  ·  " + u.yolcu() + "/" + u.kapasite(), "kucuk"),
                    cubuk(iptal ? 0 : oran, 84, dolulukTuru(oran)));
        }));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("DURUM", 112, u -> pill(u.durum())));
        tablo.getColumns().add(B.<Veri.Ucus>kolon("", 44, u -> Ikon.of(Ikon.DAHA, 18, "ikon-soluk")));
        tablo.getSelectionModel().select(2);
        dikeyBuyut(tablo);

        HBox secimCubugu = satir(10,
                Ikon.of(Ikon.ONAY, 18, "ikon-mavi"),
                lbl("AJ3071 seçildi", "kalin"), lbl("ESB → AYT · 12:00 · Gecikmeli", "kucuk-soluk"), esnek(),
                btn("Durum Güncelle", Ikon.DUZENLE, "btn-ikincil", "btn-kucuk"),
                btn("Saat Ertele", Ikon.SAAT, "btn-ikincil", "btn-kucuk"),
                btn("Sil", Ikon.SIL, "btn-tehlike", "btn-kucuk"));
        secimCubugu.getStyleClass().add("secim-cubugu");

        HBox sayfalama = satir(8, lbl("8 uçuştan 1–8 arası gösteriliyor", "kucuk-soluk"), esnek(),
                ikonBtn(Ikon.SOL, "ikon-btn-kucuk"), sinif(new StackPane(lbl("1")), "sayfa-no"),
                ikonBtn(Ikon.SAG, "ikon-btn-kucuk"));
        sayfalama.getStyleClass().add("tablo-alt");

        VBox tabloKart = new VBox(secimCubugu, tablo, sayfalama);
        tabloKart.getStyleClass().addAll("kart", "kart-bosluksuz");
        buyut(tabloKart);

        // Sag cekmece: yeni ucus formu
        HBox kodSatiri = new HBox(12,
                buyut(formAlani("Uçuş Kodu", alan(Ikon.DIYEZ, "TK1234", "TK2026", "alan-hata"),
                        "Bu kod zaten kayıtlı", true)),
                buyut(formAlani("Uçak", secim("TC-LAE"))));
        Region degistir = ikonBtn(Ikon.DEGISTIR, "ikon-btn-kucuk");
        VBox kalkisAlan = buyut(formAlani("Kalkış", secim("IST – İstanbul")));
        VBox varisAlan = buyut(formAlani("Varış", secim("AYT – Antalya")));
        HBox rotaSatiri = new HBox(8, kalkisAlan, degistir, varisAlan);
        rotaSatiri.setAlignment(Pos.BOTTOM_LEFT);
        HBox saatSatiri = new HBox(12,
                buyut(formAlani("Kalkış Saati", alan(Ikon.SAAT, "SS:DD", "16:45"))),
                buyut(formAlani("Varış Saati", alan(Ikon.SAAT, "SS:DD", "18:05"))));
        HBox sure = satir(6, Ikon.of(Ikon.BILGI, 14, "ikon-soluk"), lbl("Uçuş süresi: 1 sa 20 dk", "alan-ipucu"));

        HBox bilgi = satir(10, Ikon.of(Ikon.AGAC, 16, "ikon-mavi"),
                lbl("Kayıt; bağlı listeye, hash tablosuna ve\nkalkış saatine göre BST'ye eklenir.", "kucuk"));
        bilgi.getStyleClass().add("bilgi-kutu");

        javafx.scene.control.Button kaydet = btn("Uçuşu Kaydet", Ikon.ONAY, "btn-ana");
        buyut(kaydet);
        HBox altButon = new HBox(10, btn("Vazgeç", null, "btn-ikincil"), kaydet);

        VBox cekmece = kart(
                kartBaslik("Yeni Uçuş", "Bilgileri doldurup kaydedin", ikonBtn(Ikon.KAPAT, "ikon-btn-kucuk")),
                ayirici(),
                formAlani("Havayolu", secim("Türk Hava Yolları")),
                kodSatiri,
                rotaSatiri,
                formAlani("Tarih", tarih(LocalDate.of(2026, 12, 8))),
                new VBox(6, saatSatiri, sure),
                bilgi,
                esnek(),
                altButon);
        cekmece.setSpacing(14);
        genislik(cekmece, 360);

        HBox govde = new HBox(20, tabloKart, cekmece);
        dikeyBuyut(govde);
        VBox icerik = new VBox(16, filtreler, govde);
        return kabuk(1, "Uçuş Operasyon", "Uçuş ekle, güncelle, ertele veya sil",
                icerik, btn("Yeni Uçuş", Ikon.ARTI, "btn-ana"));
    }

    // ======================================================================
    // 4) KONTROL KULESI
    // ======================================================================
    static Parent kontrolKulesi() {
        HBox pistler = new HBox(16,
                buyut(pistKarti(1, "05", "23", "Dolu", "dolu", "Atanan uçuş", "TK2026 · IST → ESB",
                        btn("Pisti Boşalt", Ikon.ONAY, "btn-ikincil", "btn-kucuk"))),
                buyut(pistKarti(2, "06", "24", "Müsait", "musait", "Son kullanım", "PC1453 · 07:30",
                        btn("Bakıma Al", Ikon.ANAHTAR, "btn-ikincil", "btn-kucuk"))),
                buyut(pistKarti(3, "16", "34", "Bakımda", "bakimda", "Tahmini bitiş", "Bugün 16:00",
                        btn("Müsait Yap", Ikon.ONAY, "btn-ikincil", "btn-kucuk"))),
                buyut(pistKarti(4, "17", "35", "Müsait", "musait", "Son kullanım", "TK1907 · 06:45",
                        btn("Bakıma Al", Ikon.ANAHTAR, "btn-ikincil", "btn-kucuk"))));

        // Kuyruk gorsellestirme
        HBox dugumler = satir(10,
                kuyrukDugum(1, "AJ3071", "Kalkış", "kalkis", "ESB → AYT", "12:00", true),
                Ikon.of(Ikon.ILERI, 18, "ikon-soluk"),
                kuyrukDugum(2, "XQ7720", "İniş", "inis", "AYT → ADB", "14:30", false),
                Ikon.of(Ikon.ILERI, 18, "ikon-soluk"),
                kuyrukDugum(3, "TK2541", "Kalkış", "kalkis", "MLX → IST", "18:00", false),
                Ikon.of(Ikon.ILERI, 18, "ikon-soluk"),
                bosDugum());

        HBox cta = satir(14,
                sinif(new StackPane(Ikon.of(Ikon.KALKIS, 22, "ikon-beyaz")), "cta-ikon"),
                new VBox(3, lbl("Sıradaki: AJ3071 · Kalkış", "kalin", "cta-baslik"),
                        lbl("İlk müsait pist: Pist 2  ·  kuyrukta 3 uçuş", "kucuk-soluk")),
                esnek(),
                btn("Sıradakine Pist Ver", Ikon.ILERI, "btn-ana"));
        cta.getStyleClass().add("cta-kutu");

        HBox ekle = satir(10, lbl("Kuyruğa ekle", "alan-etiket"),
                buyut(secim("AJ1188 · IST → ADB · 23:15")),
                segment(0, new String[]{"Kalkış", "İniş"}, new String[]{Ikon.KALKIS, Ikon.INIS}),
                btn("Ekle", Ikon.ARTI, "btn-ikincil"));

        VBox kuyrukKart = kart(
                kartBaslik("Bekleme Kuyruğu", "İlk gelen ilk hizmet alır (FIFO) · baş → son",
                        pill("3 uçuş bekliyor", "havada")),
                dugumler, cta, ekle);
        kuyrukKart.setSpacing(12);

        VBox gunluk = new VBox();
        Object[][] olay = {
                {"08:12", "TK2026 Pist 1'e atandı", "Kalkış izni · 08:30", "mavi", Ikon.KALKIS},
                {"07:58", "Pist 3 bakıma alındı", "Tahmini bitiş 16:00", "amber", Ikon.ANAHTAR},
                {"07:46", "TK2541 kuyruğa eklendi", "Kalkış · 3. sırada", "gri", Ikon.ARTI},
                {"07:41", "XQ7720 kuyruğa eklendi", "İniş · 2. sırada", "gri", Ikon.ARTI},
                {"07:35", "AJ3071 rötar bildirdi", "11:00 → 12:00 ertelendi", "kirmizi", Ikon.SAAT},
                {"07:30", "PC1453 Pist 2'den kalktı", "Pist müsait yapıldı", "yesil", Ikon.KALKIS},
                {"06:45", "TK1907 Pist 4'e indi", "Pist müsait yapıldı", "yesil", Ikon.INIS}};
        for (Object[] o : olay) {
            StackPane ik = sinif(new StackPane(Ikon.of((String) o[4], 14)), "olay-ikon", "olay-" + o[3]);
            HBox s = satir(12, genislik(lbl((String) o[0], "mono", "kucuk-soluk"), 42), ik,
                    new VBox(1, lbl((String) o[1], "kucuk", "kalin"), lbl((String) o[2], "kucuk-soluk")));
            s.getStyleClass().add("olay-satir");
            gunluk.getChildren().add(s);
        }
        VBox gunlukKart = kart(kartBaslik("İşlem Günlüğü", "Bugün", btn("Tümü", Ikon.SAG, "btn-hayalet", "btn-kucuk")),
                gunluk);
        gunlukKart.setSpacing(8);
        genislik(gunlukKart, 390);

        VBox solSutun = new VBox(20, kuyrukKart, pistCizelgesi());
        buyut(solSutun);
        HBox alt = new HBox(20, solSutun, gunlukKart);
        dikeyBuyut(alt);
        VBox icerik = new VBox(20, pistler, alt);
        return kabuk(2, "Kontrol Kulesi", "2 müsait · 1 dolu · 1 bakımda · kuyrukta 3 uçuş",
                icerik,
                btn("Pist Sil", Ikon.SIL, "btn-ikincil"),
                btn("Pist Ekle", Ikon.ARTI, "btn-ana"));
    }

    // Pistlerin gun icindeki kullanimi (Gantt benzeri)
    private static VBox pistCizelgesi() {
        double sol = 56;
        double w = 606;
        double satirH = 22;
        double ust = 18;
        double yuk = ust + 4 * satirH + 18;
        Pane p = new Pane();
        p.setMinSize(sol + w + 8, yuk);
        p.setPrefSize(sol + w + 8, yuk);
        p.setMaxSize(sol + w + 8, yuk);
        for (int s = 6; s <= 24; s += 3) {
            double x = sol + (s - 5) / 19.0 * w;
            Line l = new Line(x, ust - 2, x, ust + 4 * satirH);
            l.getStyleClass().add("cizelge-izgara");
            Label t = lbl(String.format("%02d:00", s), "cizelge-saat");
            t.relocate(x - 16, ust + 4 * satirH + 3);
            p.getChildren().addAll(l, t);
        }
        Object[][] bloklar = {
                {0, 8.2, 8.75, "aktif", "TK2026"}, {0, 11.95, 12.35, "plan", "AJ3071"}, {0, 17.95, 18.35, "plan", "TK2541"},
                {1, 7.3, 7.65, "tamam", "PC1453"}, {1, 14.3, 14.7, "inis", "XQ7720"},
                {2, 7.97, 16.0, "bakim", "Bakım · 16:00'ya kadar"},
                {3, 6.5, 6.85, "tamam", "TK1907"}, {3, 23.05, 23.45, "plan", "AJ1188"}};
        for (int i = 0; i < 4; i++) {
            double y = ust + i * satirH;
            Label ad = lbl("Pist " + (i + 1), "kucuk", "kalin");
            ad.relocate(0, y + 2);
            Region iz = sinif(new Region(), "cizelge-iz");
            iz.setPrefSize(w, 18);
            iz.relocate(sol, y + 1);
            p.getChildren().addAll(ad, iz);
        }
        for (Object[] b : bloklar) {
            int pist = (int) b[0];
            double x1 = sol + ((double) b[1] - 5) / 19.0 * w;
            double x2 = sol + ((double) b[2] - 5) / 19.0 * w;
            double y = ust + pist * satirH + 3;
            Region r = sinif(new Region(), "cizelge-blok", "cizelge-" + b[3]);
            r.setPrefSize(x2 - x1, 14);
            r.relocate(x1, y);
            p.getChildren().add(r);
            Label k = lbl((String) b[4], "cizelge-kod", b[3].equals("bakim") ? "cizelge-kod-ic" : "cizelge-kod-dis");
            if (b[4].equals("PC1453")) {
                // "simdi" cizgisinin ustune binmesin diye blogun soluna yaz
                k.setPrefWidth(56);
                k.setAlignment(Pos.CENTER_RIGHT);
                k.relocate(x1 - 60, y - 1);
            } else {
                k.relocate(b[3].equals("bakim") ? x1 + 8 : x2 + 4, y - 1);
            }
            p.getChildren().add(k);
        }
        double xs = sol + (8.25 - 5) / 19.0 * w;
        Line simdi = new Line(xs, ust - 2, xs, ust + 4 * satirH);
        simdi.getStyleClass().add("cizelge-simdi");
        Label sy = lbl("ŞİMDİ 08:15", "cizelge-simdi-yazi");
        sy.relocate(xs - 32, -2);
        p.getChildren().addAll(simdi, sy);

        HBox lejant = satir(12, cizelgeLejant("tamam", "Tamamlandı"), cizelgeLejant("aktif", "Aktif"),
                cizelgeLejant("plan", "Planlı"), cizelgeLejant("inis", "İniş"), cizelgeLejant("bakim", "Bakım"));
        VBox v = kart(kartBaslik("Pist Zaman Çizelgesi", "Bugün 05:00 – 24:00", lejant), p);
        v.setSpacing(8);
        dikeyBuyut(v);
        return v;
    }

    private static HBox cizelgeLejant(String tur, String ad) {
        Region r = sinif(new Region(), "cizelge-blok", "cizelge-" + tur);
        r.setMinSize(16, 9);
        r.setPrefSize(16, 9);
        r.setMaxSize(16, 9);
        return satir(5, r, lbl(ad, "kucuk-soluk"));
    }

    private static VBox pistKarti(int no, String sol, String sag, String durum, String tur,
                                  String bilgiAd, String bilgi, Node aksiyon) {
        HBox ust = satir(8, lbl("PİST " + no, "pist-ad"), esnek(), pill(durum, tur));

        StackPane serit = new StackPane();
        serit.getStyleClass().addAll("pist-serit", "pist-serit-" + tur);
        serit.setMinHeight(64);
        serit.setPrefHeight(64);
        Line orta = new Line(0, 0, 150, 0);
        orta.getStyleClass().add("pist-orta");
        orta.getStrokeDashArray().addAll(12.0, 9.0);
        serit.getChildren().add(orta);
        VBox solEsik = esik();
        VBox sagEsik = esik();
        StackPane.setAlignment(solEsik, Pos.CENTER_LEFT);
        StackPane.setAlignment(sagEsik, Pos.CENTER_RIGHT);
        StackPane.setMargin(solEsik, new Insets(0, 0, 0, 10));
        StackPane.setMargin(sagEsik, new Insets(0, 10, 0, 0));
        Label solNo = lbl(sol, "pist-no");
        Label sagNo = lbl(sag, "pist-no");
        StackPane.setAlignment(solNo, Pos.CENTER_LEFT);
        StackPane.setAlignment(sagNo, Pos.CENTER_RIGHT);
        StackPane.setMargin(solNo, new Insets(0, 0, 0, 30));
        StackPane.setMargin(sagNo, new Insets(0, 30, 0, 0));
        serit.getChildren().addAll(solEsik, sagEsik, solNo, sagNo);
        if (tur.equals("dolu")) {
            Region ucak = Ikon.of(Ikon.UCAK, 30, "ikon-beyaz");
            ucak.setRotate(90);
            serit.getChildren().add(ucak);
            Label kod = lbl("TK2026", "pist-ucus");
            StackPane.setAlignment(kod, Pos.TOP_CENTER);
            StackPane.setMargin(kod, new Insets(5, 0, 0, 0));
            serit.getChildren().add(kod);
        }
        if (tur.equals("bakimda")) {
            HBox uyari = satir(6, Ikon.of(Ikon.ANAHTAR, 14, "ikon-amber"), lbl("BAKIM", "pist-bakim-yazi"));
            uyari.getStyleClass().add("pist-bakim-etiket");
            uyari.setMaxWidth(Region.USE_PREF_SIZE);
            uyari.setMaxHeight(Region.USE_PREF_SIZE);
            serit.getChildren().add(uyari);
        }
        // ortadaki kesikli cizgi seridin genisligine uysun
        serit.widthProperty().addListener((o, a, b) -> orta.setEndX(Math.max(10, b.doubleValue() - 130)));

        VBox bilgiKutu = new VBox(2, lbl(bilgiAd, "kucuk-soluk"), lbl(bilgi, "kalin", "kucuk"));
        HBox alt = satir(8, bilgiKutu, esnek(), aksiyon);
        VBox v = kart(ust, serit, alt);
        v.setSpacing(12);
        return v;
    }

    private static VBox esik() {
        VBox v = new VBox(3);
        v.setAlignment(Pos.CENTER);
        v.setMaxWidth(Region.USE_PREF_SIZE);
        v.setMaxHeight(Region.USE_PREF_SIZE);
        for (int i = 0; i < 6; i++) {
            Rectangle r = new Rectangle(12, 3);
            r.getStyleClass().add("pist-esik");
            v.getChildren().add(r);
        }
        return v;
    }

    private static VBox kuyrukDugum(int sira, String kod, String tur, String turCss, String rota, String saat, boolean bas) {
        HBox ust = satir(6, lbl(bas ? "BAŞ" : sira + ". SIRA", "dugum-etiket"), esnek(), pill(tur, turCss));
        VBox v = new VBox(8, ust, lbl(kod, "dugum-kod"), lbl(rota + "  ·  " + saat, "kucuk-soluk"));
        v.getStyleClass().add("kuyruk-dugum");
        if (bas) {
            v.getStyleClass().add("kuyruk-bas");
        }
        HBox.setHgrow(v, Priority.ALWAYS);
        v.setMaxWidth(Double.MAX_VALUE);
        return v;
    }

    private static VBox bosDugum() {
        VBox v = new VBox(4, Ikon.of(Ikon.ARTI, 18, "ikon-soluk"), lbl("SON", "dugum-etiket"));
        v.setAlignment(Pos.CENTER);
        v.getStyleClass().add("kuyruk-bos");
        genislik(v, 72);
        return v;
    }

    // ======================================================================
    // 5) YOLCU ISLEMLERI
    // ======================================================================
    static Parent yolcuIslemleri() {
        Veri.Ucus u = Veri.ucus("TK2026");

        // Ucus karti
        javafx.scene.control.ComboBox<String> ucusSec = secim("TK2026  ·  İstanbul → Ankara  ·  08:30");
        ucusSec.getStyleClass().add("combo-buyuk");
        genislik(ucusSec, 360);
        HBox ust1 = satir(12, ucusSec, esnek(),
                lbl("TC-JRO · 08.12.2026", "kucuk-soluk"), pill(u.durum()));

        VBox kalkis = new VBox(0, lbl("IST", "havalimani"), lbl("İstanbul · 08:30", "kucuk-soluk"));
        VBox varis = new VBox(0, lbl("ESB", "havalimani"), lbl("Ankara · 09:35", "kucuk-soluk"));
        varis.setAlignment(Pos.TOP_RIGHT);
        Line cizgi = new Line(0, 0, 170, 0);
        cizgi.getStyleClass().add("rota-yatay");
        cizgi.getStrokeDashArray().addAll(4.0, 5.0);
        Region ucak = Ikon.of(Ikon.UCAK, 20, "ikon-mavi");
        ucak.setRotate(90);
        StackPane yol = new StackPane(cizgi, sinif(new StackPane(ucak), "rota-ucak"));
        VBox yolKutu = new VBox(2, yol, lbl("1 sa 05 dk · direkt", "kucuk-soluk"));
        yolKutu.setAlignment(Pos.CENTER);
        buyut(yolKutu);
        double oran = 41 / 72.0;
        VBox dol = new VBox(8, satir(6, lbl("Doluluk", "kucuk-soluk"), esnek(), lbl("41 / 72  ·  %57", "kalin", "kucuk")),
                cubuk(oran, 190, "normal"), lbl("31 koltuk boş", "kucuk-soluk"));
        genislik(dol, 190);
        Region dik = sinif(new Region(), "dikey-ayirici-uzun");
        HBox rota = satir(20, kalkis, yolKutu, varis, dik, dol);
        VBox ucusKart = kart(ust1, rota);
        ucusKart.setSpacing(14);

        // Yolcu tablosu
        TableView<Veri.Yolcu> tablo = new TableView<>(FXCollections.observableArrayList(Veri.YOLCULAR.subList(0, 8)));
        tablo.getStyleClass().add("tablo");
        tablo.setFixedCellSize(47);
        tablo.setFocusTraversable(false);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablo.getColumns().add(B.<Veri.Yolcu>kolon("YOLCU", 210, y -> {
            HBox h = satir(12, avatar(y.basHarfler(), "av-" + avatarRenk(y.ad()), 30), lbl(y.ad(), "kalin"));
            if (y.ad().equals("Selin Aydın")) {
                h.getChildren().add(rozet("Yeni", "iyi"));
            }
            return h;
        }));
        tablo.getColumns().add(B.<Veri.Yolcu>kolon("TC / PASAPORT", 140, y -> lbl(y.maskeliTc(), "mono")));
        tablo.getColumns().add(B.<Veri.Yolcu>kolon("BİLET NO", 120, y -> lbl(y.bilet(), "mono")));
        tablo.getColumns().add(B.<Veri.Yolcu>kolon("KOLTUK", 84, y -> lbl(y.koltuk(), "koltuk-cip")));
        tablo.getColumns().add(B.<Veri.Yolcu>kolon("", 110, y -> satir(6, esnek(),
                ikonBtn(Ikon.QR, "ikon-btn-kucuk"), ikonBtn(Ikon.SIL, "ikon-btn-kucuk", "ikon-btn-tehlike"))));
        tablo.getSelectionModel().select(2);
        dikeyBuyut(tablo);

        HBox tabloUst = satir(12, new VBox(2, lbl("Yolcu Listesi", "kart-baslik"), lbl("Bağlı listede 41 yolcu", "kart-alt")),
                esnek(), genislik(alan(Ikon.ARA, "TC, bilet no veya isim", null), 240),
                btn("Excel", Ikon.INDIR, "btn-ikincil", "btn-kucuk"));
        tabloUst.getStyleClass().add("tablo-ust");
        HBox sayfalama = satir(8, lbl("41 yolcudan 1–8 arası gösteriliyor", "kucuk-soluk"), esnek(),
                ikonBtn(Ikon.SOL, "ikon-btn-kucuk"), sinif(new StackPane(lbl("1")), "sayfa-no"),
                lbl("2", "sayfa-diger"), lbl("…", "sayfa-diger"), lbl("6", "sayfa-diger"),
                ikonBtn(Ikon.SAG, "ikon-btn-kucuk"));
        sayfalama.getStyleClass().add("tablo-alt");
        VBox tabloKart = new VBox(tabloUst, tablo, sayfalama);
        tabloKart.getStyleClass().addAll("kart", "kart-bosluksuz");
        dikeyBuyut(tabloKart);

        VBox solSutun = new VBox(20, ucusKart, tabloKart);
        buyut(solSutun);

        // Sag sutun: koltuk haritasi + form
        VBox koltukKart = koltukHaritasi();

        HBox koltukSecim = satir(8, lbl("6B", "koltuk-cip", "koltuk-cip-secili"), esnek(), lbl("Değiştir", "baglanti"));
        koltukSecim.getStyleClass().add("alan");
        javafx.scene.control.Button kaydet = btn("Yolcuyu Kaydet", Ikon.ONAY, "btn-ana");
        kaydet.setMaxWidth(Double.MAX_VALUE);
        VBox form = kart(
                kartBaslik("Yolcu Ekle", "TK2026 uçuşuna yeni kayıt"),
                formAlani("Ad Soyad", alan(Ikon.KISI, "Ad Soyad", "Kerem Aksoy", "alan-odak")),
                formAlani("TC / Pasaport No", alan(Ikon.KILIT, "11 haneli TC veya pasaport", "32145698710"),
                        "Biletlerde yalnızca son 4 hane gösterilir", false),
                new HBox(12, buyut(formAlani("Bilet No", alan(Ikon.DIYEZ, "", "TK-48223"))),
                        genislik(formAlani("Koltuk", koltukSecim), 130)),
                kuralKutusu(),
                esnek(),
                kaydet);
        form.setSpacing(14);
        dikeyBuyut(form);

        VBox sagSutun = new VBox(20, koltukKart, form);
        genislik(sagSutun, 400);

        HBox govde = new HBox(20, solSutun, sagSutun);
        return kabuk(3, "Yolcu İşlemleri", "Uçuş seçin, yolcu ekleyin, arayın veya bilet oluşturun",
                govde, btn("Bilet Oluştur", Ikon.QR, "btn-ana"));
    }

    private static HBox kuralKutusu() {
        HBox h = satir(10, Ikon.of(Ikon.BILGI, 16, "ikon-mavi"),
                lbl("Aynı uçuşta bir koltuk ya da TC/bilet no ikinci kez\nkullanılamaz; ';' içeren alanlar reddedilir.", "kucuk"));
        h.getStyleClass().add("bilgi-kutu");
        return h;
    }

    private static VBox metaKutu(String ad, String deger) {
        return new VBox(4, lbl(ad, "kucuk-soluk"), lbl(deger, "kalin", "kucuk"));
    }

    private static VBox koltukHaritasi() {
        Set<String> dolu = new HashSet<>();
        Veri.YOLCULAR.forEach(y -> dolu.add(y.koltuk()));
        Random r = new Random(7);
        String harfler = "ABCDEF";
        while (dolu.size() < 41) {
            String k = (1 + r.nextInt(12)) + "" + harfler.charAt(r.nextInt(6));
            if (!k.equals("6B")) {
                dolu.add(k);
            }
        }
        GridPane g = new GridPane();
        g.setHgap(4);
        g.setVgap(4);
        String[] sira = {"F", "E", "D", "", "C", "B", "A"};
        for (int sut = 1; sut <= 12; sut++) {
            Label n = lbl(String.valueOf(sut), "koltuk-sira");
            n.setMinWidth(20);
            n.setAlignment(Pos.CENTER);
            g.add(n, sut, 0);
        }
        for (int s = 0; s < sira.length; s++) {
            if (sira[s].isEmpty()) {
                Region koridor = new Region();
                koridor.setMinHeight(8);
                g.add(koridor, 0, s + 1);
                continue;
            }
            Label h = lbl(sira[s], "koltuk-sira");
            h.setMinWidth(14);
            g.add(h, 0, s + 1);
            for (int sut = 1; sut <= 12; sut++) {
                String kod = sut + sira[s];
                String tur = kod.equals("6B") ? "koltuk-secili" : kod.equals("2C") ? "koltuk-vurgu"
                        : dolu.contains(kod) ? "koltuk-dolu" : "koltuk-bos";
                Region k = sinif(new Region(), "koltuk", tur);
                k.setMinSize(20, 18);
                k.setPrefSize(20, 18);
                g.add(k, sut, s + 1);
            }
        }
        StackPane govde = new StackPane(g);
        govde.getStyleClass().add("govde");
        govde.setMaxWidth(Region.USE_PREF_SIZE);

        HBox lejant = satir(14,
                lejantKoltuk("koltuk-bos", "Boş"), lejantKoltuk("koltuk-dolu", "Dolu"),
                lejantKoltuk("koltuk-vurgu", "Seçili yolcu"), lejantKoltuk("koltuk-secili", "Yeni"));
        VBox v = kart(kartBaslik("Koltuk Haritası", "41 dolu · 31 boş · burun solda"), govde, lejant);
        v.setSpacing(12);
        return v;
    }

    private static HBox lejantKoltuk(String tur, String ad) {
        Region k = sinif(new Region(), "koltuk", tur);
        k.setMinSize(14, 12);
        k.setPrefSize(14, 12);
        k.setMaxSize(14, 12);
        return satir(6, k, lbl(ad, "kucuk-soluk"));
    }

    // ======================================================================
    // 6) SORGULAMA & SIRALAMA
    // ======================================================================
    static Parent sorgulama() {
        VBox hash = hashKarti();
        genislik(hash, 440);
        VBox bst = bstKarti();
        buyut(bst);
        HBox ust = new HBox(20, hash, bst);
        dikeyBuyut(ust);

        VBox rota = rotaKarti();
        VBox icerik = new VBox(20, ust, rota);
        return kabuk(4, "Sorgulama & Sıralama", "Hash tablosu, ikili arama ağacı ve rota filtresi",
                icerik, btn("Tüm Uçuşlar", Ikon.SIRALA, "btn-ikincil"));
    }

    private static int hashHesapla(String kod, int kova) {
        int toplam = 0;
        for (int i = 0; i < kod.length(); i++) {
            toplam = (toplam * 31 + kod.charAt(i)) % kova;
        }
        return toplam;
    }

    private static VBox hashKarti() {
        int kovaSayisi = 16;
        List<List<String>> kovalar = new ArrayList<>();
        for (int i = 0; i < kovaSayisi; i++) {
            kovalar.add(new ArrayList<>());
        }
        for (Veri.Ucus u : Veri.UCUSLAR) {
            kovalar.get(hashHesapla(u.kod(), kovaSayisi)).add(0, u.kod());
        }
        String aranan = "AJ3071";
        int hedef = hashHesapla(aranan, kovaSayisi);

        HBox arama = satir(10, buyut(alan(Ikon.DIYEZ, "Uçuş kodu", aranan, "alan-odak")), btn("Ara", Ikon.ARA, "btn-ana"));

        Veri.Ucus u = Veri.ucus(aranan);
        HBox sonuc = satir(12, havayoluRozeti(u, 36),
                new VBox(2, lbl(u.kod() + "  ·  " + u.kalkisKod() + " → " + u.varisKod(), "kalin"),
                        lbl(u.havayolu() + " · " + u.kalkis() + " – " + u.varis() + " · " + u.ucak(), "kucuk-soluk")),
                esnek(), pill(u.durum()));
        sonuc.getStyleClass().add("sonuc-kutu");

        HBox hesap = satir(8, Ikon.of(Ikon.BILGI, 14, "ikon-mavi"),
                lbl("hash(\"" + aranan + "\") % " + kovaSayisi + " = " + hedef + "  ·  1 karşılaştırma", "mono", "kucuk"));

        GridPane kovaIzgara = new GridPane();
        kovaIzgara.setHgap(10);
        kovaIzgara.setVgap(3);
        for (int i = 0; i < kovaSayisi; i++) {
            HBox satirK = satir(6, lbl(String.format("%02d", i), "kova-no", i == hedef ? "kova-no-hedef" : "kova-no-x"));
            if (kovalar.get(i).isEmpty()) {
                satirK.getChildren().add(lbl("∅", "kova-bos"));
            } else {
                boolean ilk = true;
                for (String kod : kovalar.get(i)) {
                    if (!ilk) {
                        satirK.getChildren().add(lbl("→", "kova-ok"));
                    }
                    satirK.getChildren().add(lbl(kod, "kova-dugum", kod.equals(aranan) ? "kova-dugum-hedef" : "kova-dugum-x"));
                    ilk = false;
                }
            }
            satirK.getStyleClass().add("kova-satir");
            if (i == hedef) {
                satirK.getStyleClass().add("kova-satir-hedef");
            }
            kovaIzgara.add(satirK, i / 8, i % 8);
        }
        javafx.scene.layout.ColumnConstraints c1 = new javafx.scene.layout.ColumnConstraints();
        c1.setPercentWidth(50);
        javafx.scene.layout.ColumnConstraints c2 = new javafx.scene.layout.ColumnConstraints();
        c2.setPercentWidth(50);
        kovaIzgara.getColumnConstraints().addAll(c1, c2);

        HBox istat = satir(16, lbl("16 kova", "kucuk-soluk"), lbl("8 kayıt", "kucuk-soluk"),
                lbl("doluluk 0.50 / 0.75", "kucuk-soluk"), esnek(), rozet("Ortalama O(1)", "iyi"));
        VBox v = kart(kartBaslik("Hash Tablosu ile Arama", "Ayrı zincirleme · uçuş koduna göre"),
                arama, sonuc, hesap, kovaIzgara, esnek(), istat);
        v.setSpacing(10);
        return v;
    }

    private static final class Dugum {
        final Veri.Ucus ucus;
        Dugum sol;
        Dugum sag;
        int derinlik;
        int sira;

        Dugum(Veri.Ucus u) {
            ucus = u;
        }
    }

    private static VBox bstKarti() {
        Dugum kok = null;
        List<Dugum> hepsi = new ArrayList<>();
        for (Veri.Ucus u : Veri.UCUSLAR) {
            Dugum d = new Dugum(u);
            hepsi.add(d);
            if (kok == null) {
                kok = d;
                continue;
            }
            Dugum g = kok;
            int der = 1;
            while (true) {
                if (u.kalkis().compareTo(g.ucus.kalkis()) < 0) {
                    if (g.sol == null) {
                        g.sol = d;
                        break;
                    }
                    g = g.sol;
                } else {
                    if (g.sag == null) {
                        g.sag = d;
                        break;
                    }
                    g = g.sag;
                }
                der++;
            }
            d.derinlik = der;
        }
        List<Dugum> sirali = new ArrayList<>();
        inorder(kok, sirali);
        for (int i = 0; i < sirali.size(); i++) {
            sirali.get(i).sira = i;
        }
        int yukseklik = hepsi.stream().mapToInt(d -> d.derinlik).max().orElse(0) + 1;

        double gen = 560;
        double nodeW = 62;
        double nodeH = 40;
        double dx = (gen - nodeW) / (sirali.size() - 1);
        double dy = 46;
        Pane agac = new Pane();
        agac.setPrefSize(gen, (yukseklik - 1) * dy + nodeH + 4);
        agac.setMinSize(gen, (yukseklik - 1) * dy + nodeH + 4);
        agac.setMaxSize(gen, (yukseklik - 1) * dy + nodeH + 4);
        Group kenarlar = new Group();
        Group dugumler = new Group();
        for (Dugum d : hepsi) {
            double x = d.sira * dx;
            double y = d.derinlik * dy;
            for (Dugum c : new Dugum[]{d.sol, d.sag}) {
                if (c != null) {
                    Line l = new Line(x + nodeW / 2, y + nodeH / 2, c.sira * dx + nodeW / 2, c.derinlik * dy + nodeH / 2);
                    l.getStyleClass().add("agac-kenar");
                    kenarlar.getChildren().add(l);
                }
            }
            VBox n = new VBox(0, lbl(d.ucus.kalkis(), "agac-saat"), lbl(d.ucus.kod(), "agac-kod"));
            n.setAlignment(Pos.CENTER);
            n.getStyleClass().add("agac-dugum");
            if (d == kok) {
                n.getStyleClass().add("agac-kok");
            }
            n.setPrefSize(nodeW, nodeH);
            n.setMinSize(nodeW, nodeH);
            n.setMaxSize(nodeW, nodeH);
            n.relocate(x, y);
            StackPane no = sinif(new StackPane(lbl(String.valueOf(d.sira + 1))), "agac-sira");
            no.relocate(x + nodeW - 10, y - 7);
            dugumler.getChildren().addAll(n, no);
        }
        agac.getChildren().addAll(kenarlar, dugumler);
        Label kokEtiket = lbl("kök", "agac-not");
        kokEtiket.relocate(kok.sira * dx + nodeW + 6, 12);
        agac.getChildren().add(kokEtiket);

        HBox uyari = satir(10, Ikon.of(Ikon.UYARI, 16, "ikon-amber"),
                lbl("Saatler çoğunlukla artan sırada eklendiği için ağaç sağa yatık: yükseklik " + yukseklik
                        + ", dengeli olsaydı 4.", "kucuk"));
        uyari.getStyleClass().add("uyari-kutu");

        HBox inorderSatir = satir(4);
        for (int i = 0; i < sirali.size(); i++) {
            if (i > 0) {
                inorderSatir.getChildren().add(lbl("›", "kova-ok"));
            }
            inorderSatir.getChildren().add(lbl(sirali.get(i).ucus.kalkis(), "inorder-cip"));
        }
        VBox inorder = new VBox(8, lbl("IN-ORDER GEZİNME  (sol → kök → sağ)  =  SAATE GÖRE SIRALI LİSTE", "dugum-etiket"), inorderSatir);

        StackPane agacKutu = new StackPane(agac);
        agacKutu.getStyleClass().add("agac-kutu");
        dikeyBuyut(agacKutu);
        VBox v = kart(kartBaslik("İkili Arama Ağacı", "Kalkış saatine göre · 8 düğüm",
                        rozet("Yükseklik " + yukseklik, "uyari")),
                agacKutu, uyari, inorder);
        v.setSpacing(12);
        return v;
    }

    private static void inorder(Dugum d, List<Dugum> liste) {
        if (d == null) {
            return;
        }
        inorder(d.sol, liste);
        liste.add(d);
        inorder(d.sag, liste);
    }

    private static VBox rotaKarti() {
        HBox filtre = satir(10,
                lbl("Kalkış", "alan-etiket"), genislik(secim("IST – İstanbul"), 210),
                ikonBtn(Ikon.DEGISTIR, "ikon-btn-kucuk"),
                lbl("Varış", "alan-etiket"), genislik(secim("Tüm şehirler"), 210),
                btn("Ara", Ikon.ARA, "btn-ana"), esnek(),
                lbl("Büyük/küçük harf duyarsız eşleşme", "kucuk-soluk"));
        HBox sonuclar = new HBox(14);
        for (String kod : new String[]{"TK2026", "PC2210", "AJ1188"}) {
            Veri.Ucus u = Veri.ucus(kod);
            HBox k = satir(12, havayoluRozeti(u, 38),
                    new VBox(3, lbl(u.kalkisKod() + " → " + u.varisKod() + "   ·   " + u.kod(), "sonuc-rota"),
                            lbl(u.kalkis() + " – " + u.varis() + "  ·  " + u.sehirler(), "kucuk-soluk")),
                    esnek(), pill(u.durum()));
            k.getStyleClass().add("sonuc-kart");
            buyut(k);
            sonuclar.getChildren().add(k);
        }
        return kart(kartBaslik("Rota Arama", "IST kalkışlı 3 uçuş bulundu", rozet("3 sonuç", "notr")), filtre, sonuclar);
    }

    // ======================================================================
    // 7) BINIS KARTI (yolcu ekraninin ustunde modal)
    // ======================================================================
    static Parent binisKarti() {
        Parent arka = yolcuIslemleri();
        arka.setEffect(new GaussianBlur(5));
        Region karartma = sinif(new Region(), "modal-karartma");

        Veri.Yolcu y = Veri.YOLCULAR.get(7);
        Veri.Ucus u = Veri.ucus("TK2026");

        HBox bant = satir(12, sinif(new StackPane(Ikon.of(Ikon.UCAK, 18, "ikon-beyaz")), "bilet-logo"),
                new VBox(1, lbl("Türk Hava Yolları", "bilet-bant-baslik"), lbl("AirBridge e-bilet", "bilet-bant-alt")),
                esnek(), lbl("BİNİŞ KARTI", "bilet-bant-sag"));
        bant.getStyleClass().add("bilet-bant");

        HBox rota = satir(18,
                new VBox(2, lbl("IST", "bilet-havalimani"), lbl("İstanbul", "kucuk-soluk")),
                buyut(new StackPane(biletCizgi(), sinif(new StackPane(donmusUcak()), "rota-ucak"))),
                new VBox(2, lbl("ESB", "bilet-havalimani"), lbl("Ankara", "kucuk-soluk")));
        ((VBox) rota.getChildren().get(2)).setAlignment(Pos.TOP_RIGHT);

        GridPane alanlar = new GridPane();
        alanlar.setHgap(30);
        alanlar.setVgap(14);
        alanlar.add(biletAlan("YOLCU", y.ad()), 0, 0, 2, 1);
        alanlar.add(biletAlan("TC / PASAPORT", y.maskeliTc()), 2, 0, 2, 1);
        alanlar.add(biletAlan("UÇUŞ", u.kod()), 0, 1);
        alanlar.add(biletAlan("TARİH", "08 ARA 2026"), 1, 1);
        alanlar.add(biletAlan("KALKIŞ", u.kalkis()), 2, 1);
        alanlar.add(biletAlan("BİNİŞ", "08:00"), 3, 1);

        VBox ana = new VBox(22, rota, alanlar);
        ana.getStyleClass().add("bilet-ana");
        buyut(ana);

        Canvas qr = qrCiz(y.bilet() + "|" + u.kod() + "|" + y.koltuk(), 118);
        VBox koltuk = new VBox(0, lbl("KOLTUK", "bilet-alan-ad"), lbl(y.koltuk(), "bilet-koltuk"));
        koltuk.setAlignment(Pos.CENTER);
        VBox kocan = new VBox(14, koltuk, sinif(new StackPane(qr), "qr-kutu"), lbl(y.bilet(), "mono", "kucuk-soluk"));
        kocan.setAlignment(Pos.CENTER);
        kocan.getStyleClass().add("bilet-kocan");
        genislik(kocan, 190);

        Line delik = new Line(0, 0, 0, 260);
        delik.getStyleClass().add("bilet-delik");
        delik.getStrokeDashArray().addAll(6.0, 6.0);

        HBox govde = new HBox(ana, delik, kocan);
        govde.setAlignment(Pos.CENTER_LEFT);
        VBox bilet = new VBox(bant, govde);
        bilet.getStyleClass().add("bilet");
        bilet.setMaxSize(720, Region.USE_PREF_SIZE);
        bilet.setPrefWidth(720);

        HBox butonlar = satir(10,
                lbl("QR yalnızca bilet no, uçuş ve koltuğu içerir; kimlik no gönderilmez.", "modal-not"), esnek(),
                btn("Yazdır", Ikon.YAZDIR, "btn-ikincil"), btn("PNG Kaydet", Ikon.INDIR, "btn-ana"));
        butonlar.setMaxWidth(720);

        HBox modalUst = satir(10, lbl("Bilet hazır", "modal-baslik"), esnek(), ikonBtn(Ikon.KAPAT, "ikon-btn-kucuk", "ikon-btn-koyu"));
        modalUst.setMaxWidth(720);

        VBox modal = new VBox(16, modalUst, bilet, butonlar);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxSize(720, Region.USE_PREF_SIZE);

        StackPane kok = new StackPane(arka, karartma, modal);
        return kok;
    }

    private static Region donmusUcak() {
        Region r = Ikon.of(Ikon.UCAK, 20, "ikon-mavi");
        r.setRotate(90);
        return r;
    }

    private static Line biletCizgi() {
        Line l = new Line(0, 0, 220, 0);
        l.getStyleClass().add("rota-yatay");
        l.getStrokeDashArray().addAll(4.0, 5.0);
        return l;
    }

    private static VBox biletAlan(String ad, String deger) {
        return new VBox(3, lbl(ad, "bilet-alan-ad"), lbl(deger, "bilet-alan-deger"));
    }

    // QR benzeri desen (gorsel amacli; gercek uygulamada ZXing vb. ile uretilir)
    private static Canvas qrCiz(String veri, double boyut) {
        int n = 25;
        double m = boyut / n;
        Canvas c = new Canvas(boyut, boyut);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, boyut, boyut);
        g.setFill(Color.web("#0F1B2D"));
        Random r = new Random(veri.hashCode());
        boolean[][] dolu = new boolean[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dolu[i][j] = r.nextDouble() < 0.48;
            }
        }
        int[][] koseler = {{0, 0}, {0, n - 7}, {n - 7, 0}};
        for (int[] k : koseler) {
            for (int i = -1; i <= 7; i++) {
                for (int j = -1; j <= 7; j++) {
                    int x = k[0] + i;
                    int y = k[1] + j;
                    if (x < 0 || y < 0 || x >= n || y >= n) {
                        continue;
                    }
                    boolean kenar = i == 0 || i == 6 || j == 0 || j == 6;
                    boolean ic = i >= 2 && i <= 4 && j >= 2 && j <= 4;
                    dolu[x][y] = (i >= 0 && i <= 6 && j >= 0 && j <= 6) && (kenar || ic);
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (dolu[i][j]) {
                    g.fillRoundRect(j * m, i * m, m + 0.2, m + 0.2, 1.2, 1.2);
                }
            }
        }
        return c;
    }

    // ======================================================================
    // 8) KOYU TEMA (genel bakis)
    // ======================================================================
    static Parent genelBakisKoyu() {
        Parent p = genelBakis();
        p.getStyleClass().add("dark");
        return p;
    }

}
