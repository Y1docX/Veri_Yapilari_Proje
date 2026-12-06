package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusAgaci;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.AgacNode;
import airbridge.model.UcusNode;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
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

    public static Parent olustur(
            UcusBagliListe ucusListesi,
            UcusHashTable ucusHashTablosu,
            PistVeDiziler kule,
            int kuyrukSayisi,
            String aktifKullanici,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap) {

        List<UcusNode> tumUcuslar = new ArrayList<>();
        UcusNode g = ucusListesi.getHead();
        while (g != null) {
            tumUcuslar.add(g);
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

        return kabuk(4, tumUcuslar.size(), kuyrukSayisi,
                aktifKullanici, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Sorgulama & Sıralama", "Hash tablosu, ikili arama ağacı ve rota filtresi",
                icerik, tumUcuslarBtn);
    }

    private static int hashHesapla(String kod, int kova) {
        int toplam = 0;
        for (int i = 0; i < kod.length(); i++) {
            toplam = (toplam * 31 + kod.charAt(i)) % kova;
        }
        return toplam;
    }

    private static VBox hashKarti(List<UcusNode> ucuslar, UcusHashTable tablo) {
        int kovaSayisi = Math.max(8, tablo.kovaSayisi());
        List<List<String>> kovalar = new ArrayList<>();
        for (int i = 0; i < kovaSayisi; i++) {
            kovalar.add(new ArrayList<>());
        }
        for (UcusNode u : ucuslar) {
            kovalar.get(hashHesapla(u.ucusKodu, kovaSayisi)).add(0, u.ucusKodu);
        }

        TextField aramaTf = new TextField(ucuslar.isEmpty() ? "" : ucuslar.get(0).ucusKodu);
        aramaTf.setPromptText("Uçuş kodu (örn. TK2026)");
        Button araBtn = btn("Ara", Ikon.ARA, "btn-ana");
        HBox aramaSatiri = satir(10, buyut(alan(Ikon.DIYEZ, aramaTf)), araBtn);

        VBox sonucKapsayici = new VBox(8);
        VBox kovaKapsayici = new VBox();

        Runnable araVeCiz = () -> {
            sonucKapsayici.getChildren().clear();
            kovaKapsayici.getChildren().clear();

            String aranan = aramaTf.getText() == null ? "" : aramaTf.getText().trim().toUpperCase(Locale.ROOT);
            int hedef = aranan.isEmpty() ? -1 : hashHesapla(aranan, kovaSayisi);
            UcusNode bulunan = aranan.isEmpty() ? null : tablo.ara(aranan);

            if (bulunan != null) {
                HBox sonuc = satir(12, havayoluRozeti(bulunan, 36),
                        new VBox(2,
                                lbl(bulunan.ucusKodu + "  ·  " + sehirKodu(bulunan.kalkisYeri) + " → " + sehirKodu(bulunan.varisYeri), "kalin"),
                                lbl(bulunan.havayolu + " · " + bulunan.kalkisSaati + " – " + bulunan.varisSaati + " · " + bulunan.ucakId, "kucuk-soluk")),
                        esnek(), pill(bulunan.durum));
                sonuc.getStyleClass().add("sonuc-kutu");
                sonucKapsayici.getChildren().add(sonuc);

                int karsilastirma = Math.max(1, kovalar.get(hedef).indexOf(bulunan.ucusKodu) + 1);
                HBox hesap = satir(8, Ikon.of(Ikon.BILGI, 14, "ikon-mavi"),
                        lbl("hash(\"" + aranan + "\") % " + kovaSayisi + " = " + hedef
                                + "  ·  " + karsilastirma + " karşılaştırma", "mono", "kucuk"));
                sonucKapsayici.getChildren().add(hesap);
            } else if (!aranan.isEmpty()) {
                HBox bulunamadi = satir(8, Ikon.of(Ikon.HATA, 14, "ikon-hata"),
                        lbl("\"" + aranan + "\" hash tablosunda bulunamadı (kova " + hedef + ").", "alan-hata-yazi"));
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
                if (kovalar.get(i).isEmpty()) {
                    satirK.getChildren().add(lbl("∅", "kova-bos"));
                } else {
                    boolean ilk = true;
                    for (String kod : kovalar.get(i)) {
                        if (!ilk) {
                            satirK.getChildren().add(lbl("→", "kova-ok"));
                        }
                        satirK.getChildren().add(lbl(kod, "kova-dugum",
                                kod.equals(aranan) ? "kova-dugum-hedef" : "kova-dugum-x"));
                        ilk = false;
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

    private static VBox bstKarti(List<UcusNode> ucuslar) {
        UcusAgaci agacVeri = new UcusAgaci();
        for (UcusNode u : ucuslar) {
            agacVeri.ekle(u);
        }
        AgacNode kok = agacVeri.getKok();

        if (kok == null) {
            StackPane bos = new StackPane(lbl("BST oluşturmak için önce en az bir uçuş ekleyin.", "kucuk-soluk"));
            bos.getStyleClass().add("agac-kutu");
            dikeyBuyut(bos);
            return kart(kartBaslik("İkili Arama Ağacı (BST)", "Kalkış saatine göre · 0 düğüm"), bos);
        }

        List<AgacNode> sirali = new ArrayList<>();
        Map<AgacNode, Integer> derinlikMap = new IdentityHashMap<>();
        Map<AgacNode, Integer> siraMap = new IdentityHashMap<>();
        inorderTopla(kok, 0, sirali, derinlikMap);
        for (int i = 0; i < sirali.size(); i++) {
            siraMap.put(sirali.get(i), i);
        }

        int yukseklik = derinlikMap.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        int n = sirali.size();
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

        for (AgacNode d : sirali) {
            double x = (n == 1) ? (gen - nodeW) / 2 : 10 + siraMap.get(d) * dx;
            double y = 8 + derinlikMap.get(d) * dy;

            for (AgacNode c : new AgacNode[]{d.sol, d.sag}) {
                if (c != null) {
                    double cx = (n == 1) ? (gen - nodeW) / 2 : 10 + siraMap.get(c) * dx;
                    double cy = 8 + derinlikMap.get(c) * dy;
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

            StackPane no = sinif(new StackPane(lbl(String.valueOf(siraMap.get(d) + 1))), "agac-sira");
            no.relocate(x + nodeW - 10, y - 6);
            dugumler.getChildren().addAll(kutu, no);
        }

        agac.getChildren().addAll(kenarlar, dugumler);

        double kokX = (n == 1) ? (gen - nodeW) / 2 : 10 + siraMap.get(kok) * dx;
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
        for (int i = 0; i < sirali.size(); i++) {
            if (i > 0) {
                inorderSatir.getChildren().add(lbl("›", "kova-ok"));
            }
            inorderSatir.getChildren().add(lbl(sirali.get(i).ucus.kalkisSaati + " (" + sirali.get(i).ucus.ucusKodu + ")", "inorder-cip"));
        }
        ScrollPane inorderScroll = new ScrollPane(inorderSatir);
        inorderScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        inorderScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        inorderScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        inorderScroll.setMinHeight(34);

        VBox inorderKutu = new VBox(6,
                lbl("IN-ORDER GEZİNME  (sol → kök → sağ)  =  SAATE GÖRE SIRALI LİSTE", "dugum-etiket"),
                inorderScroll);

        VBox v = kart(
                kartBaslik("İkili Arama Ağacı (BST)", "Kalkış saatine göre · " + n + " düğüm",
                        rozet("Yükseklik " + yukseklik + " / optimal " + dengeliYukseklik,
                                yukseklik > dengeliYukseklik + 1 ? "uyari" : "iyi")),
                agacScroll, inorderKutu);
        v.setSpacing(12);
        return v;
    }

    private static void inorderTopla(AgacNode d, int der, List<AgacNode> liste, Map<AgacNode, Integer> derinlik) {
        if (d == null) return;
        derinlik.put(d, der);
        inorderTopla(d.sol, der + 1, liste, derinlik);
        liste.add(d);
        inorderTopla(d.sag, der + 1, liste, derinlik);
    }

    private static VBox rotaKarti(List<UcusNode> ucuslar, PistVeDiziler kule) {
        Set<String> sehirSet = new LinkedHashSet<>();
        sehirSet.add("Tüm şehirler");
        for (String s : kule.getSehirler()) sehirSet.add(s);
        for (UcusNode u : ucuslar) {
            if (u.kalkisYeri != null) sehirSet.add(u.kalkisYeri);
            if (u.varisYeri != null) sehirSet.add(u.varisYeri);
        }
        String[] secenekler = sehirSet.toArray(new String[0]);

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

        HBox filtre = satir(10,
                lbl("Kalkış", "alan-etiket"), genislik(kalkisCb, 210),
                degistirBtn,
                lbl("Varış", "alan-etiket"), genislik(varisCb, 210),
                araBtn, esnek(),
                lbl("Büyük/küçük harf duyarsız eşleşme", "kucuk-soluk"));

        VBox baslikSol = new VBox(3, lbl("Rota Arama", "kart-baslik"), altBaslikLbl);
        HBox baslikSatir = satir(10, baslikSol, esnek(), sonucSayiRozet);
        return kart(baslikSatir, filtre, sonucScroll);
    }
}