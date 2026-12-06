package tasarim;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.StringConverter;

// Tekrar kullanilan arayuz parcalari: kart, rozet, buton, alan, kenar cubugu, ust cubuk
final class B {
    private B() {
    }

    static Label lbl(String metin, String... sinif) {
        Label l = new Label(metin);
        l.getStyleClass().addAll(sinif);
        return l;
    }

    static Region esnek() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    static HBox satir(double bosluk, Node... cocuklar) {
        HBox h = new HBox(bosluk, cocuklar);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    static VBox sutun(double bosluk, Node... cocuklar) {
        return new VBox(bosluk, cocuklar);
    }

    static <T extends Node> T sinif(T n, String... s) {
        n.getStyleClass().addAll(s);
        return n;
    }

    static <T extends Region> T genislik(T r, double g) {
        r.setMinWidth(g);
        r.setPrefWidth(g);
        r.setMaxWidth(g);
        return r;
    }

    static <T extends Node> T buyut(T n) {
        HBox.setHgrow(n, Priority.ALWAYS);
        if (n instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
        return n;
    }

    static <T extends Node> T dikeyBuyut(T n) {
        VBox.setVgrow(n, Priority.ALWAYS);
        if (n instanceof Region r) {
            r.setMaxHeight(Double.MAX_VALUE);
        }
        return n;
    }

    static VBox kart(Node... cocuklar) {
        VBox v = new VBox(16, cocuklar);
        v.getStyleClass().add("kart");
        return v;
    }

    static HBox kartBaslik(String baslik, String alt, Node... sag) {
        VBox t = new VBox(3, lbl(baslik, "kart-baslik"));
        if (alt != null) {
            t.getChildren().add(lbl(alt, "kart-alt"));
        }
        HBox h = satir(10, t, esnek());
        h.getChildren().addAll(sag);
        return h;
    }

    static HBox pill(String metin, String tur) {
        Circle c = new Circle(3.5);
        c.getStyleClass().add("pill-dot");
        HBox h = new HBox(6, c, lbl(metin));
        h.getStyleClass().addAll("pill", "pill-" + tur);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setMaxWidth(Region.USE_PREF_SIZE);
        h.setMinWidth(Region.USE_PREF_SIZE);
        h.setMaxHeight(Region.USE_PREF_SIZE);
        return h;
    }

    static HBox pill(Veri.Durum d) {
        return pill(d.etiket, d.css);
    }

    static Label rozet(String metin, String tur) {
        Label l = lbl(metin, "rozet", "rozet-" + tur);
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    static Button btn(String metin, String ikon, String... sinif) {
        Button b = new Button(metin);
        b.getStyleClass().add("btn");
        b.getStyleClass().addAll(sinif);
        if (ikon != null) {
            b.setGraphic(Ikon.of(ikon, 16));
        }
        if (b.getStyleClass().contains("btn-hayalet")) {
            b.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        }
        b.setFocusTraversable(false);
        b.setMinWidth(Region.USE_PREF_SIZE);
        return b;
    }

    static Button ikonBtn(String ikon, String... sinif) {
        Button b = new Button();
        b.getStyleClass().add("ikon-btn");
        b.getStyleClass().addAll(sinif);
        b.setGraphic(Ikon.of(ikon, 18));
        b.setFocusTraversable(false);
        return b;
    }

    static HBox alan(String ikon, String ipucu, String deger, String... sinif) {
        TextField tf = new TextField(deger);
        tf.setPromptText(ipucu);
        tf.setFocusTraversable(false);
        HBox.setHgrow(tf, Priority.ALWAYS);
        HBox h = new HBox(8);
        h.getStyleClass().add("alan");
        h.getStyleClass().addAll(sinif);
        h.setAlignment(Pos.CENTER_LEFT);
        if (ikon != null) {
            h.getChildren().add(Ikon.of(ikon, 16));
        }
        h.getChildren().add(tf);
        return h;
    }

    static VBox formAlani(String etiket, Node kontrol) {
        VBox v = new VBox(6, lbl(etiket, "alan-etiket"), kontrol);
        return v;
    }

    static VBox formAlani(String etiket, Node kontrol, String ipucu, boolean hata) {
        VBox v = formAlani(etiket, kontrol);
        HBox alt = satir(5);
        if (hata) {
            alt.getChildren().add(Ikon.of(Ikon.HATA, 13, "ikon-hata"));
        }
        alt.getChildren().add(lbl(ipucu, hata ? "alan-hata-yazi" : "alan-ipucu"));
        v.getChildren().add(alt);
        return v;
    }

    static ComboBox<String> secim(String deger) {
        ComboBox<String> c = new ComboBox<>();
        c.getItems().add(deger);
        c.setValue(deger);
        c.setFocusTraversable(false);
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    static DatePicker tarih(LocalDate gun) {
        DatePicker d = new DatePicker(gun);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        d.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate t) {
                return t == null ? "" : f.format(t);
            }

            @Override
            public LocalDate fromString(String s) {
                return LocalDate.parse(s, f);
            }
        });
        d.setFocusTraversable(false);
        d.setMaxWidth(Double.MAX_VALUE);
        return d;
    }

    static StackPane avatar(String harf, String renk, double boyut) {
        StackPane s = new StackPane(lbl(harf));
        s.getStyleClass().addAll("avatar", renk);
        s.setMinSize(boyut, boyut);
        s.setPrefSize(boyut, boyut);
        s.setMaxSize(boyut, boyut);
        return s;
    }

    static int avatarRenk(String ad) {
        return Math.floorMod(ad.hashCode(), 6);
    }

    static StackPane havayoluRozeti(Veri.Ucus u, double boyut) {
        String renk = switch (u.havayolu()) {
            case "Türk Hava Yolları" -> "hy-thy";
            case "Pegasus" -> "hy-pgs";
            case "AJet" -> "hy-ajet";
            default -> "hy-sun";
        };
        String kisa = u.kod().substring(0, 2);
        StackPane s = new StackPane(lbl(kisa));
        s.getStyleClass().addAll("hy-rozet", renk);
        s.setMinSize(boyut, boyut);
        s.setPrefSize(boyut, boyut);
        s.setMaxSize(boyut, boyut);
        return s;
    }

    // Doluluk cubugu: gri iz ustune oran kadar dolu kisim
    static StackPane cubuk(double oran, double gen, String tur) {
        Region iz = sinif(new Region(), "bar-iz");
        iz.setPrefSize(gen, 6);
        iz.setMaxSize(gen, 6);
        Region dolu = sinif(new Region(), "bar-dolu", "bar-" + tur);
        dolu.setPrefSize(Math.max(6, gen * oran), 6);
        dolu.setMaxSize(Math.max(6, gen * oran), 6);
        StackPane s = new StackPane(iz, dolu);
        s.setAlignment(Pos.CENTER_LEFT);
        s.setMaxWidth(gen);
        s.setPrefWidth(gen);
        return s;
    }

    static String dolulukTuru(double oran) {
        return oran >= 0.9 ? "yuksek" : oran >= 0.75 ? "orta" : "normal";
    }

    static HBox cip(String metin, String sayi, boolean aktif) {
        HBox h = satir(8, lbl(metin));
        if (sayi != null) {
            h.getChildren().add(lbl(sayi, "cip-sayi"));
        }
        h.getStyleClass().add("cip");
        if (aktif) {
            h.getStyleClass().add("cip-aktif");
        }
        h.setMaxWidth(Region.USE_PREF_SIZE);
        return h;
    }

    static HBox segment(int aktif, String[] adlar, String[] ikonlar) {
        HBox h = new HBox(2);
        h.getStyleClass().add("segment");
        h.setMaxWidth(Region.USE_PREF_SIZE);
        for (int i = 0; i < adlar.length; i++) {
            HBox item = satir(6);
            if (ikonlar != null && ikonlar[i] != null) {
                item.getChildren().add(Ikon.of(ikonlar[i], 14));
            }
            item.getChildren().add(lbl(adlar[i]));
            item.getStyleClass().add("segment-item");
            if (i == aktif) {
                item.getStyleClass().add("segment-aktif");
            }
            h.getChildren().add(item);
        }
        return h;
    }

    static Region ayirici() {
        Region r = sinif(new Region(), "ayirici");
        r.setMinHeight(1);
        r.setPrefHeight(1);
        r.setMaxHeight(1);
        return r;
    }

    static <T> TableColumn<T, T> kolon(String ad, double gen, Function<T, Node> cizici) {
        TableColumn<T, T> k = new TableColumn<>(ad);
        k.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        k.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(T oge, boolean bos) {
                super.updateItem(oge, bos);
                setText(null);
                Node n = bos || oge == null ? null : cizici.apply(oge);
                if (n instanceof Region r) {
                    r.setMaxHeight(Region.USE_PREF_SIZE);
                }
                setGraphic(n);
            }
        });
        k.setPrefWidth(gen);
        k.setSortable(false);
        k.setReorderable(false);
        k.setResizable(false);
        return k;
    }

    // ---------- Uygulama kabugu ----------

    static final String[][] MENU = {
            {Ikon.PANO, "Genel Bakış", null},
            {Ikon.UCAK, "Uçuş Operasyon", "8"},
            {Ikon.KULE, "Kontrol Kulesi", "3"},
            {Ikon.YOLCU, "Yolcu İşlemleri", null},
            {Ikon.AGAC, "Sorgulama & Sıralama", null},
    };

    static VBox kenarCubugu(int aktif) {
        StackPane logo = sinif(new StackPane(Ikon.of(Ikon.UCAK, 20, "ikon-beyaz")), "logo");
        VBox marka = new VBox(1, lbl("AirBridge", "marka-ad"), lbl("Uçuş Planlama ve Takip", "marka-alt"));
        HBox ust = satir(12, logo, marka);
        ust.setPadding(new javafx.geometry.Insets(0, 4, 8, 4));

        VBox menu = new VBox(3, lbl("MENÜ", "nav-bolum"));
        for (int i = 0; i < MENU.length; i++) {
            menu.getChildren().add(navItem(MENU[i][0], MENU[i][1], MENU[i][2], i == aktif));
        }
        menu.getChildren().add(lbl("RAPORLAR", "nav-bolum"));
        menu.getChildren().add(navItem(Ikon.INDIR, "Excel'e Aktar", null, false));
        menu.getChildren().add(navItem(Ikon.GECMIS, "İşlem Geçmişi", null, false));

        VBox durum = new VBox(6,
                satir(8, sinif(new Circle(4), "canli-nokta"), lbl("Tüm veriler kaydedildi", "durum-baslik")),
                lbl("ucuslar.abg · yolcular.abg · 2 dk önce", "durum-alt"));
        durum.getStyleClass().add("durum-kart");

        StackPane av = avatar("KO", "av-side", 34);
        VBox kim = new VBox(1, lbl("Kule Operatörü", "kullanici-ad"), lbl("operator@airbridge.com", "kullanici-rol"));
        HBox kullanici = satir(10, av, kim, esnek(), Ikon.of(Ikon.CIKIS, 18, "ikon-soluk"));
        kullanici.getStyleClass().add("kullanici-kart");

        VBox v = new VBox(4, ust, menu, esnek(), durum, kullanici);
        v.setSpacing(10);
        v.getStyleClass().add("sidebar");
        return v;
    }

    private static HBox navItem(String ikon, String ad, String sayi, boolean aktif) {
        HBox h = satir(12, Ikon.of(ikon, 19), lbl(ad), esnek());
        if (sayi != null) {
            h.getChildren().add(lbl(sayi, "nav-rozet"));
        }
        h.getStyleClass().add("nav-item");
        if (aktif) {
            h.getStyleClass().add("nav-aktif");
        }
        return h;
    }

    static HBox ustCubuk(String baslik, String alt, Node... aksiyon) {
        VBox t = new VBox(2, lbl(baslik, "sayfa-baslik"), lbl(alt, "sayfa-alt"));
        HBox arama = alan(Ikon.ARA, "Uçuş, yolcu veya bilet ara…", null);
        arama.getChildren().add(lbl("⌘ K", "kbd"));
        genislik(arama, 300);
        HBox tarih = satir(8, Ikon.of(Ikon.TAKVIM, 16), lbl("8 Aralık 2026, Salı"));
        tarih.getStyleClass().add("tarih-cip");
        StackPane zil = new StackPane(ikonBtn(Ikon.ZIL));
        Circle nokta = sinif(new Circle(4), "zil-nokta");
        StackPane.setAlignment(nokta, Pos.TOP_RIGHT);
        StackPane.setMargin(nokta, new javafx.geometry.Insets(8, 9, 0, 0));
        zil.getChildren().add(nokta);
        HBox h = satir(12, t, esnek(), arama, tarih, zil);
        if (aksiyon.length > 0) {
            Region dik = sinif(new Region(), "dikey-ayirici");
            dik.setPrefSize(1, 28);
            dik.setMaxHeight(28);
            h.getChildren().add(dik);
            h.getChildren().addAll(aksiyon);
        }
        h.getStyleClass().add("ust-cubuk");
        h.setMinHeight(Region.USE_PREF_SIZE);
        return h;
    }

    static BorderPane kabuk(int aktif, String baslik, String alt, Node icerik, Node... aksiyon) {
        VBox merkez = new VBox(ustCubuk(baslik, alt, aksiyon), dikeyBuyut(sinif(icerik, "icerik")));
        BorderPane bp = new BorderPane(merkez);
        bp.setLeft(kenarCubugu(aktif));
        bp.getStyleClass().add("uygulama");
        return bp;
    }
}
