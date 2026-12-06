package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.QuadCurve;

public final class GirisEkrani {
    private static final Path KULLANICI_DOSYASI = Path.of("kullanicilar.abg");

    private GirisEkrani() {
    }

    public static Parent olustur(int ucusSayisi, int pistSayisi, int yolcuSayisi, Consumer<String> girisBasarili) {
        varsayilanHesabiKontrolEt();

        // Sol marka paneli
        StackPane logo = sinif(new StackPane(Ikon.of(Ikon.UCAK, 22, "ikon-beyaz")), "logo", "logo-buyuk");
        HBox marka = satir(12, logo, new VBox(1,
                lbl("AirBridge", "marka-ad", "marka-ad-buyuk"),
                lbl("Uçuş Planlama ve Takip Sistemi", "marka-alt")));

        Label baslik = lbl("Gökyüzünü tek ekrandan\nyönetin.", "giris-manset");
        Label aciklama = lbl("Uçuşları planlayın, pistleri yönetin ve yolcuları saniyeler içinde bulun.\n"
                + "Bağlı liste, hash tablosu, BST ve kuyruk — hepsi tek bir arayüzde.", "giris-aciklama");

        Pane harita = rotaHaritasi();

        HBox istatistik = satir(40,
                girisIstatistik(String.valueOf(ucusSayisi), "kayıtlı uçuş"),
                girisIstatistik(String.valueOf(pistSayisi), "aktif pist"),
                girisIstatistik(String.valueOf(yolcuSayisi), "kayıtlı yolcu"));

        VBox sol = new VBox(28, marka, esnek(), baslik, aciklama, harita, esnek(), istatistik);
        sol.getStyleClass().add("giris-sol");
        sol.setPrefWidth(720);
        HBox.setHgrow(sol, Priority.ALWAYS);

        // Sag form paneli
        VBox basliklar = new VBox(8,
                lbl("Tekrar hoş geldiniz", "giris-form-baslik"),
                lbl("Devam etmek için hesabınıza giriş yapın.", "giris-form-alt"));

        TextField epostaTf = new TextField("admin@airbridge.com");
        epostaTf.setPromptText("ornek@airbridge.com");
        HBox epostaKutu = alan(Ikon.POSTA, epostaTf, "alan-buyuk");

        PasswordField sifrePf = new PasswordField();
        sifrePf.setText("1234");
        sifrePf.setPromptText("Şifreniz");
        HBox.setHgrow(sifrePf, Priority.ALWAYS);

        TextField sifreAcikTf = new TextField();
        sifreAcikTf.setPromptText("Şifreniz");
        sifreAcikTf.setManaged(false);
        sifreAcikTf.setVisible(false);
        HBox.setHgrow(sifreAcikTf, Priority.ALWAYS);
        sifreAcikTf.textProperty().bindBidirectional(sifrePf.textProperty());

        Region gozIkon = Ikon.of(Ikon.GOZ, 17);
        gozIkon.setCursor(Cursor.HAND);
        gozIkon.setOnMouseClicked(e -> {
            boolean goster = !sifreAcikTf.isVisible();
            sifreAcikTf.setVisible(goster);
            sifreAcikTf.setManaged(goster);
            sifrePf.setVisible(!goster);
            sifrePf.setManaged(!goster);
        });

        HBox sifreAlan = satir(8, Ikon.of(Ikon.KILIT, 16), sifrePf, sifreAcikTf, gozIkon);
        sifreAlan.getStyleClass().addAll("alan", "alan-buyuk");

        Label mesajLbl = lbl("", "alan-hata-yazi");
        mesajLbl.setVisible(false);
        mesajLbl.setManaged(false);

        Button girisBtn = btn("Giriş Yap", Ikon.ILERI, "btn-ana", "btn-buyuk");
        girisBtn.setContentDisplay(ContentDisplay.RIGHT);
        girisBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable girisDenemesi = () -> {
            String eposta = epostaTf.getText().trim();
            String sifre = sifrePf.getText().trim();
            if (eposta.isEmpty() || sifre.isEmpty()) {
                mesajGoster(mesajLbl, "E-posta ve şifre boş bırakılamaz.", true);
                return;
            }
            if (dogrula(eposta, sifre)) {
                girisBasarili.accept(eposta);
            } else {
                mesajGoster(mesajLbl, "Hatalı e-posta veya şifre!", true);
            }
        };

        girisBtn.setOnAction(e -> girisDenemesi.run());
        sifrePf.setOnAction(e -> girisDenemesi.run());
        epostaTf.setOnAction(e -> girisDenemesi.run());

        HBox yaDa = satir(12, buyut(ayirici()), lbl("ya da", "kart-alt"), buyut(ayirici()));
        Button kayitBtn = btn("Yeni hesap oluştur", Ikon.KISI, "btn-ikincil", "btn-buyuk");
        kayitBtn.setMaxWidth(Double.MAX_VALUE);
        kayitBtn.setOnAction(e -> {
            String eposta = epostaTf.getText().trim();
            String sifre = sifrePf.getText().trim();
            if (eposta.isEmpty() || sifre.isEmpty() || !eposta.contains("@")) {
                mesajGoster(mesajLbl, "Geçerli bir e-posta ve şifre girin.", true);
                return;
            }
            if (eposta.contains(";") || sifre.contains(";")) {
                mesajGoster(mesajLbl, "E-posta veya şifrede ';' kullanılamaz.", true);
                return;
            }
            if (kayitOl(eposta, sifre)) {
                mesajGoster(mesajLbl, "Hesap oluşturuldu! Şimdi giriş yapabilirsiniz.", false);
            } else {
                mesajGoster(mesajLbl, "Bu e-posta zaten kayıtlı.", true);
            }
        });

        VBox form = new VBox(16, basliklar,
                formAlani("E-posta", epostaKutu),
                formAlani("Şifre", sifreAlan),
                mesajLbl, girisBtn, yaDa, kayitBtn);
        form.setMaxWidth(380);
        form.setPrefWidth(380);

        HBox altNot = satir(6, lbl("© 2026 AirBridge · Veri Yapıları Projesi", "giris-alt-not"));
        altNot.setAlignment(Pos.CENTER);
        VBox sag = new VBox(esnek(), form, esnek(), altNot);
        sag.setAlignment(Pos.CENTER);
        sag.getStyleClass().add("giris-sag");
        sag.setMinWidth(520);
        sag.setPrefWidth(580);

        HBox kok = new HBox(sol, sag);
        kok.getStyleClass().add("giris-kok");
        return kok;
    }

