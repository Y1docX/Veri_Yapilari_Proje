package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.KullaniciYoneticisi;
import airbridge.YolcuKurallari;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.YolcuBagliListe;
import airbridge.model.Oturum;
import airbridge.model.UcusNode;
import airbridge.model.YolcuNode;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Transform;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;

public final class YolcuIslemleriEkrani {
    private static final int KAPASITE = YolcuKurallari.KAPASITE;
    private static final int ILK_BILET_NO = 48201;
    // Bu pencere genisliginin altinda iki sutun sigmaz (kenar cubugu + harita + ucus karti)
    private static final double IKI_SUTUN_ESIK = 1340;
    private static final double DAR_TABLO_YUKSEKLIK = 420;

    private YolcuIslemleriEkrani() {
    }

    public static Parent olustur(
            UcusBagliListe ucusListesi,
            String seciliUcusKodu,
            int kuyrukSayisi,
            Oturum oturum,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap,
            Consumer<String> ucusSecildi) {

        List<UcusNode> tumUcuslar = new ArrayList<>();
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            tumUcuslar.add(g);
            g = g.next;
        }

        if (tumUcuslar.isEmpty()) {
            Button ucusEkleGit = btn("Uçuş Operasyon'a Git", Ikon.ARTI, "btn-ana");
            ucusEkleGit.setOnAction(e -> sayfaSec.accept(1));
            VBox bosKart = kart(
                    lbl("Kayıtlı Uçuş Bulunamadı", "kart-baslik"),
                    lbl("Yolcu ekleyebilmek için önce Uçuş Operasyon ekranından en az bir uçuş oluşturun.", "kucuk-soluk"),
                    ucusEkleGit);
            return kabuk(3, 0, kuyrukSayisi,
                    oturum, koyuTema, sayfaSec, temaDegistir, cikisYap,
                    "Yolcu İşlemleri", "Önce bir uçuş ekleyin", bosKart);
        }

        UcusNode seciliUcus = tumUcuslar.stream()
                .filter(u -> u.ucusKodu.equals(seciliUcusKodu))
                .findFirst()
                .orElse(tumUcuslar.get(0));

        List<YolcuNode> tumYolcular = seciliUcus.yolcular.stream().toList();
        ObservableList<YolcuNode> tabloVerisi = FXCollections.observableArrayList(tumYolcular);

        StackPane kok = new StackPane();
        if (koyuTema) {
            kok.getStyleClass().add("dark");
        }

        // Modal acici callback (kabuk olustuktan sonra doldurulur)
        final BorderPane[] kabukRef = new BorderPane[1];
        Consumer<YolcuNode> biletModalAc = y -> {
            if (y == null || kabukRef[0] == null) return;
            binisKartiModalAc(kok, kabukRef[0], seciliUcus, y);
        };

        // --- Ucus Secim & Rota Karti ---
        ComboBox<String> ucusSec = new ComboBox<>();
        ucusSec.getStyleClass().add("combo-buyuk");
        // sabit genislik yerine: dar pencerede kuculebilsin ama ucus kodu ve sehirler okunsun
        ucusSec.setPrefWidth(370);
        ucusSec.setMinWidth(300);
        Map<String, String> etiketKodMap = new HashMap<>();
        String seciliEtiket = null;
        for (UcusNode u : tumUcuslar) {
            String etiket = u.ucusKodu + "  ·  " + sehirAdi(u.kalkisYeri) + " → " + sehirAdi(u.varisYeri) + "  ·  " + u.kalkisSaati;
            ucusSec.getItems().add(etiket);
            etiketKodMap.put(etiket, u.ucusKodu);
            if (u == seciliUcus) {
                seciliEtiket = etiket;
            }
        }
        ucusSec.setValue(seciliEtiket);
        ucusSec.setOnAction(e -> {
            String yeniKod = etiketKodMap.get(ucusSec.getValue());
            if (yeniKod != null && !yeniKod.equals(seciliUcus.ucusKodu)) {
                ucusSecildi.accept(yeniKod);
            }
        });

        Label ucakLbl = lbl(seciliUcus.ucakId + " · " + seciliUcus.tarih, "kucuk-soluk");
        ucakLbl.setMinWidth(Region.USE_PREF_SIZE);
        HBox ust1 = satir(12, ucusSec, esnek(), ucakLbl, pill(seciliUcus.durum));

