package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.UcusKurallari;
import airbridge.datastructures.DinamikDizi;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.AgacNode;
import airbridge.model.Oturum;
import airbridge.model.UcusNode;
import java.util.Locale;
import java.util.function.IntConsumer;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;

public final class SorgulamaEkrani {
    private SorgulamaEkrani() {
    }

    // BST cizimi icin bir dugumun derinligi (satir) ve in-order sirasi (sutun)
    private static class DugumYeri {
        AgacNode dugum;
        int derinlik;
        int sira;

        DugumYeri(AgacNode dugum, int derinlik, int sira) {
            this.dugum = dugum;
            this.derinlik = derinlik;
            this.sira = sira;
        }
    }

    public static Parent olustur(
            UcusBagliListe ucusListesi,
            UcusHashTable ucusHashTablosu,
            PistVeDiziler kule,
            int kuyrukSayisi,
            Oturum oturum,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap) {

        // once say, sonra diziye doldur (bagli listedeki sira korunur)
        int ucusSayisi = 0;
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            ucusSayisi++;
            g = g.next;
        }
        UcusNode[] tumUcuslar = new UcusNode[ucusSayisi];
        g = ucusListesi.getHead();
        for (int i = 0; i < ucusSayisi; i++) {
            tumUcuslar[i] = g;
            g = g.next;
        }

        VBox hash = hashKarti(tumUcuslar, ucusHashTablosu);
        genislik(hash, 440);

        VBox bst = bstKarti(tumUcuslar);
        buyut(bst);

        HBox ust = new HBox(20, hash, bst);
        dikeyBuyut(ust);

        VBox rota = rotaKarti(tumUcuslar, kule);
        VBox icerik = new VBox(20, ust, rota);

        Button tumUcuslarBtn = btn("Uçuş Listesi", Ikon.SIRALA, "btn-ikincil");
        tumUcuslarBtn.setOnAction(e -> sayfaSec.accept(1));

