package airbridge.fx;

import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import java.util.function.IntConsumer;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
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

public final class FxBilesen {
    private FxBilesen() {
    }

    public static Label lbl(String metin, String... sinif) {
        Label l = new Label(metin);
        l.getStyleClass().addAll(sinif);
        return l;
    }

    public static Region esnek() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    public static HBox satir(double bosluk, Node... cocuklar) {
        HBox h = new HBox(bosluk, cocuklar);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static <T extends Node> T sinif(T n, String... s) {
        n.getStyleClass().addAll(s);
        return n;
    }

    public static <T extends Region> T genislik(T r, double g) {
        r.setMinWidth(g);
        r.setPrefWidth(g);
        r.setMaxWidth(g);
        return r;
    }

    public static <T extends Node> T buyut(T n) {
        HBox.setHgrow(n, Priority.ALWAYS);
        if (n instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
        return n;
    }

    public static <T extends Node> T dikeyBuyut(T n) {
        VBox.setVgrow(n, Priority.ALWAYS);
        if (n instanceof Region r) {
            r.setMaxHeight(Double.MAX_VALUE);
        }
        return n;
    }

    public static VBox kart(Node... cocuklar) {
        VBox v = new VBox(16, cocuklar);
        v.getStyleClass().add("kart");
        return v;
    }

    public static HBox kartBaslik(String baslik, String alt, Node... sag) {
        VBox t = new VBox(3, lbl(baslik, "kart-baslik"));
        if (alt != null) {
            t.getChildren().add(lbl(alt, "kart-alt"));
        }
        HBox h = satir(10, t, esnek());
        h.getChildren().addAll(sag);
        return h;
    }

    public static HBox pill(String metin, String tur) {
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

    public static String durumCss(FlightStatus d) {
        if (d == null) return "zamaninda";
        return switch (d) {
            case ZAMANINDA -> "zamaninda";
            case GECIKMELI -> "gecikmeli";
            case IPTAL -> "iptal";
            case HAVADA -> "havada";
            case INDI -> "indi";
        };
    }

    public static HBox pill(FlightStatus d) {
        String etiket = (d == null) ? "Zamanında" : d.getLabel();
        return pill(etiket, durumCss(d));
    }

    public static Label rozet(String metin, String tur) {
        Label l = lbl(metin, "rozet", "rozet-" + tur);
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    public static Button btn(String metin, String ikon, String... sinif) {
        Button b = new Button(metin);
        b.getStyleClass().add("btn");
        b.getStyleClass().addAll(sinif);
        if (ikon != null) {
            b.setGraphic(Ikon.of(ikon, 16));
        }
        if (b.getStyleClass().contains("btn-hayalet")) {
            b.setContentDisplay(ContentDisplay.RIGHT);
        }
        b.setFocusTraversable(false);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setCursor(Cursor.HAND);
        return b;
    }

    public static Button ikonBtn(String ikon, String... sinif) {
        Button b = new Button();
        b.getStyleClass().add("ikon-btn");
        b.getStyleClass().addAll(sinif);
        b.setGraphic(Ikon.of(ikon, 18));
        b.setFocusTraversable(false);
        b.setCursor(Cursor.HAND);
        return b;
    }

    public static HBox alan(String ikon, TextField tf, String... sinif) {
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

    public static HBox alan(String ikon, String ipucu, String deger, String... sinif) {
        TextField tf = new TextField(deger == null ? "" : deger);
        tf.setPromptText(ipucu);
        return alan(ikon, tf, sinif);
    }

    public static VBox formAlani(String etiket, Node kontrol) {
        return new VBox(6, lbl(etiket, "alan-etiket"), kontrol);
    }

    public static ComboBox<String> secim(String... degerler) {
        ComboBox<String> c = new ComboBox<>();
        if (degerler != null && degerler.length > 0) {
            c.getItems().addAll(degerler);
            c.setValue(degerler[0]);
        }
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    public static DatePicker tarih(LocalDate gun) {
        DatePicker d = new DatePicker(gun);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        d.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate t) {
                return t == null ? "" : f.format(t);
            }

            @Override
            public LocalDate fromString(String s) {
                return (s == null || s.isBlank()) ? LocalDate.now() : LocalDate.parse(s, f);
            }
        });
        d.setMaxWidth(Double.MAX_VALUE);
        return d;
    }

    public static StackPane avatar(String harf, String renk, double boyut) {
        StackPane s = new StackPane(lbl(harf));
        s.getStyleClass().addAll("avatar", renk);
        s.setMinSize(boyut, boyut);
        s.setPrefSize(boyut, boyut);
        s.setMaxSize(boyut, boyut);
        return s;
    }

    public static String sehirKodu(String yer) {
        if (yer == null || yer.isBlank()) return "---";
        String temiz = yer.trim();
        if (temiz.contains("-")) {
            return temiz.split("-")[0].trim().toUpperCase();
        }
        if (temiz.contains("–")) {
            return temiz.split("–")[0].trim().toUpperCase();
        }
        return temiz.length() >= 3 ? temiz.substring(0, 3).toUpperCase() : temiz.toUpperCase();
    }

    public static String sehirAdi(String yer) {
        if (yer == null || yer.isBlank()) return "";
        String temiz = yer.trim();
        if (temiz.contains("-")) {
            String[] p = temiz.split("-", 2);
            return p.length > 1 ? p[1].trim() : temiz;
        }
        if (temiz.contains("–")) {
            String[] p = temiz.split("–", 2);
            return p.length > 1 ? p[1].trim() : temiz;
        }
        return temiz;
    }

    public static StackPane havayoluRozeti(UcusNode u, double boyut) {
        String hy = u.havayolu == null ? "" : u.havayolu.toLowerCase();
        String renk;
        if (hy.contains("thy") || hy.contains("türk") || hy.contains("turk")) {
            renk = "hy-thy";
        } else if (hy.contains("pegasus")) {
            renk = "hy-pgs";
        } else if (hy.contains("ajet") || hy.contains("anadolu")) {
            renk = "hy-ajet";
        } else {
            renk = "hy-sun";
        }
        String kisa = (u.ucusKodu != null && u.ucusKodu.length() >= 2)
                ? u.ucusKodu.substring(0, 2).toUpperCase() : "AB";
        StackPane s = new StackPane(lbl(kisa));
        s.getStyleClass().addAll("hy-rozet", renk);
        s.setMinSize(boyut, boyut);
        s.setPrefSize(boyut, boyut);
        s.setMaxSize(boyut, boyut);
        return s;
    }

    public static StackPane cubuk(double oran, double gen, String tur) {
        double sinirli = Math.max(0, Math.min(1, oran));
        Region iz = sinif(new Region(), "bar-iz");
        iz.setPrefSize(gen, 6);
        iz.setMaxSize(gen, 6);
        Region dolu = sinif(new Region(), "bar-dolu", "bar-" + tur);
        double doluGen = sinirli == 0 ? 0 : Math.max(6, gen * sinirli);
        dolu.setPrefSize(doluGen, 6);
        dolu.setMaxSize(doluGen, 6);
        StackPane s = new StackPane(iz, dolu);
        s.setAlignment(Pos.CENTER_LEFT);
        s.setMaxWidth(gen);
        s.setPrefWidth(gen);
        return s;
    }

    public static String dolulukTuru(double oran) {
        return oran >= 0.9 ? "yuksek" : oran >= 0.75 ? "orta" : "normal";
    }

    public static Region ayirici() {
        Region r = sinif(new Region(), "ayirici");
        r.setMinHeight(1);
        r.setPrefHeight(1);
        r.setMaxHeight(1);
        return r;
    }

    public static <T> TableColumn<T, T> kolon(String ad, double gen, Function<T, Node> cizici) {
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
        return k;
    }

    // ---------- Interaktif Uygulama Kabugu ----------

    public static VBox kenarCubugu(
            int aktif,
            int ucusSayisi,
            int kuyrukSayisi,
            String aktifKullanici,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap) {

        StackPane logo = sinif(new StackPane(Ikon.of(Ikon.UCAK, 20, "ikon-beyaz")), "logo");
        VBox marka = new VBox(1, lbl("AirBridge", "marka-ad"), lbl("Uçuş Planlama ve Takip", "marka-alt"));
        HBox ust = satir(12, logo, marka);
        ust.setPadding(new Insets(0, 4, 8, 4));

        String[][] menuOgeleri = {
                {Ikon.PANO, "Genel Bakış", null},
                {Ikon.UCAK, "Uçuş Operasyon", String.valueOf(ucusSayisi)},
                {Ikon.KULE, "Kontrol Kulesi", String.valueOf(kuyrukSayisi)},
                {Ikon.YOLCU, "Yolcu İşlemleri", null},
                {Ikon.AGAC, "Sorgulama & Sıralama", null},
        };

        VBox menu = new VBox(3, lbl("MENÜ", "nav-bolum"));
        for (int i = 0; i < menuOgeleri.length; i++) {
            int idx = i;
            HBox oge = navItem(menuOgeleri[i][0], menuOgeleri[i][1], menuOgeleri[i][2], i == aktif);
            oge.setOnMouseClicked(e -> sayfaSec.accept(idx));
            menu.getChildren().add(oge);
        }

        menu.getChildren().add(lbl("GÖRÜNÜM", "nav-bolum"));
        HBox temaBtn = navItem(Ikon.GOZ, koyuTema ? "Aydınlık Tema" : "Koyu Tema", null, false);
        temaBtn.setOnMouseClicked(e -> temaDegistir.run());
        menu.getChildren().add(temaBtn);

        VBox durum = new VBox(6,
                satir(8, sinif(new Circle(4), "canli-nokta"), lbl("Tüm veriler kaydedildi", "durum-baslik")),
                lbl("ucuslar.abg · yolcular.abg", "durum-alt"));
        durum.getStyleClass().add("durum-kart");

        String harfler = (aktifKullanici != null && aktifKullanici.length() >= 2)
                ? aktifKullanici.substring(0, 2).toUpperCase() : "OP";
        StackPane av = avatar(harfler, "av-side", 34);
        VBox kim = new VBox(1, lbl("Operatör", "kullanici-ad"),
                lbl(aktifKullanici == null ? "admin@airbridge.com" : aktifKullanici, "kullanici-rol"));
        Region cikisIkon = Ikon.of(Ikon.CIKIS, 18, "ikon-soluk");
        cikisIkon.setCursor(Cursor.HAND);
        cikisIkon.setOnMouseClicked(e -> cikisYap.run());

        HBox kullanici = satir(10, av, kim, esnek(), cikisIkon);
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
        h.setCursor(Cursor.HAND);
        if (aktif) {
            h.getStyleClass().add("nav-aktif");
        }
        return h;
    }

    public static HBox ustCubuk(String baslik, String alt, Node... aksiyon) {
        VBox t = new VBox(2, lbl(baslik, "sayfa-baslik"), lbl(alt, "sayfa-alt"));
        String bugun = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        HBox tarih = satir(8, Ikon.of(Ikon.TAKVIM, 16), lbl(bugun));
        tarih.getStyleClass().add("tarih-cip");

        HBox h = satir(12, t, esnek(), tarih);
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

    public static BorderPane kabuk(
            int aktif,
            int ucusSayisi,
            int kuyrukSayisi,
            String aktifKullanici,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap,
            String baslik,
            String alt,
            Node icerik,
            Node... aksiyon) {

        VBox merkez = new VBox(ustCubuk(baslik, alt, aksiyon), dikeyBuyut(sinif(icerik, "icerik")));
        BorderPane bp = new BorderPane(merkez);
        bp.setLeft(kenarCubugu(aktif, ucusSayisi, kuyrukSayisi, aktifKullanici, koyuTema, sayfaSec, temaDegistir, cikisYap));
        bp.getStyleClass().add("uygulama");
        if (koyuTema) {
            bp.getStyleClass().add("dark");
        }
        return bp;
    }
}