        VBox kalkis = new VBox(0,
                lbl(sehirKodu(seciliUcus.kalkisYeri), "havalimani"),
                lbl(sehirAdi(seciliUcus.kalkisYeri) + " · " + seciliUcus.kalkisSaati, "kucuk-soluk"));
        VBox varis = new VBox(0,
                lbl(sehirKodu(seciliUcus.varisYeri), "havalimani"),
                lbl(sehirAdi(seciliUcus.varisYeri) + " · " + seciliUcus.varisSaati, "kucuk-soluk"));
        varis.setAlignment(Pos.TOP_RIGHT);
        // kod ve sehir adi "..." ile kesilmesin
        kalkis.setMinWidth(Region.USE_PREF_SIZE);
        varis.setMinWidth(Region.USE_PREF_SIZE);

        Line cizgi = new Line(0, 0, 120, 0);
        cizgi.getStyleClass().add("rota-yatay");
        cizgi.getStrokeDashArray().addAll(4.0, 5.0);
        Region ucak = Ikon.of(Ikon.UCAK, 20, "ikon-mavi");
        ucak.setRotate(90);
        StackPane yol = new StackPane(cizgi, sinif(new StackPane(ucak), "rota-ucak"));
        VBox yolKutu = new VBox(2, yol, lbl(sureHesapla(seciliUcus.kalkisSaati, seciliUcus.varisSaati) + " · direkt", "kucuk-soluk"));
        yolKutu.setAlignment(Pos.CENTER);
        buyut(yolKutu);

        int doluSayisi = tumYolcular.size();
        int bosSayisi = Math.max(0, KAPASITE - doluSayisi);
        double oran = (double) doluSayisi / KAPASITE;
        VBox dol = new VBox(8,
                satir(6, lbl("Doluluk", "kucuk-soluk"), esnek(),
                        lbl(doluSayisi + " / " + KAPASITE + "  ·  %" + Math.round(oran * 100), "kalin", "kucuk")),
                cubuk(oran, 180, dolulukTuru(oran)),
                lbl(bosSayisi + " koltuk boş", "kucuk-soluk"));
        genislik(dol, 180);

        Region dik = sinif(new Region(), "dikey-ayirici-uzun");
        HBox rota = satir(20, kalkis, yolKutu, varis, dik, dol);
        VBox ucusKart = kart(ust1, rota);
        ucusKart.setSpacing(14);

        // --- Yolcu Tablosu ---
        TableView<YolcuNode> tablo = new TableView<>(tabloVerisi);
        tablo.getStyleClass().add("tablo");
        tablo.setFixedCellSize(48);
        tablo.setPlaceholder(lbl("Bu uçuşa henüz yolcu eklenmedi.", "kucuk-soluk"));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        tablo.getColumns().add(FxBilesen.<YolcuNode>kolon("YOLCU", 200, y -> satir(12,
                avatar(basHarfler(y.adSoyad), "av-" + avatarRenk(y.adSoyad), 30),
                lbl(y.adSoyad, "kalin"))));
        tablo.getColumns().add(FxBilesen.<YolcuNode>kolon("TC / PASAPORT", 140, y -> lbl(maskeliTc(y.tcNo), "mono")));
        tablo.getColumns().add(FxBilesen.<YolcuNode>kolon("BİLET NO", 120, y -> lbl(y.biletNo, "mono")));
        tablo.getColumns().add(FxBilesen.<YolcuNode>kolon("KOLTUK", 80, y -> lbl(y.koltukNo, "koltuk-cip")));
        tablo.getColumns().add(FxBilesen.<YolcuNode>kolon("", 105, y -> {
            Button qrBtn = ikonBtn(Ikon.QR, "ikon-btn-kucuk");
            qrBtn.setOnAction(e -> biletModalAc.accept(y));

            Button silBtn = ikonBtn(Ikon.SIL, "ikon-btn-kucuk", "ikon-btn-tehlike");
            silBtn.setOnAction(e -> {
                Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
                onay.setTitle("Yolcu Sil");
                onay.setHeaderText(y.adSoyad + " (" + y.koltukNo + ") kaydı silinsin mi?");
                onay.setContentText("Kayıt bağlı listeden ve yolcular.abg dosyasından kaldırılacak.");
                onay.showAndWait().ifPresent(cevap -> {
                    if (cevap == ButtonType.OK && seciliUcus.yolcular.yolcuSil(y.tcNo)) {
                        ucusSecildi.accept(seciliUcus.ucusKodu);
                    }
                });
            });
            return satir(6, esnek(), qrBtn, silBtn);
        }));
        dikeyBuyut(tablo);