        return kabuk(4, tumUcuslar.length, kuyrukSayisi,
                oturum, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Sorgulama & Sıralama", "Hash tablosu, ikili arama ağacı ve rota filtresi",
                icerik, tumUcuslarBtn);
    }

    // zincirdeki kodun 0'dan baslayan sirasi, yoksa -1 (dogrusal arama)
    private static int zincirdeSira(String[] zincir, String kod) {
        for (int i = 0; i < zincir.length; i++) {
            if (zincir[i].equals(kod)) {
                return i;
            }
        }
        return -1;
    }

    // kodun gercek tablodaki kovasi, yoksa -1. Hash fonksiyonu ekranda kopyalanmaz,
    // kovalar tablonun kendisinden okunur (yeniden boyutlanma sonrasi da dogru kalir)
    private static int kovaBul(UcusHashTable tablo, String kod) {
        for (int i = 0; i < tablo.kovaSayisi(); i++) {
            if (zincirdeSira(tablo.zincirKodlari(i), kod) != -1) {
                return i;
            }
        }
        return -1;
    }

    private static VBox hashKarti(UcusNode[] ucuslar, UcusHashTable tablo) {
        int kovaSayisi = tablo.kovaSayisi();

        TextField aramaTf = new TextField(ucuslar.length == 0 ? "" : ucuslar[0].ucusKodu);
        aramaTf.setPromptText("Uçuş kodu (örn. TK2026)");
        Button araBtn = btn("Ara", Ikon.ARA, "btn-ana");
        HBox aramaSatiri = satir(10, buyut(alan(Ikon.DIYEZ, aramaTf)), araBtn);

        VBox sonucKapsayici = new VBox(8);
        VBox kovaKapsayici = new VBox();

        Runnable araVeCiz = () -> {
            sonucKapsayici.getChildren().clear();
            kovaKapsayici.getChildren().clear();

            String aranan = aramaTf.getText() == null ? "" : aramaTf.getText().trim().toUpperCase(Locale.ROOT);
            UcusNode bulunan = aranan.isEmpty() ? null : tablo.ara(aranan);
            int hedef = bulunan == null ? -1 : kovaBul(tablo, bulunan.ucusKodu);

            if (bulunan != null) {
                HBox sonuc = satir(12, havayoluRozeti(bulunan, 36),
                        new VBox(2,
                                lbl(bulunan.ucusKodu + "  ·  " + sehirKodu(bulunan.kalkisYeri) + " → " + sehirKodu(bulunan.varisYeri), "kalin"),
                                lbl(bulunan.havayolu + " · " + bulunan.kalkisSaati + " – " + bulunan.varisSaati + " · " + bulunan.ucakId, "kucuk-soluk")),
                        esnek(), pill(bulunan.durum));
                sonuc.getStyleClass().add("sonuc-kutu");
                sonucKapsayici.getChildren().add(sonuc);

                int karsilastirma = Math.max(1, zincirdeSira(tablo.zincirKodlari(hedef), bulunan.ucusKodu) + 1);
                HBox hesap = satir(8, Ikon.of(Ikon.BILGI, 14, "ikon-mavi"),
                        lbl("hash(\"" + aranan + "\") % " + kovaSayisi + " = " + hedef
                                + "  ·  " + karsilastirma + " karşılaştırma", "mono", "kucuk"));
                sonucKapsayici.getChildren().add(hesap);
            } else if (!aranan.isEmpty()) {
                HBox bulunamadi = satir(8, Ikon.of(Ikon.HATA, 14, "ikon-hata"),
                        lbl("\"" + aranan + "\" hash tablosunda bulunamadı.", "alan-hata-yazi"));
                sonucKapsayici.getChildren().add(bulunamadi);
            } else {
                sonucKapsayici.getChildren().add(lbl("Aramak için bir uçuş kodu yazın.", "kucuk-soluk"));
            }

            GridPane kovaIzgara = new GridPane();
            kovaIzgara.setHgap(10);
            kovaIzgara.setVgap(3);
            int yari = (kovaSayisi + 1) / 2;
            for (int i = 0; i < kovaSayisi; i++) {
                HBox satirK = satir(6, lbl(String.format("%02d", i), "kova-no",
                        i == hedef ? "kova-no-hedef" : "kova-no-x"));
                // gercek zincir sirasi: tablo yeni kaydi basa ekler
                String[] zincir = tablo.zincirKodlari(i);
                if (zincir.length == 0) {
                    satirK.getChildren().add(lbl("∅", "kova-bos"));
                } else {
                    for (int j = 0; j < zincir.length; j++) {
                        String kod = zincir[j];
                        if (j > 0) {
                            satirK.getChildren().add(lbl("→", "kova-ok"));
                        }
                        satirK.getChildren().add(lbl(kod, "kova-dugum",
                                kod.equals(aranan) ? "kova-dugum-hedef" : "kova-dugum-x"));
                    }
                }
                satirK.getStyleClass().add("kova-satir");
                if (i == hedef) {
                    satirK.getStyleClass().add("kova-satir-hedef");
                }
                kovaIzgara.add(satirK, i / yari, i % yari);
            }
            ColumnConstraints c1 = new ColumnConstraints();
            c1.setPercentWidth(50);
            ColumnConstraints c2 = new ColumnConstraints();
            c2.setPercentWidth(50);
            kovaIzgara.getColumnConstraints().addAll(c1, c2);

            ScrollPane kovaScroll = new ScrollPane(kovaIzgara);
            kovaScroll.setFitToWidth(true);
            kovaScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
            kovaScroll.setPrefViewportHeight(225);
            // kisa pencerede (1180x712) alan 3 satira iniyordu; en az ~6 kova gorunsun, gerekirse sayfa kayar
            kovaScroll.setMinHeight(160);
            kovaKapsayici.getChildren().add(kovaScroll);
        };

        araBtn.setOnAction(e -> araVeCiz.run());
        aramaTf.setOnAction(e -> araVeCiz.run());
        araVeCiz.run();

        double doluluk = (double) tablo.ucusSayisi() / kovaSayisi;
        HBox istat = satir(14,
                lbl(kovaSayisi + " kova", "kucuk-soluk"),
                lbl(tablo.ucusSayisi() + " kayıt", "kucuk-soluk"),
                lbl(String.format(Locale.US, "doluluk %.2f / 0.75", doluluk), "kucuk-soluk"),
                esnek(), rozet("Ortalama O(1)", "iyi"));

        VBox v = kart(kartBaslik("Hash Tablosu ile Arama", "Ayrı zincirleme · uçuş koduna göre"),
                aramaSatiri, sonucKapsayici, kovaKapsayici, esnek(), istat);
        v.setSpacing(10);
        return v;
    }

    private static VBox bstKarti(UcusNode[] ucuslar) {
        UcusAgaci agacVeri = new UcusAgaci();
        for (UcusNode u : ucuslar) {
            agacVeri.ekle(u);
        }
        AgacNode kok = agacVeri.getKok();

        if (kok == null) {
            StackPane bos = new StackPane(lbl("BST oluşturmak için önce en az bir uçuş ekleyin.", "kucuk-soluk"));
            bos.getStyleClass().add("agac-kutu");
            dikeyBuyut(bos);
            return kart(kartBaslik("İkili Arama Ağacı (BST)", "Tarih ve kalkış saatine göre · 0 düğüm"), bos);
        }

        // in-order sirada her dugum + derinligi + sirasi; konumlar buradan okunur
        DinamikDizi<DugumYeri> sirali = new DinamikDizi<>();
        inorderTopla(kok, 0, sirali);

        int enDerin = 0;
        for (int i = 0; i < sirali.boyut(); i++) {
            enDerin = Math.max(enDerin, sirali.getir(i).derinlik);
        }
        int yukseklik = enDerin + 1;
        int n = sirali.boyut();
        int dengeliYukseklik = (int) Math.floor(Math.log(n) / Math.log(2)) + 1;

        double nodeW = 64;
        double nodeH = 40;
        double gen = Math.max(520, n * 70.0);
        double dx = (n == 1) ? 0 : (gen - nodeW - 20) / (n - 1);
        double dy = 48;

        Pane agac = new Pane();
        double toplamYuk = (yukseklik - 1) * dy + nodeH + 12;
        agac.setMinSize(gen, toplamYuk);
        agac.setPrefSize(gen, toplamYuk);

        Group kenarlar = new Group();
        Group dugumler = new Group();

        for (int i = 0; i < sirali.boyut(); i++) {
            DugumYeri yer = sirali.getir(i);
            AgacNode d = yer.dugum;
            double x = (n == 1) ? (gen - nodeW) / 2 : 10 + yer.sira * dx;
            double y = 8 + yer.derinlik * dy;

            for (AgacNode c : new AgacNode[]{d.sol, d.sag}) {
                if (c != null) {
                    DugumYeri cYer = yerBul(sirali, c);
                    double cx = (n == 1) ? (gen - nodeW) / 2 : 10 + cYer.sira * dx;
                    double cy = 8 + cYer.derinlik * dy;
                    Line l = new Line(x + nodeW / 2, y + nodeH / 2, cx + nodeW / 2, cy + nodeH / 2);
                    l.getStyleClass().add("agac-kenar");
                    kenarlar.getChildren().add(l);
                }
            }

            VBox kutu = new VBox(0, lbl(d.ucus.kalkisSaati, "agac-saat"), lbl(d.ucus.ucusKodu, "agac-kod"));
            kutu.setAlignment(Pos.CENTER);
            kutu.getStyleClass().add("agac-dugum");
            if (d == kok) {
                kutu.getStyleClass().add("agac-kok");
            }
            kutu.setPrefSize(nodeW, nodeH);
            kutu.setMinSize(nodeW, nodeH);
            kutu.setMaxSize(nodeW, nodeH);
            kutu.relocate(x, y);
            // kutuya yalniz saat + kod sigar; tarih ustune gelince gorunur
            Tooltip.install(kutu, new Tooltip(d.ucus.tarih));

            StackPane no = sinif(new StackPane(lbl(String.valueOf(yer.sira + 1))), "agac-sira");
            no.relocate(x + nodeW - 10, y - 6);
            dugumler.getChildren().addAll(kutu, no);
        }

        agac.getChildren().addAll(kenarlar, dugumler);

        double kokX = (n == 1) ? (gen - nodeW) / 2 : 10 + yerBul(sirali, kok).sira * dx;
        Label kokEtiket = lbl("kök", "agac-not");
        kokEtiket.relocate(kokX + nodeW + 6, 16);
        agac.getChildren().add(kokEtiket);

        ScrollPane agacScroll = new ScrollPane(new StackPane(agac));
        agacScroll.setFitToWidth(true);
        agacScroll.setFitToHeight(true);
        agacScroll.getStyleClass().add("agac-kutu");
        agacScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        dikeyBuyut(agacScroll);

        HBox inorderSatir = satir(4);
        for (int i = 0; i < sirali.boyut(); i++) {
            if (i > 0) {
                inorderSatir.getChildren().add(lbl("›", "kova-ok"));
            }
            UcusNode u = sirali.getir(i).dugum.ucus;
            inorderSatir.getChildren().add(lbl(kisaTarih(u.tarih) + " " + u.kalkisSaati + " (" + u.ucusKodu + ")", "inorder-cip"));
        }
        ScrollPane inorderScroll = new ScrollPane(inorderSatir);
        inorderScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        inorderScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        inorderScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        inorderScroll.setMinHeight(34);

        VBox inorderKutu = new VBox(6,
                lbl("IN-ORDER GEZİNME  (sol → kök → sağ)  =  ZAMANA GÖRE SIRALI LİSTE", "dugum-etiket"),
                inorderScroll);

        VBox v = kart(
                kartBaslik("İkili Arama Ağacı (BST)", "Tarih ve kalkış saatine göre · " + n + " düğüm",
                        rozet("Yükseklik " + yukseklik + " / optimal " + dengeliYukseklik,
                                yukseklik > dengeliYukseklik + 1 ? "uyari" : "iyi")),
                agacScroll, inorderKutu);
        v.setSpacing(12);
        return v;
    }

    // "08.12.2026" -> "08.12"; bozuk tarih (yuklemede tolere edilir) "--.--" gorunur
    private static String kisaTarih(String tarih) {
        String t = UcusKurallari.tarihNormalle(tarih);
        return t == null ? "--.--" : t.substring(0, 5);
    }

    // in-order gezinme: sol -> kok -> sag; listeye eklenme sirasi = dugumun sutun sirasi
    private static void inorderTopla(AgacNode d, int der, DinamikDizi<DugumYeri> liste) {
        if (d == null) return;
        inorderTopla(d.sol, der + 1, liste);
        liste.ekle(new DugumYeri(d, der, liste.boyut()));
        inorderTopla(d.sag, der + 1, liste);
    }

    // dugumun yerini dogrusal arar; ayni icerikli iki dugum karismasin diye == ile (referans)
    private static DugumYeri yerBul(DinamikDizi<DugumYeri> liste, AgacNode d) {
        for (int i = 0; i < liste.boyut(); i++) {
            if (liste.getir(i).dugum == d) {
                return liste.getir(i);
            }
        }
        return null;
    }

    // ekleme sirasini koruyarak tekrarsiz ekler (secenek listesi kisa, dogrusal arama yeter)
    private static void tekrarsizEkle(DinamikDizi<String> liste, String deger) {
        for (int i = 0; i < liste.boyut(); i++) {
            if (liste.getir(i).equals(deger)) {
                return;
            }
        }
        liste.ekle(deger);
    }

    private static VBox rotaKarti(UcusNode[] ucuslar, PistVeDiziler kule) {
        DinamikDizi<String> sehirler = new DinamikDizi<>();
        tekrarsizEkle(sehirler, "Tüm şehirler");
        for (String s : kule.getSehirler()) tekrarsizEkle(sehirler, s);
        for (UcusNode u : ucuslar) {
            if (u.kalkisYeri != null) tekrarsizEkle(sehirler, u.kalkisYeri);
            if (u.varisYeri != null) tekrarsizEkle(sehirler, u.varisYeri);
        }
        String[] secenekler = new String[sehirler.boyut()];
        for (int i = 0; i < secenekler.length; i++) {
            secenekler[i] = sehirler.getir(i);
        }

        ComboBox<String> kalkisCb = secim(secenekler);
        ComboBox<String> varisCb = secim(secenekler);
        Button degistirBtn = ikonBtn(Ikon.DEGISTIR, "ikon-btn-kucuk");
        Button araBtn = btn("Ara", Ikon.ARA, "btn-ana");

        Label altBaslikLbl = lbl("Rota filtresini seçip arayın", "kart-alt");
        Label sonucSayiRozet = rozet("0 sonuç", "notr");

        HBox sonuclar = new HBox(14);
        ScrollPane sonucScroll = new ScrollPane(sonuclar);
        sonucScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sonucScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sonucScroll.setFitToHeight(true);
        sonucScroll.setMinHeight(74);
        sonucScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        Runnable rotaAra = () -> {
            sonuclar.getChildren().clear();
            String k = kalkisCb.getValue();
            String v = varisCb.getValue();
            int adet = 0;

            for (UcusNode u : ucuslar) {
                boolean kUygun = k == null || k.equals("Tüm şehirler") || u.kalkisYeri.equalsIgnoreCase(k);
                boolean vUygun = v == null || v.equals("Tüm şehirler") || u.varisYeri.equalsIgnoreCase(v);
                if (kUygun && vUygun) {
                    adet++;
                    HBox kart = satir(12, havayoluRozeti(u, 38),
                            new VBox(3,
                                    lbl(sehirKodu(u.kalkisYeri) + " → " + sehirKodu(u.varisYeri) + "   ·   " + u.ucusKodu, "sonuc-rota"),
                                    lbl(u.kalkisSaati + " – " + u.varisSaati + "  ·  " + sehirAdi(u.kalkisYeri) + " – " + sehirAdi(u.varisYeri), "kucuk-soluk")),
                            esnek(), pill(u.durum));
                    kart.getStyleClass().add("sonuc-kart");
                    kart.setMinWidth(300);
                    sonuclar.getChildren().add(kart);
                }
            }

            if (adet == 0) {
                sonuclar.getChildren().add(lbl("Seçilen rotaya uygun uçuş bulunamadı.", "kucuk-soluk"));
            }
            altBaslikLbl.setText(adet + " uygun uçuş listelendi");
            sonucSayiRozet.setText(adet + " sonuç");
        };

        degistirBtn.setOnAction(e -> {
            String k = kalkisCb.getValue();
            kalkisCb.setValue(varisCb.getValue());
            varisCb.setValue(k);
            rotaAra.run();
        });
        araBtn.setOnAction(e -> rotaAra.run());
        rotaAra.run();

        // dar pencerede alan etiketleri kesilmesin; sagdaki ipucu yazisi iki satira iner
        Label kalkisLbl = lbl("Kalkış", "alan-etiket");
        kalkisLbl.setMinWidth(Region.USE_PREF_SIZE);
        Label varisLbl = lbl("Varış", "alan-etiket");
        varisLbl.setMinWidth(Region.USE_PREF_SIZE);
        Label ipucuLbl = lbl("Büyük/küçük harf duyarsız eşleşme", "kucuk-soluk");
        ipucuLbl.setWrapText(true);
        ipucuLbl.setMinHeight(Region.USE_PREF_SIZE);
        HBox filtre = satir(10,
                kalkisLbl, genislik(kalkisCb, 210),
                degistirBtn,
                varisLbl, genislik(varisCb, 210),
                araBtn, esnek(),
                ipucuLbl);

        VBox baslikSol = new VBox(3, lbl("Rota Arama", "kart-baslik"), altBaslikLbl);
        HBox baslikSatir = satir(10, baslikSol, esnek(), sonucSayiRozet);
        return kart(baslikSatir, filtre, sonucScroll);
    }
}