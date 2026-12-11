package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.KullaniciYoneticisi;
import airbridge.model.Oturum;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

// Kenar cubugundaki kullanici kartindan acilan profil. Ad ve e-posta salt okunur (degistirme ozelligi yok),
// yalniz sifre degistirilir. Is mantigi KullaniciYoneticisi.sifreDegistir'de.
public final class ProfilPenceresi {
    private static final double GENISLIK = 440;

    private ProfilPenceresi() {
    }

    public static void goster(Oturum oturum) {
        Stage pencere = new Stage();
        pencere.initModality(Modality.APPLICATION_MODAL);
        pencere.setTitle("Profil");
        pencere.setResizable(false);
        // ekran imzalarina yonetici tasinmasin diye kendi nesnesi; dosyayi her islemde yeniden okur
        Parent icerik = icerik(oturum, new KullaniciYoneticisi(), pencere::close);
        Scene sahne = new Scene(icerik);
        Window sahibi = acikPencere();
        if (sahibi != null) {
            pencere.initOwner(sahibi);
            // ana pencerenin stil dosyasi ve temasi (koyu tema) aynen kullanilsin
            sahne.getStylesheets().addAll(sahibi.getScene().getStylesheets());
            if (sahibi.getScene().getRoot().getStyleClass().contains("dark")) {
                icerik.getStyleClass().add("dark");
            }
        }
        pencere.setScene(sahne);
        pencere.showAndWait();
    }

    // Odakli pencere, yoksa ilk acik pencere: profil onun ustunde acilir
    private static Window acikPencere() {
        Window ilk = null;
        for (Window w : Window.getWindows()) {
            if (!w.isShowing() || w.getScene() == null) {
                continue;
            }
            if (w.isFocused()) {
                return w;
            }
            if (ilk == null) {
                ilk = w;
            }
        }
        return ilk;
    }

    // Pencere icerigi ayri: pencere acmadan da kurulup denenebilsin
    static Parent icerik(Oturum oturum, KullaniciYoneticisi yonetici, Runnable kapat) {
        String ad = oturum.adSoyad == null ? oturum.eposta : oturum.adSoyad;
        StackPane av = avatar(oturum.basHarfler(), "av-side", 56);
        av.getStyleClass().add("av-profil");
        Label adYazi = kaydirilir(lbl(ad, "profil-ad"));
        adYazi.setId("profilAd");
        Label epostaYazi = kaydirilir(lbl(oturum.eposta, "profil-eposta"));
        epostaYazi.setId("profilEposta");
        VBox kim = new VBox(2, adYazi, epostaYazi);
        HBox.setHgrow(kim, Priority.ALWAYS);
        HBox ust = satir(14, av, kim);

        PasswordField eski = sifreAlani("profilEski", "Mevcut şifreniz");
        PasswordField yeni = sifreAlani("profilYeni", "En az 8 karakter");
        PasswordField tekrar = sifreAlani("profilTekrar", "Yeni şifrenizi tekrar yazın");
        Label kural = kaydirilir(lbl("En az 8 karakter; büyük harf, küçük harf ve rakam içermeli. "
                + "Kurtarma kodunuz değişmez.", "alan-ipucu"));
        HBox mesaj = GirisEkrani.mesajKutusu("profilMesaj");

        Button kaydet = btn("Şifreyi Değiştir", Ikon.ONAY, "btn-ana");
        kaydet.setId("profilKaydet");
        kaydet.setFocusTraversable(true);
        kaydet.setDefaultButton(true); // alanlarda Enter da kaydeder
        kaydet.setOnAction(e -> {
            String hata = yonetici.sifreDegistir(oturum.eposta, eski.getText(), yeni.getText(), tekrar.getText());
            if (hata != null) {
                GirisEkrani.mesajGoster(mesaj, hata, GirisEkrani.HATA);
                pencereyiSigdir(mesaj);
                return;
            }
            // sifreler pencerede kalmasin
            eski.clear();
            yeni.clear();
            tekrar.clear();
            GirisEkrani.mesajGoster(mesaj, "Şifreniz değiştirildi. Bir sonraki girişte yeni şifrenizi kullanın.",
                    GirisEkrani.BASARI);
            pencereyiSigdir(mesaj);
        });
        Button kapatBtn = btn("Kapat", null, "btn-ikincil");
        kapatBtn.setFocusTraversable(true);
        kapatBtn.setCancelButton(true); // Esc kapatir
        kapatBtn.setOnAction(e -> kapat.run());

        VBox kok = new VBox(16,
                ust,
                ayirici(),
                new VBox(3, lbl("Şifre Değiştir", "kart-baslik"),
                        kaydirilir(lbl("Ad ve e-posta değiştirilemez; yalnızca şifrenizi güncelleyebilirsiniz.",
                                "kart-alt"))),
                formAlani("Mevcut Şifre", kutu(eski)),
                new VBox(6, lbl("Yeni Şifre", "alan-etiket"), kutu(yeni), kural),
                formAlani("Yeni Şifre Tekrar", kutu(tekrar)),
                mesaj,
                satir(10, esnek(), kapatBtn, kaydet));
        kok.getStyleClass().add("profil-kok");
        kok.setPrefWidth(GENISLIK);
        return kok;
    }

    // Mesaj kutusu acilinca icerik uzar; pencere boyutu sabit oldugu icin butonlar kesiliyordu.
    // Pencere yeni icerige gore boyutlanir, alt kenar ekrandan tasarsa pencere yukari kaydirilir.
    private static void pencereyiSigdir(Node icerikteki) {
        Scene sahne = icerikteki.getScene();
        Window pencere = sahne == null ? null : sahne.getWindow();
        if (pencere == null) {
            return; // pencere acmadan kurulan icerik (deneme)
        }
        pencere.sizeToScene();
        if (!pencere.isShowing()) {
            return;
        }
        Rectangle2D ekran = Screen.getScreensForRectangle(pencere.getX(), pencere.getY(),
                pencere.getWidth(), pencere.getHeight()).stream().findFirst()
                .orElse(Screen.getPrimary()).getVisualBounds();
        if (pencere.getY() + pencere.getHeight() > ekran.getMaxY()) {
            pencere.setY(Math.max(ekran.getMinY(), ekran.getMaxY() - pencere.getHeight()));
        }
    }

    private static PasswordField sifreAlani(String id, String ipucu) {
        PasswordField p = new PasswordField();
        p.setId(id);
        p.setPromptText(ipucu);
        GirisEkrani.sinirKoy(p, KullaniciYoneticisi.SIFRE_MAX);
        return p;
    }

    private static HBox kutu(PasswordField p) {
        return GirisEkrani.odakIsaretle(alan(Ikon.KILIT, p));
    }

    // uzun ad/e-posta/aciklama kesilmesin, alt satira gecsin
    private static Label kaydirilir(Label l) {
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }
}