        TextField aramaTf = new TextField();
        aramaTf.setPromptText("TC, bilet no, isim veya koltuk");
        Label sayacLbl = lbl(tumYolcular.size() + " yolcu gösteriliyor", "kucuk-soluk");

        aramaTf.textProperty().addListener((o, a, b) -> {
            String q = b == null ? "" : b.trim();
            if (q.isEmpty()) {
                tabloVerisi.setAll(tumYolcular);
            } else {
                List<YolcuNode> filtreli = tumYolcular.stream()
                        .filter(y -> aramayaUyar(y, q))
                        .toList();
                tabloVerisi.setAll(filtreli);
            }
            sayacLbl.setText(tumYolcular.size() + " yolcudan " + tabloVerisi.size() + " tanesi gösteriliyor");
        });

        Button excelBtn = btn("Excel", Ikon.INDIR, "btn-ikincil", "btn-kucuk");
        excelBtn.setOnAction(e -> yolcuCsvAktar(tablo, seciliUcus, tumYolcular));

        HBox tabloUst = satir(12,
                new VBox(2, lbl("Yolcu Listesi", "kart-baslik"), lbl("Bağlı listede " + doluSayisi + " yolcu", "kart-alt")),
                esnek(), genislik(alan(Ikon.ARA, aramaTf), 230), excelBtn);
        tabloUst.getStyleClass().add("tablo-ust");

        HBox tabloAlt = satir(8, sayacLbl, esnek(), lbl("yolcular.abg ile senkronize", "kucuk-soluk"));
        tabloAlt.getStyleClass().add("tablo-alt");

        VBox tabloKart = new VBox(tabloUst, tablo, tabloAlt);
        tabloKart.getStyleClass().addAll("kart", "kart-bosluksuz");
        dikeyBuyut(tabloKart);

        // --- Sag Sutun: Etkilesimli Koltuk Haritasi + Yolcu Ekle Formu ---
        Map<String, YolcuNode> doluKoltukMap = new HashMap<>();
        for (YolcuNode y : tumYolcular) {
            doluKoltukMap.put(y.koltukNo.toUpperCase(Locale.ROOT), y);
        }

        String ilkBosKoltuk = ilkBosKoltukBul(doluKoltukMap);
        TextField koltukTf = new TextField(ilkBosKoltuk);
        koltukTf.setPromptText("1A");

        Map<String, Region> koltukKutulari = new HashMap<>();
        final String[] vurguluKoltuk = {null};

        Runnable haritaGuncelle = () -> {
            String yeniSecim = koltukTf.getText() == null ? "" : koltukTf.getText().trim().toUpperCase(Locale.ROOT);
            for (Map.Entry<String, Region> entry : koltukKutulari.entrySet()) {
                String kod = entry.getKey();
                Region r = entry.getValue();
                r.getStyleClass().removeAll("koltuk-bos", "koltuk-dolu", "koltuk-vurgu", "koltuk-secili");
                if (kod.equals(vurguluKoltuk[0])) {
                    r.getStyleClass().add("koltuk-vurgu");
                } else if (doluKoltukMap.containsKey(kod)) {
                    r.getStyleClass().add("koltuk-dolu");
                } else if (kod.equals(yeniSecim)) {
                    r.getStyleClass().add("koltuk-secili");
                } else {
                    r.getStyleClass().add("koltuk-bos");
                }
            }
        };

