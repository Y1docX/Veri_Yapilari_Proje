package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.DinamikDizi;
import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusBagliListe;
import airbridge.model.FlightStatus;
import airbridge.model.KuyrukNode;
import airbridge.model.Oturum;
import airbridge.model.Pist;
import airbridge.model.PistDurumu;
import airbridge.model.UcusNode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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
            DinamikDizi<String[]> olayGunlugu,
            Oturum oturum,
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

        // Yatay kaydirma cubugu kartlarin altini ortmesin, kartlar dikeyde ezilmesin
        pistSatiri.setPadding(new Insets(0, 0, 14, 0));
        ScrollPane pistScroll = seffafYatayScroll(pistSatiri);
        pistScroll.setMinHeight(Region.USE_PREF_SIZE);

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
            // toLowerCase yerele gore yanlis sayardi; tip veri katmaninda KALKIS/INIS sabitidir
            boolean inisMi = PistKuyrugu.INIS.equals(g.islemTipi);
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
                : "Sıradaki: " + ilk.ucusKodu + " · " + (PistKuyrugu.INIS.equals(ilk.islemTipi) ? "İniş" : "Kalkış");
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
                // pist varken -1: ucak zaten bir pistte ya da kod gecersiz, "pist yok" demek yanlis olur
                int mevcutPist = kule.ucusunPistNo(siradaki.ucusKodu);
                String mesaj;
                if (kule.bosPistBul() == -1) {
                    mesaj = "Şu anda müsait pist bulunmuyor. Önce dolu bir pisti boşaltın veya yeni pist ekleyin.";
                } else if (mevcutPist != -1) {
                    mesaj = siradaki.ucusKodu + " zaten Pist-" + mevcutPist + " üzerinde; önce o pisti boşaltın.";
                } else {
                    mesaj = siradaki.ucusKodu + " uçuşuna pist atanamadı; uçuş kodu geçersiz.";
                }
                uyari("Pist Atanamadı", mesaj);
            } else {
                boolean inisMi = PistKuyrugu.INIS.equals(siradaki.islemTipi);
                olayEkle(olayGunlugu, siradaki.ucusKodu + " Pist-" + atanan + "'e atandı",
                        (inisMi ? "İniş" : "Kalkış") + " izni verildi", "mavi",
                        inisMi ? Ikon.INIS : Ikon.KALKIS);
                ekraniYenile.run();
            }
        });

        Label ctaAltLbl = lbl(ctaAlt, "kucuk-soluk");
        ctaAltLbl.setWrapText(true);
        HBox cta = satir(14,
                sinif(new StackPane(Ikon.of(Ikon.KALKIS, 22, "ikon-beyaz")), "cta-ikon"),
                buyut(new VBox(3, lbl(ctaBaslik, "kalin", "cta-baslik"), ctaAltLbl)),
                izinVerBtn);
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
        // Secili islem her boyutta okunabilsin: segmentler daralip "..." olmaz
        HBox kalkisSeg = satir(6, Ikon.of(Ikon.KALKIS, 14), lbl("Kalkış"));
        kalkisSeg.setMinWidth(Region.USE_PREF_SIZE);
        kalkisSeg.getStyleClass().addAll("segment-item", "segment-aktif");
        kalkisSeg.setCursor(Cursor.HAND);

        HBox inisSeg = satir(6, Ikon.of(Ikon.INIS, 14), lbl("İniş"));
        inisSeg.setMinWidth(Region.USE_PREF_SIZE);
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
        segmentKutu.setMinWidth(Region.USE_PREF_SIZE);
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
            // pistteki ucak kuyruga girerse sirasi gelince pist verilemez (-1) ve kuyrugun basinda takilir
            int mevcutPist = kule.ucusunPistNo(kod);
            if (mevcutPist != -1) {
                uyari("Zaten Pistte", kod + " zaten Pist-" + mevcutPist + " üzerinde.");
                return;
            }
            UcusNode secilenUcus = ucusListesi.ucusBul(kod);
            if (secilenUcus != null && secilenUcus.durum == FlightStatus.IPTAL) {
                uyari("İptal Edilen Uçuş", kod + " iptal edildiği için kuyruğa eklenemez.");
                return;
            }
            if (!kuyruk.sirayaEkle(kod, seciliIslem[0])) {
                // "YOK" pist dosyasinda bos pist anlamina gelir, bu kodlu ucak kuyruga alinmaz
                uyari("Kuyruğa Eklenemedi", kod.equalsIgnoreCase("YOK")
                        ? "\"YOK\" kodu boş pist anlamına geldiği için bu uçuş kuyruğa alınamaz. Uçuşa başka bir kod verin."
                        : kod + " kuyruğa eklenemedi; uçuş kodu veya işlem tipi geçersiz.");
                return;
            }
            olayEkle(olayGunlugu, kod + " kuyruğa eklendi",
                    seciliIslem[0] + " · " + kuyruk.ucakSayisi() + ". sırada", "gri", Ikon.ARTI);
            ekraniYenile.run();
        });

        // Etiket ustte: dar kartta secim kutusuna ve segmentlere yer kalsin
        VBox ekleSatiri = formAlani("Kuyruğa ekle", satir(10, buyut(ucusSec), segmentKutu, kuyrugaEkleBtn));

        VBox kuyrukKart = kart(
                kartBaslik("Bekleme Kuyruğu", "İlk gelen ilk hizmet alır (FIFO) · baş → son",
                        pill(kuyruk.ucakSayisi() + " uçuş bekliyor", "havada")),
                kuyrukScroll, cta, ekleSatiri);
        kuyrukKart.setSpacing(14);
        buyut(kuyrukKart);

        // --- Islem Gunlugu ---
        VBox gunlukListe = new VBox();
        if (olayGunlugu.boyut() == 0) {
            gunlukListe.getChildren().add(sarili(lbl("Henüz kule işlemi yapılmadı. Pist veya kuyruk işlemleri burada canlı görünür.", "kucuk-soluk")));
        } else {
            int limit = Math.min(8, olayGunlugu.boyut());
            for (int i = 0; i < limit; i++) {
                // en yeni olay dizinin sonunda, sondan basa dogru gosterilir
                String[] o = olayGunlugu.getir(olayGunlugu.boyut() - 1 - i);
                StackPane ik = sinif(new StackPane(Ikon.of(o[4], 14)), "olay-ikon", "olay-" + o[3]);
                HBox s = satir(12, genislik(lbl(o[0], "mono", "kucuk-soluk"), 42), ik,
                        buyut(new VBox(1, sarili(lbl(o[1], "kucuk", "kalin")), sarili(lbl(o[2], "kucuk-soluk")))));
                s.getStyleClass().add("olay-satir");
                gunlukListe.getChildren().add(s);
            }
        }
        VBox gunlukKart = kart(kartBaslik("İşlem Günlüğü", "Canlı kule kayıtları"), gunlukListe);
        gunlukKart.setSpacing(10);
        // Sabit 370 yerine dar pencerede daralabilir
        gunlukKart.setMinWidth(280);
        gunlukKart.setPrefWidth(370);
        gunlukKart.setMaxWidth(370);
        // Kuyruk kartinin dogal genisligi tum dugumler kadar; kucuk tutulur ki gunluk gereksiz daralmasin
        kuyrukKart.setPrefWidth(560);

        HBox alt = new HBox(20, kuyrukKart, gunlukKart);
        dikeyBuyut(alt);
        // Kartlar kisa pencerede ezilmesin, sayfa kaydirmasi devreye girsin
        alt.setMinHeight(Region.USE_PREF_SIZE);

        VBox icerik = new VBox(20, pistScroll, alt);

        // --- Ust aksiyonlar ---
        Button pistSilBtn = btn("Pist Sil", Ikon.SIL, "btn-ikincil");
        pistSilBtn.setOnAction(e -> {
            // Once sayilir, sonra diziye doldurulur (ek koleksiyon gerekmez)
            int adet = 0;
            for (int i = 0; i < kule.pistSayisi(); i++) {
                Pist p = kule.pistGetir(i);
                if (p != null && p.durum != PistDurumu.DOLU) {
                    adet++;
                }
            }
            if (adet == 0) {
                uyari("Silinebilir Pist Yok", "Dolu pistler silinemez. Önce pisti boşaltın.");
                return;
            }
            String[] secenekler = new String[adet];
            int j = 0;
            for (int i = 0; i < kule.pistSayisi(); i++) {
                Pist p = kule.pistGetir(i);
                if (p != null && p.durum != PistDurumu.DOLU) {
                    secenekler[j++] = p.pistNo + " - " + p.pistKodu + " (" + p.durum.getLabel() + ")";
                }
            }
            ChoiceDialog<String> d = new ChoiceDialog<>(secenekler[0], secenekler);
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
                oturum, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Kontrol Kulesi", altBaslik, icerik, pistSilBtn, pistEkleBtn);
    }

    private static VBox pistKartiOlustur(
            Pist p,
            PistVeDiziler kule,
            UcusBagliListe ucusListesi,
            DinamikDizi<String[]> olayGunlugu,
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
            //   bolunmez bosluk: dar kartta satir "TK2000 ·" ile "ESB → IST" arasinda kirilir, rota bolunmez
            bilgi = (u == null) ? p.aktifUcusKodu
                    : p.aktifUcusKodu + " · " + sehirKodu(u.kalkisYeri) + " → " + sehirKodu(u.varisYeri);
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

        // Dar kartta ucus kodu ve rota "..." ile kesilmesin: yazi alt satira gecer, buton daralmaz
        VBox bilgiKutu = new VBox(2, lbl(bilgiAd, "kucuk-soluk"), sarili(lbl(bilgi, "kalin", "kucuk")));
        aksiyonBtn.setMinWidth(Region.USE_PREF_SIZE);
        HBox alt = satir(8, buyut(bilgiKutu), aksiyonBtn);
        VBox v = kart(ust, serit, alt);
        v.setSpacing(12);
        return v;
    }

    // Uzun yazi kesilmek yerine alt satira gecsin
    private static Label sarili(Label l) {
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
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

    private static void olayEkle(DinamikDizi<String[]> gunluk, String baslik, String alt, String renk, String ikon) {
        String saat = LocalTime.now().format(SAAT_FMT);
        gunluk.ekle(new String[]{saat, baslik, alt, renk, ikon});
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