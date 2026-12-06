package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusBagliListe;
import airbridge.model.KuyrukNode;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import airbridge.model.UcusNode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public final class KontrolKulesiEkrani {
    private static final DateTimeFormatter SAAT_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private KontrolKulesiEkrani() {
    }

    public static Parent olustur(
            PistVeDiziler kule,
            PistKuyrugu kuyruk,
            UcusBagliListe ucusListesi,
            List<String[]> olayGunlugu,
            String aktifKullanici,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap,
            Runnable ekraniYenile) {

        int musait = kule.musaitPistSayisi();
        int dolu = 0;
        int bakimda = 0;
        HBox pistSatiri = new HBox(16);

        for (int i = 0; i < kule.pistSayisi(); i++) {
            Pist p = kule.pistGetir(i);
            if (p == null) continue;
            if (p.durum == PistDurumu.DOLU) dolu++;
            else if (p.durum == PistDurumu.BAKIMDA) bakimda++;

            VBox kart = pistKartiOlustur(p, kule, ucusListesi, olayGunlugu, ekraniYenile);
            kart.setMinWidth(235);
            buyut(kart);
            pistSatiri.getChildren().add(kart);
        }

        ScrollPane pistScroll = seffafYatayScroll(pistSatiri);
        pistScroll.setMinHeight(175);

        // --- Bekleme Kuyrugu (FIFO) ---
        HBox dugumler = satir(10);
        KuyrukNode g = kuyruk.siradakiUcus();
        int sira = 1;
        while (g != null) {
            if (sira > 1) {
                dugumler.getChildren().add(Ikon.of(Ikon.ILERI, 18, "ikon-soluk"));
            }
            UcusNode u = ucusListesi.ucusBul(g.ucusKodu);
            String rota = (u == null) ? "Kayıtlı uçuş"
                    : sehirKodu(u.kalkisYeri) + " → " + sehirKodu(u.varisYeri);
            String saat = (u == null) ? "--:--" : u.kalkisSaati;
            boolean inisMi = g.islemTipi != null && g.islemTipi.toLowerCase().contains("ini");
            dugumler.getChildren().add(kuyrukDugum(
                    sira, g.ucusKodu, inisMi ? "İniş" : "Kalkış",
                    inisMi ? "inis" : "kalkis", rota, saat, sira == 1));
            g = g.next;
            sira++;
        }
        if (sira > 1) {
            dugumler.getChildren().add(Ikon.of(Ikon.ILERI, 18, "ikon-soluk"));
        }
        dugumler.getChildren().add(bosDugum());
        ScrollPane kuyrukScroll = seffafYatayScroll(dugumler);
        kuyrukScroll.setMinHeight(112);

        KuyrukNode ilk = kuyruk.siradakiUcus();
        int bosPistNo = kule.bosPistBul();

        String ctaBaslik = (ilk == null)
                ? "Kuyrukta bekleyen uçuş yok"
                : "Sıradaki: " + ilk.ucusKodu + " · " + ilk.islemTipi;
        String ctaAlt = (ilk == null)
                ? "Aşağıdaki alandan kalkış veya iniş izni için uçuş ekleyebilirsiniz."
                : (bosPistNo == -1
                    ? "Müsait pist yok · Önce bir pisti boşaltın"
                    : "İlk müsait pist: Pist-" + bosPistNo + "  ·  kuyrukta " + kuyruk.ucakSayisi() + " uçuş");

        Button izinVerBtn = btn("Sıradakine Pist Ver", Ikon.ILERI, "btn-ana");
        izinVerBtn.setDisable(ilk == null);
        izinVerBtn.setOnAction(e -> {
            KuyrukNode siradaki = kuyruk.siradakiUcus();
            if (siradaki == null) return;
            int atanan = kule.siradakineIzinVer(kuyruk);
            if (atanan == -1) {
                uyari("Pist Atanamadı", "Şu anda müsait pist bulunmuyor. Önce dolu bir pisti boşaltın veya yeni pist ekleyin.");
            } else {
                olayEkle(olayGunlugu, siradaki.ucusKodu + " Pist-" + atanan + "'e atandı",
                        siradaki.islemTipi + " izni verildi", "mavi",
                        siradaki.islemTipi.toLowerCase().contains("ini") ? Ikon.INIS : Ikon.KALKIS);
                ekraniYenile.run();
            }
        });

        HBox cta = satir(14,
                sinif(new StackPane(Ikon.of(Ikon.KALKIS, 22, "ikon-beyaz")), "cta-ikon"),
                new VBox(3, lbl(ctaBaslik, "kalin", "cta-baslik"), lbl(ctaAlt, "kucuk-soluk")),
                esnek(), izinVerBtn);
        cta.getStyleClass().add("cta-kutu");

        // Kuyruga ekle satiri
        ComboBox<String> ucusSec = new ComboBox<>();
        ucusSec.setPromptText("Kuyruğa eklenecek uçuşu seçin...");
        ucusSec.setMaxWidth(Double.MAX_VALUE);
        UcusNode ug = ucusListesi.getHead();
        while (ug != null) {
            ucusSec.getItems().add(ug.ucusKodu + " · " + sehirKodu(ug.kalkisYeri) + " → "
                    + sehirKodu(ug.varisYeri) + " · " + ug.kalkisSaati);
            ug = ug.next;
        }
        if (!ucusSec.getItems().isEmpty()) {
            ucusSec.setValue(ucusSec.getItems().get(0));
        }

        final String[] seciliIslem = {"Kalkış"};
        HBox kalkisSeg = satir(6, Ikon.of(Ikon.KALKIS, 14), lbl("Kalkış"));
        kalkisSeg.getStyleClass().addAll("segment-item", "segment-aktif");
        kalkisSeg.setCursor(Cursor.HAND);

        HBox inisSeg = satir(6, Ikon.of(Ikon.INIS, 14), lbl("İniş"));
        inisSeg.getStyleClass().add("segment-item");
        inisSeg.setCursor(Cursor.HAND);

        kalkisSeg.setOnMouseClicked(e -> {
            seciliIslem[0] = "Kalkış";
            if (!kalkisSeg.getStyleClass().contains("segment-aktif")) kalkisSeg.getStyleClass().add("segment-aktif");
            inisSeg.getStyleClass().remove("segment-aktif");
        });
        inisSeg.setOnMouseClicked(e -> {
            seciliIslem[0] = "İniş";
            if (!inisSeg.getStyleClass().contains("segment-aktif")) inisSeg.getStyleClass().add("segment-aktif");
            kalkisSeg.getStyleClass().remove("segment-aktif");
        });

        HBox segmentKutu = new HBox(2, kalkisSeg, inisSeg);
        segmentKutu.getStyleClass().add("segment");
        segmentKutu.setMaxWidth(Region.USE_PREF_SIZE);

        Button kuyrugaEkleBtn = btn("Ekle", Ikon.ARTI, "btn-ikincil");
        kuyrugaEkleBtn.setOnAction(e -> {
            String secimMetin = ucusSec.getValue();
            if (secimMetin == null || secimMetin.isBlank()) {
                uyari("Uçuş Yok", "Önce Uçuş Operasyon ekranından en az bir uçuş ekleyin.");
                return;
            }
            String kod = secimMetin.split("·")[0].trim();
            if (kuyruk.kuyruktaMi(kod)) {
                uyari("Zaten Kuyrukta", kod + " uçuşu zaten bekleme kuyruğunda.");
                return;
            }
            kuyruk.sirayaEkle(kod, seciliIslem[0]);
            olayEkle(olayGunlugu, kod + " kuyruğa eklendi",
                    seciliIslem[0] + " · " + kuyruk.ucakSayisi() + ". sırada", "gri", Ikon.ARTI);
            ekraniYenile.run();
        });

        HBox ekleSatiri = satir(10, lbl("Kuyruğa ekle", "alan-etiket"), buyut(ucusSec), segmentKutu, kuyrugaEkleBtn);

        VBox kuyrukKart = kart(
                kartBaslik("Bekleme Kuyruğu", "İlk gelen ilk hizmet alır (FIFO) · baş → son",
                        pill(kuyruk.ucakSayisi() + " uçuş bekliyor", "havada")),
                kuyrukScroll, cta, ekleSatiri);
        kuyrukKart.setSpacing(14);
        buyut(kuyrukKart);

        // --- Islem Gunlugu ---
        VBox gunlukListe = new VBox();
        if (olayGunlugu.isEmpty()) {
            gunlukListe.getChildren().add(lbl("Henüz kule işlemi yapılmadı. Pist veya kuyruk işlemleri burada canlı görünür.", "kucuk-soluk"));
        } else {
            int limit = Math.min(8, olayGunlugu.size());
            for (int i = 0; i < limit; i++) {
                String[] o = olayGunlugu.get(i);
                StackPane ik = sinif(new StackPane(Ikon.of(o[4], 14)), "olay-ikon", "olay-" + o[3]);
                HBox s = satir(12, genislik(lbl(o[0], "mono", "kucuk-soluk"), 42), ik,
                        new VBox(1, lbl(o[1], "kucuk", "kalin"), lbl(o[2], "kucuk-soluk")));
                s.getStyleClass().add("olay-satir");
                gunlukListe.getChildren().add(s);
            }
        }
        VBox gunlukKart = kart(kartBaslik("İşlem Günlüğü", "Canlı kule kayıtları"), gunlukListe);
        gunlukKart.setSpacing(10);
        genislik(gunlukKart, 370);

        HBox alt = new HBox(20, kuyrukKart, gunlukKart);
        dikeyBuyut(alt);

        VBox icerik = new VBox(20, pistScroll, alt);

        // --- Ust aksiyonlar ---
        Button pistSilBtn = btn("Pist Sil", Ikon.SIL, "btn-ikincil");
        pistSilBtn.setOnAction(e -> {
            List<String> secenekler = new ArrayList<>();
            for (int i = 0; i < kule.pistSayisi(); i++) {
                Pist p = kule.pistGetir(i);
                if (p != null && p.durum != PistDurumu.DOLU) {
                    secenekler.add(p.pistNo + " - " + p.pistKodu + " (" + p.durum.getLabel() + ")");
                }
            }
            if (secenekler.isEmpty()) {
                uyari("Silinebilir Pist Yok", "Dolu pistler silinemez. Önce pisti boşaltın.");
                return;
            }
            ChoiceDialog<String> d = new ChoiceDialog<>(secenekler.get(0), secenekler);
            d.setTitle("Pist Sil");
            d.setHeaderText("Silmek istediğiniz pisti seçin");
            d.setContentText("Pist:");
            d.showAndWait().ifPresent(sec -> {
                int no = Integer.parseInt(sec.split("-")[0].trim());
                if (kule.pistSil(no)) {
                    olayEkle(olayGunlugu, "Pist-" + no + " silindi", "Dinamik diziden kaldırıldı", "kirmizi", Ikon.SIL);
                    ekraniYenile.run();
                }
            });
        });

        Button pistEkleBtn = btn("Pist Ekle", Ikon.ARTI, "btn-ana");
        pistEkleBtn.setOnAction(e -> {
            int yeniNo = kule.pistEkle();
            olayEkle(olayGunlugu, "Pist-" + yeniNo + " eklendi", "Yeni müsait pist oluşturuldu", "yesil", Ikon.ARTI);
            ekraniYenile.run();
        });

        String altBaslik = musait + " müsait · " + dolu + " dolu · " + bakimda + " bakımda · kuyrukta " + kuyruk.ucakSayisi() + " uçuş";

        return kabuk(2, ucusSayisiAl(ucusListesi), kuyruk.ucakSayisi(),
                aktifKullanici, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Kontrol Kulesi", altBaslik, icerik, pistSilBtn, pistEkleBtn);
    }

    private static VBox pistKartiOlustur(
            Pist p,
            PistVeDiziler kule,
            UcusBagliListe ucusListesi,
            List<String[]> olayGunlugu,
            Runnable ekraniYenile) {

        String tur = switch (p.durum) {
            case DOLU -> "dolu";
            case BAKIMDA -> "bakimda";
            default -> "musait";
        };

        HBox ust = satir(8, lbl("PİST " + p.pistNo, "pist-ad"), esnek(), pill(p.durum.getLabel(), tur));

        StackPane serit = new StackPane();
        serit.getStyleClass().addAll("pist-serit", "pist-serit-" + tur);
        serit.setMinHeight(64);
        serit.setPrefHeight(64);

        Line orta = new Line(0, 0, 120, 0);
        orta.getStyleClass().add("pist-orta");
        orta.getStrokeDashArray().addAll(12.0, 9.0);
        serit.getChildren().add(orta);

        VBox solEsik = esik();
        VBox sagEsik = esik();
        StackPane.setAlignment(solEsik, Pos.CENTER_LEFT);
        StackPane.setAlignment(sagEsik, Pos.CENTER_RIGHT);
        StackPane.setMargin(solEsik, new Insets(0, 0, 0, 10));
        StackPane.setMargin(sagEsik, new Insets(0, 10, 0, 0));

        int num = ((p.pistNo * 5) % 18) + 1;
        Label solNo = lbl(String.format("%02d", num), "pist-no");
        Label sagNo = lbl(String.format("%02d", num + 18), "pist-no");
        StackPane.setAlignment(solNo, Pos.CENTER_LEFT);
        StackPane.setAlignment(sagNo, Pos.CENTER_RIGHT);
        StackPane.setMargin(solNo, new Insets(0, 0, 0, 28));
        StackPane.setMargin(sagNo, new Insets(0, 28, 0, 0));
        serit.getChildren().addAll(solEsik, sagEsik, solNo, sagNo);

        if (p.durum == PistDurumu.DOLU) {
            Region ucak = Ikon.of(Ikon.UCAK, 28, "ikon-beyaz");
            ucak.setRotate(90);
            serit.getChildren().add(ucak);
            Label kod = lbl(p.aktifUcusKodu, "pist-ucus");
            StackPane.setAlignment(kod, Pos.TOP_CENTER);
            StackPane.setMargin(kod, new Insets(5, 0, 0, 0));
            serit.getChildren().add(kod);
        } else if (p.durum == PistDurumu.BAKIMDA) {
            HBox uyari = satir(6, Ikon.of(Ikon.ANAHTAR, 14, "ikon-amber"), lbl("BAKIM", "pist-bakim-yazi"));
            uyari.getStyleClass().add("pist-bakim-etiket");
            uyari.setMaxWidth(Region.USE_PREF_SIZE);
            uyari.setMaxHeight(Region.USE_PREF_SIZE);
            serit.getChildren().add(uyari);
        }

        serit.widthProperty().addListener((o, a, b) -> orta.setEndX(Math.max(10, b.doubleValue() - 120)));

        String bilgiAd;
        String bilgi;
        Button aksiyonBtn;

        if (p.durum == PistDurumu.DOLU) {
            UcusNode u = ucusListesi.ucusBul(p.aktifUcusKodu);
            bilgiAd = "Atanan uçuş";
            bilgi = (u == null) ? p.aktifUcusKodu
                    : p.aktifUcusKodu + " · " + sehirKodu(u.kalkisYeri) + " → " + sehirKodu(u.varisYeri);
            aksiyonBtn = btn("Pisti Boşalt", Ikon.ONAY, "btn-ikincil", "btn-kucuk");
            aksiyonBtn.setOnAction(e -> {
                String eskiKod = p.aktifUcusKodu;
                if (kule.pistDurumuDegistir(p.pistNo, true, "YOK")) {
                    olayEkle(olayGunlugu, "Pist-" + p.pistNo + " boşaltıldı",
                            eskiKod + " pistten ayrıldı", "yesil", Ikon.ONAY);
                    ekraniYenile.run();
                }
            });
        } else if (p.durum == PistDurumu.BAKIMDA) {
            bilgiAd = "Durum";
            bilgi = "Bakım sürüyor";
            aksiyonBtn = btn("Müsait Yap", Ikon.ONAY, "btn-ikincil", "btn-kucuk");
            aksiyonBtn.setOnAction(e -> {
                if (kule.pistDurumuDegistir(p.pistNo, true, "YOK")) {
                    olayEkle(olayGunlugu, "Pist-" + p.pistNo + " müsait yapıldı",
                            "Bakım tamamlandı", "yesil", Ikon.ONAY);
                    ekraniYenile.run();
                }
            });
        } else {
            bilgiAd = "Durum";
            bilgi = "Atamaya hazır";
            aksiyonBtn = btn("Bakıma Al", Ikon.ANAHTAR, "btn-ikincil", "btn-kucuk");
            aksiyonBtn.setOnAction(e -> {
                if (kule.pistiBakimaAl(p.pistNo)) {
                    olayEkle(olayGunlugu, "Pist-" + p.pistNo + " bakıma alındı",
                            "Geçici olarak kapatıldı", "amber", Ikon.ANAHTAR);
                    ekraniYenile.run();
                }
            });
        }

        VBox bilgiKutu = new VBox(2, lbl(bilgiAd, "kucuk-soluk"), lbl(bilgi, "kalin", "kucuk"));
        HBox alt = satir(8, bilgiKutu, esnek(), aksiyonBtn);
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
        v.setMinWidth(165);
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    private static VBox bosDugum() {
        VBox v = new VBox(4, Ikon.of(Ikon.ARTI, 18, "ikon-soluk"), lbl("SON", "dugum-etiket"));
        v.setAlignment(Pos.CENTER);
        v.getStyleClass().add("kuyruk-bos");
        genislik(v, 72);
        return v;
    }

    private static ScrollPane seffafYatayScroll(Node icerik) {
        ScrollPane sp = new ScrollPane(icerik);
        sp.setFitToWidth(true);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        return sp;
    }

    private static void olayEkle(List<String[]> gunluk, String baslik, String alt, String renk, String ikon) {
        String saat = LocalTime.now().format(SAAT_FMT);
        gunluk.add(0, new String[]{saat, baslik, alt, renk, ikon});
    }

    private static void uyari(String baslik, String mesaj) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(baslik);
        a.setHeaderText(null);
        a.setContentText(mesaj);
        a.showAndWait();
    }

    private static int ucusSayisiAl(UcusBagliListe liste) {
        int s = 0;
        UcusNode g = liste.getHead();
        while (g != null) {
            s++;
            g = g.next;
        }
        return s;
    }
}