        koltukTf.textProperty().addListener((o, a, b) -> haritaGuncelle.run());

        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, yeni) -> {
            vurguluKoltuk[0] = (yeni == null) ? null : yeni.koltukNo.toUpperCase(Locale.ROOT);
            haritaGuncelle.run();
        });

        VBox koltukKart = koltukHaritasi(doluKoltukMap, koltukKutulari, doluSayisi, bosSayisi, kod -> {
            if (doluKoltukMap.containsKey(kod)) {
                tablo.getSelectionModel().select(doluKoltukMap.get(kod));
            } else {
                koltukTf.setText(kod);
            }
        });
        haritaGuncelle.run();

        // Yolcu Ekle Formu
        TextField adTf = new TextField();
        adTf.setPromptText("Ad Soyad");

        TextField tcTf = new TextField();
        tcTf.setPromptText("11 haneli TC veya pasaport");

        String onEk = seciliUcus.ucusKodu.length() >= 2 ? seciliUcus.ucusKodu.substring(0, 2) : "AB";
        // yolcuSayisi'na gore uretmek silmeden sonra mevcut biletle cakisiyordu
        TextField biletTf = new TextField(bosBiletNoBul(onEk, tumUcuslar));
        biletTf.setPromptText("TK-48201");

        Label formHataLbl = lbl("", "alan-hata-yazi");
        formHataLbl.setVisible(false);
        formHataLbl.setManaged(false);
        formHataLbl.setWrapText(true);

        Button kaydetBtn = btn("Yolcuyu Kaydet", Ikon.ONAY, "btn-ana");
        kaydetBtn.setMaxWidth(Double.MAX_VALUE);
        kaydetBtn.setOnAction(e -> {
            // Once Turkce ekran mesajlari; gecerse veri katmani ayni kurallarla son kez denetler
            String hata = formHatasi(seciliUcus.yolcular.yolcuSayisi(), tcTf.getText(), koltukTf.getText());
            if (hata == null) {
                YolcuBagliListe.EklemeSonucu sonuc = seciliUcus.yolcular.yolcuEkleDetayli(
                        tcTf.getText(),
                        adTf.getText(),
                        biletTf.getText(),
                        koltukTf.getText(),
                        seciliUcus.ucusKodu);
                if (sonuc == YolcuBagliListe.EklemeSonucu.BASARILI) {
                    ucusSecildi.accept(seciliUcus.ucusKodu);
                    return;
                }
                hata = sonuc.getMesaj();
            }
            formHataLbl.setText(hata);
            formHataLbl.setVisible(true);
            formHataLbl.setManaged(true);
        });

        HBox kural = satir(10, Ikon.of(Ikon.BILGI, 16, "ikon-mavi"),
                lbl("Boş bir koltuğa tıklayarak hızlıca seçebilirsiniz.\nAynı koltuk, TC veya bilet no tekrar kullanılamaz.", "kucuk"));
        kural.getStyleClass().add("bilgi-kutu");

        VBox form = kart(
                kartBaslik("Yolcu Ekle", seciliUcus.ucusKodu + " uçuşuna yeni kayıt"),
                formAlani("Ad Soyad", alan(Ikon.KISI, adTf)),
                formAlani("TC / Pasaport No", alan(Ikon.KILIT, tcTf)),
                new HBox(12,
                        buyut(formAlani("Bilet No", alan(Ikon.DIYEZ, biletTf))),
                        genislik(formAlani("Koltuk", alan(Ikon.KOLTUK, koltukTf)), 120)),
                formHataLbl,
                kural,
                esnek(),
                kaydetBtn);
        form.setSpacing(12);
        dikeyBuyut(form);
        // kisa pencerede kartlar ezilip yazilar kesilmesin; yer yoksa sayfa kayar
        ucusKart.setMinHeight(Region.USE_PREF_SIZE);
        koltukKart.setMinHeight(Region.USE_PREF_SIZE);
        form.setMinHeight(Region.USE_PREF_SIZE);

        // Pencere daralinca iki sutun sigmaz; o zaman harita ve form tablonun altina iner.
        // Karar sahne genisligine gore verilir (icerigin kendi genisligi min boyuttan etkilenir).
        StackPane govde = new StackPane();
        yerlesimKur(govde, true, ucusKart, tabloKart, koltukKart, form);
        kok.widthProperty().addListener((o, eski, yeni) -> {
            boolean eskiDar = eski.doubleValue() < IKI_SUTUN_ESIK;
            boolean yeniDar = yeni.doubleValue() < IKI_SUTUN_ESIK;
            if (eskiDar != yeniDar) {
                yerlesimKur(govde, yeniDar, ucusKart, tabloKart, koltukKart, form);
            }
        });

        Button biletOlusturBtn = btn("Bilet Oluştur", Ikon.QR, "btn-ana");
        biletOlusturBtn.setOnAction(e -> {
            YolcuNode secilen = tablo.getSelectionModel().getSelectedItem();
            if (secilen == null && !tumYolcular.isEmpty()) {
                secilen = tumYolcular.get(tumYolcular.size() - 1);
            }
            if (secilen == null) {
                Alert uyari = new Alert(Alert.AlertType.INFORMATION);
                uyari.setTitle("Yolcu Seçin");
                uyari.setHeaderText(null);
                uyari.setContentText("Biniş kartı oluşturmak için önce bir yolcu ekleyin veya tablodan seçin.");
                uyari.showAndWait();
            } else {
                biletModalAc.accept(secilen);
            }
        });

        BorderPane kabuk = kabuk(3, tumUcuslar.size(), kuyrukSayisi,
                oturum, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Yolcu İşlemleri", "Uçuş seçin, yolcu ekleyin, arayın veya biniş kartı oluşturun",
                govde, biletOlusturBtn);
        kabukRef[0] = kabuk;
        kok.getChildren().add(kabuk);
        // Sigmazsa ortalanip dort yandan kesilmesin; baslik ve butonlar hep gorunsun
        StackPane.setAlignment(kabuk, Pos.TOP_LEFT);
        return kok;
    }

    // Iki sutun: solda ucus + tablo, sagda harita + form.
    // Tek sutun (dar pencere): ucus, tablo, altinda harita ve form yan yana.
    private static void yerlesimKur(StackPane govde, boolean dar,
            Region ucusKart, Region tabloKart, Region koltukKart, Region form) {
        if (dar) {
            // ust kapsayici kaydirdiginda tablo ezilip kaybolmasin
            tabloKart.setMinHeight(DAR_TABLO_YUKSEKLIK);
            HBox alt = new HBox(20, koltukKart, buyut(form));
            govde.getChildren().setAll(new VBox(20, ucusKart, tabloKart, alt));
            return;
        }
        tabloKart.setMinHeight(Region.USE_COMPUTED_SIZE);
        VBox solSutun = buyut(new VBox(20, ucusKart, tabloKart));
        VBox sagSutun = genislik(new VBox(20, koltukKart, form), 400);
        govde.getChildren().setAll(new HBox(20, solSutun, sagSutun));
    }

    // --- Etkilesimli 72 Koltuklu Harita ---
    private static VBox koltukHaritasi(
            Map<String, YolcuNode> doluMap,
            Map<String, Region> kutular,
            int doluSay,
            int bosSay,
            Consumer<String> koltukTiklandi) {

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
                Region k = sinif(new Region(), "koltuk", doluMap.containsKey(kod) ? "koltuk-dolu" : "koltuk-bos");
                k.setMinSize(20, 18);
                k.setPrefSize(20, 18);
                k.setCursor(Cursor.HAND);
                k.setOnMouseClicked(e -> koltukTiklandi.accept(kod));
                kutular.put(kod, k);
                g.add(k, sut, s + 1);
            }
        }

        StackPane govde = new StackPane(g);
        govde.getStyleClass().add("govde");
        govde.setMaxWidth(Region.USE_PREF_SIZE);

        HBox lejant = satir(14,
                lejantKoltuk("koltuk-bos", "Boş"),
                lejantKoltuk("koltuk-dolu", "Dolu"),
                lejantKoltuk("koltuk-vurgu", "Seçili yolcu"),
                lejantKoltuk("koltuk-secili", "Yeni"));

        VBox v = kart(kartBaslik("Koltuk Haritası", doluSay + " dolu · " + bosSay + " boş · tıklayarak seçin"), govde, lejant);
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

    // --- QR Binis Karti Modal ---
    private static void binisKartiModalAc(StackPane kok, BorderPane arka, UcusNode u, YolcuNode y) {
        arka.setEffect(new GaussianBlur(5));
        Region karartma = sinif(new Region(), "modal-karartma");

        HBox bant = satir(12,
                sinif(new StackPane(Ikon.of(Ikon.UCAK, 18, "ikon-beyaz")), "bilet-logo"),
                new VBox(1, lbl(u.havayolu, "bilet-bant-baslik"), lbl("AirBridge e-bilet", "bilet-bant-alt")),
                esnek(), lbl("BİNİŞ KARTI", "bilet-bant-sag"));
        bant.getStyleClass().add("bilet-bant");

        VBox solYer = new VBox(2, lbl(sehirKodu(u.kalkisYeri), "bilet-havalimani"), lbl(sehirAdi(u.kalkisYeri), "kucuk-soluk"));
        VBox sagYer = new VBox(2, lbl(sehirKodu(u.varisYeri), "bilet-havalimani"), lbl(sehirAdi(u.varisYeri), "kucuk-soluk"));
        sagYer.setAlignment(Pos.TOP_RIGHT);

        Line cizgi = new Line(0, 0, 210, 0);
        cizgi.getStyleClass().add("rota-yatay");
        cizgi.getStrokeDashArray().addAll(4.0, 5.0);
        Region ucak = Ikon.of(Ikon.UCAK, 20, "ikon-mavi");
        ucak.setRotate(90);

        HBox rota = satir(18, solYer, buyut(new StackPane(cizgi, sinif(new StackPane(ucak), "rota-ucak"))), sagYer);

        GridPane alanlar = new GridPane();
        alanlar.setHgap(28);
        alanlar.setVgap(14);
        alanlar.add(biletAlan("YOLCU", y.adSoyad), 0, 0, 2, 1);
        alanlar.add(biletAlan("TC / PASAPORT", maskeliTc(y.tcNo)), 2, 0, 2, 1);
        alanlar.add(biletAlan("UÇUŞ", u.ucusKodu), 0, 1);
        alanlar.add(biletAlan("TARİH", u.tarih), 1, 1);
        alanlar.add(biletAlan("KALKIŞ", u.kalkisSaati), 2, 1);
        alanlar.add(biletAlan("BİNİŞ", binisSaati(u.kalkisSaati)), 3, 1);

        VBox ana = new VBox(22, rota, alanlar);
        ana.getStyleClass().add("bilet-ana");
        buyut(ana);

        Canvas qr = qrCiz(y.biletNo + "|" + u.ucusKodu + "|" + y.koltukNo, 118);
        VBox koltuk = new VBox(0, lbl("KOLTUK", "bilet-alan-ad"), lbl(y.koltukNo, "bilet-koltuk"));
        koltuk.setAlignment(Pos.CENTER);
        VBox kocan = new VBox(14, koltuk, sinif(new StackPane(qr), "qr-kutu"), lbl(y.biletNo, "mono", "kucuk-soluk"));
        kocan.setAlignment(Pos.CENTER);
        kocan.getStyleClass().add("bilet-kocan");
        genislik(kocan, 190);

        Line delik = new Line(0, 0, 0, 250);
        delik.getStyleClass().add("bilet-delik");
        delik.getStrokeDashArray().addAll(6.0, 6.0);

        HBox govde = new HBox(ana, delik, kocan);
        govde.setAlignment(Pos.CENTER_LEFT);
        VBox bilet = new VBox(bant, govde);
        bilet.getStyleClass().add("bilet");
        bilet.setMaxSize(720, Region.USE_PREF_SIZE);
        bilet.setPrefWidth(720);

        Button yazdirBtn = btn("Yazdır", Ikon.YAZDIR, "btn-ikincil");
        yazdirBtn.setOnAction(e -> {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(kok.getScene().getWindow())) {
                // 720 px bilet A4 dikeye sigmaz; en boy orani korunarak yazdirilabilir alana kucult
                PageLayout sayfa = job.getJobSettings().getPageLayout();
                double olcek = Math.min(1, Math.min(
                        sayfa.getPrintableWidth() / bilet.getBoundsInParent().getWidth(),
                        sayfa.getPrintableHeight() / bilet.getBoundsInParent().getHeight()));
                Scale kucult = new Scale(olcek, olcek);
                bilet.getTransforms().add(kucult);
                boolean basildi = job.printPage(bilet);
                bilet.getTransforms().remove(kucult);
                if (basildi) {
                    job.endJob();
                }
            }
        });

        Button pngBtn = btn("PNG Kaydet", Ikon.INDIR, "btn-ana");
        pngBtn.setOnAction(e -> biletPngKaydet(bilet, u.ucusKodu + "_" + y.koltukNo + ".png"));

        HBox butonlar = satir(10,
                lbl("Doğrulama deseni okutulabilir QR değildir; kimlik no içermez.", "modal-not"),
                esnek(), yazdirBtn, pngBtn);
        butonlar.setMaxWidth(720);

        Button kapatBtn = ikonBtn(Ikon.KAPAT, "ikon-btn-kucuk", "ikon-btn-koyu");
        HBox modalUst = satir(10, lbl("Biniş Kartı Hazır", "modal-baslik"), esnek(), kapatBtn);
        modalUst.setMaxWidth(720);

        VBox modal = new VBox(16, modalUst, bilet, butonlar);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxSize(720, Region.USE_PREF_SIZE);

        Runnable kapat = () -> {
            kok.getChildren().removeAll(karartma, modal);
            arka.setEffect(null);
        };
        kapatBtn.setOnAction(e -> kapat.run());
        karartma.setOnMouseClicked(e -> kapat.run());

        kok.getChildren().addAll(karartma, modal);
    }

    private static VBox biletAlan(String ad, String deger) {
        return new VBox(3, lbl(ad, "bilet-alan-ad"), lbl(deger, "bilet-alan-deger"));
    }

    private static void biletPngKaydet(VBox bilet, String varsayilanAd) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Biniş Kartını PNG Olarak Kaydet");
        fc.setInitialFileName(varsayilanAd);
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Görseli", "*.png"));
        File dosya = fc.showSaveDialog(bilet.getScene().getWindow());
        if (dosya == null) return;

        try {
            SnapshotParameters sp = new SnapshotParameters();
            sp.setTransform(Transform.scale(2, 2));
            sp.setFill(Color.TRANSPARENT);
            WritableImage img = bilet.snapshot(sp, null);
            int w = (int) img.getWidth();
            int h = (int) img.getHeight();
            int[] pikseller = new int[w * h];
            PixelReader okuyucu = img.getPixelReader();
            okuyucu.getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pikseller, 0, w);
            BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            bi.setRGB(0, 0, w, h, pikseller, 0, w);
            ImageIO.write(bi, "png", dosya);

            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Kaydedildi");
            bilgi.setHeaderText(null);
            bilgi.setContentText("Biniş kartı kaydedildi:\n" + dosya.getAbsolutePath());
            bilgi.showAndWait();
        } catch (Exception ex) {
            Alert hata = new Alert(Alert.AlertType.ERROR);
            hata.setTitle("Hata");
            hata.setContentText("PNG kaydedilemedi: " + ex.getMessage());
            hata.showAndWait();
        }
    }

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
                    if (x < 0 || y < 0 || x >= n || y >= n) continue;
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

    private static void yolcuCsvAktar(TableView<YolcuNode> tablo, UcusNode ucus, List<YolcuNode> yolcular) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Yolcu Listesini Excel (CSV) Olarak Kaydet");
        fc.setInitialFileName("yolcular_" + ucus.ucusKodu + ".csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Dosyası", "*.csv"));
        File dosya = fc.showSaveDialog(tablo.getScene().getWindow());
        if (dosya == null) return;

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Ucus Kodu;Ad Soyad;TC / Pasaport;Bilet No;Koltuk\n");
        for (YolcuNode y : yolcular) {
            sb.append(ucus.ucusKodu).append(";")
              .append(y.adSoyad).append(";")
              .append(y.tcNo).append(";")
              .append(y.biletNo).append(";")
              .append(y.koltukNo).append("\n");
        }
        try {
            Files.writeString(dosya.toPath(), sb.toString(), StandardCharsets.UTF_8);
            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Dışa Aktarma Tamamlandı");
            bilgi.setHeaderText(null);
            bilgi.setContentText("Yolcu listesi kaydedildi: " + dosya.getAbsolutePath());
            bilgi.showAndWait();
        } catch (Exception ex) {
            Alert hata = new Alert(Alert.AlertType.ERROR);
            hata.setTitle("Hata");
            hata.setContentText("Dosya kaydedilemedi: " + ex.getMessage());
            hata.showAndWait();
        }
    }

    // --- Yardimcilar ---
    // Kayit oncesi ekran kurallari; sorun yoksa null doner.
    // Bos ad/bilet, ';' ve cakisma kontrolu yolcuEkleDetayli'da kalir.
    // Kimlik ve koltuk kurali veri katmaniyla ayni yerden gelir (YolcuKurallari)
    private static String formHatasi(int yolcuSayisi, String tcNo, String koltukNo) {
        if (yolcuSayisi >= KAPASITE) {
            return "Uçak dolu: " + KAPASITE + " koltuğun tamamı satıldı, yeni yolcu eklenemez.";
        }
        String tc = tcNo == null ? "" : tcNo.strip();
        if (tc.isEmpty()) {
            return "TC / Pasaport No boş bırakılamaz.";
        }
        // TC: 11 rakam; pasaport: 6-9 harf/rakam (';' gibi isaretler boylece elenir)
        if (!YolcuKurallari.kimlikGecerliMi(tc)) {
            return "Geçersiz TC / Pasaport No: TC 11 rakam, pasaport 6-9 harf veya rakam olmalı.";
        }
        String koltuk = koltukNo == null ? "" : koltukNo.strip().toUpperCase(Locale.ROOT);
        if (koltuk.isEmpty()) {
            return "Koltuk boş bırakılamaz; haritadan boş bir koltuk seçin.";
        }
        // gecerli koltuklar 1A ... 12F
        if (YolcuKurallari.koltukNormalle(koltuk) == null) {
            return "Geçersiz koltuk \"" + koltuk + "\": 1-12 arası sıra ve A-F harfi olmalı (örnek 7C).";
        }
        return null;
    }

    // Tum ucuslarda kullanilmayan ilk bilet numarasini bulur
    private static String bosBiletNoBul(String onEk, List<UcusNode> ucuslar) {
        int no = ILK_BILET_NO;
        while (biletKullaniliyor(onEk + "-" + no, ucuslar)) {
            no++;
        }
        return onEk + "-" + no;
    }

    private static boolean biletKullaniliyor(String biletNo, List<UcusNode> ucuslar) {
        for (UcusNode u : ucuslar) {
            if (u.yolcular.stream().anyMatch(y -> biletNo.equalsIgnoreCase(y.biletNo))) {
                return true;
            }
        }
        return false;
    }

    private static String ilkBosKoltukBul(Map<String, YolcuNode> doluMap) {
        String[] harfler = {"A", "B", "C", "D", "E", "F"};
        for (int sut = 1; sut <= 12; sut++) {
            for (String h : harfler) {
                String kod = sut + h;
                if (!doluMap.containsKey(kod)) return kod;
            }
        }
        return "";
    }

    // Arama kutusu: ad, TC, bilet no veya koltukta gecen metin (paket ici: deneyle sinanir).
    // toLowerCase(Locale.ROOT) "İ"yi "i + nokta" yapar ve "irem" "İrem"i bulmazdi; bu yuzden iki taraf da
    // ayni katlamadan gecer: I/İ/ı/i ayni harf, ş/ğ/ü/ö/ç de s/g/u/o/c sayilir
    static boolean aramayaUyar(YolcuNode y, String arama) {
        String metin = y.adSoyad + " " + y.tcNo + " " + y.biletNo + " " + y.koltukNo;
        return KullaniciYoneticisi.kucuk(metin).contains(KullaniciYoneticisi.kucuk(arama));
    }

    private static String maskeliTc(String tc) {
        if (tc == null || tc.isEmpty()) return "—";
        if (tc.length() <= 4) return "••••" + tc;
        return "•••••••" + tc.substring(tc.length() - 4);
    }

    private static String basHarfler(String ad) {
        if (ad == null || ad.isBlank()) return "YL";
        String[] p = ad.trim().split("\\s+");
        if (p.length == 1) {
            return p[0].substring(0, Math.min(2, p[0].length())).toUpperCase(Locale.ROOT);
        }
        return ("" + p[0].charAt(0) + p[p.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
    }

    private static int avatarRenk(String ad) {
        return Math.floorMod(ad == null ? 0 : ad.hashCode(), 6);
    }

    private static String sureHesapla(String k, String v) {
        try {
            long dk = Duration.between(LocalTime.parse(k.trim()), LocalTime.parse(v.trim())).toMinutes();
            if (dk < 0) dk += 24 * 60;
            return (dk / 60) + " sa " + (dk % 60) + " dk";
        } catch (Exception e) {
            return "—";
        }
    }

    private static String binisSaati(String kalkis) {
        try {
            return LocalTime.parse(kalkis.trim()).minusMinutes(30).format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return kalkis;
        }
    }
}