    private static void mesajGoster(Label lbl, String metin, boolean hata) {
        lbl.setText(metin);
        lbl.getStyleClass().removeAll("alan-hata-yazi", "alan-ipucu");
        lbl.getStyleClass().add(hata ? "alan-hata-yazi" : "alan-ipucu");
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private static void varsayilanHesabiKontrolEt() {
        try {
            if (!Files.exists(KULLANICI_DOSYASI) || Files.size(KULLANICI_DOSYASI) == 0) {
                Files.writeString(KULLANICI_DOSYASI, "admin@airbridge.com;1234\n", StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
        }
    }

    private static boolean dogrula(String eposta, String sifre) {
        if (eposta.equalsIgnoreCase("admin@airbridge.com") && sifre.equals("1234")) {
            return true;
        }
        try {
            if (!Files.exists(KULLANICI_DOSYASI)) return false;
            List<String> satirlar = Files.readAllLines(KULLANICI_DOSYASI, StandardCharsets.UTF_8);
            for (String s : satirlar) {
                String[] p = s.split(";");
                if (p.length >= 2 && p[0].trim().equalsIgnoreCase(eposta) && p[1].trim().equals(sifre)) {
                    return true;
                }
            }
        } catch (IOException ignored) {
        }
        return false;
    }

    private static boolean kayitOl(String eposta, String sifre) {
        try {
            List<String> satirlar = Files.exists(KULLANICI_DOSYASI)
                    ? Files.readAllLines(KULLANICI_DOSYASI, StandardCharsets.UTF_8)
                    : List.of();
            for (String s : satirlar) {
                String[] p = s.split(";");
                if (p.length >= 1 && p[0].trim().equalsIgnoreCase(eposta)) {
                    return false;
                }
            }
            Files.writeString(KULLANICI_DOSYASI, eposta + ";" + sifre + "\n",
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static VBox girisIstatistik(String deger, String ad) {
        return new VBox(2, lbl(deger, "giris-ist-deger"), lbl(ad, "giris-ist-ad"));
    }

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
        int[][] hatlar = {{0, 1}, {2, 0}, {1, 3}, {3, 2}, {4, 0}};
        for (int[] h : hatlar) {
            double[] a = xy[h[0]];
            double[] b = xy[h[1]];
            double mx = (a[0] + b[0]) / 2;
            double my = (a[1] + b[1]) / 2 - Math.hypot(b[0] - a[0], b[1] - a[1]) * 0.28;
            QuadCurve q = new QuadCurve(a[0], a[1], mx, my, b[0], b[1]);
            q.getStyleClass().add("rota-cizgi");
            q.setFill(null);
            p.getChildren().add(q);
        }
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
}