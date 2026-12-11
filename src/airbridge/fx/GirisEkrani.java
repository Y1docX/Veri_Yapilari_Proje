package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.KullaniciYoneticisi;
import airbridge.model.Oturum;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Tooltip;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.QuadCurve;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

// Giris ve hesap olusturma ekrani. Is mantigi KullaniciYoneticisi'nde, burada sadece arayuz var.
public final class GirisEkrani {
    private static final double FORM_GENISLIK = 400;

    // tireli kod 19 karakter; basa/sona bosluklu yapistirma da kirpilmasin diye pay birakildi
    private static final int KOD_MAX = 32;

    // mesaj turleri: arka plan, yazi rengi, ikon, ikon sinifi (renkler temadan gelir). ProfilPenceresi de kullanir.
    static final String[] HATA = {"-s-red-bg", "-s-red-fg", Ikon.HATA, "ikon-hata"};
    static final String[] BASARI = {"-s-green-bg", "-s-green-fg", Ikon.ONAY, "ikon-yesil"};
    private static final String[] BILGI = {"-c-primary-soft", "-c-primary-text", Ikon.BILGI, "ikon-mavi"};
    private static final String[] UYARI = {"-s-amber-bg", "-s-amber-fg", Ikon.UYARI, "ikon-amber"};

    private static final String[] KURALLAR = {
            "En az 8 karakter", "Büyük harf", "Küçük harf", "Rakam", "Geçersiz karakter yok"};
    private static final String[] GUC_ADLARI = {"Zayıf", "Orta", "Güçlü"};
    private static final String[] GUC_RENK = {"-s-red", "-s-amber", "-s-green"};
    private static final String[] GUC_YAZI_RENK = {"-s-red-fg", "-s-amber-fg", "-s-green-fg"};

    // Alanin degerine gore hata mesaji (gecerliyse null)
    private interface Kural {
        String hata(String deger);
    }

    private final KullaniciYoneticisi yonetici;
    private final Consumer<Oturum> girisBasarili;

    private HBox segment;
    private Button girisSekme;
    private Button kayitSekme;
    // ayni anda yalniz biri gorunur
    private VBox girisFormu;
    private VBox kayitFormu;
    private VBox sifirlaFormu;
    private VBox kurtarmaPaneli;

    private final TextField girisEposta = new TextField();
    private final PasswordField girisSifre = new PasswordField();
    private final HBox girisMesaj = mesajKutusu("girisMesaj");
    private Button girisBtn;
    private GeriSayim girisSayim;

    private final TextField kayitAd = new TextField();
    private final TextField kayitEposta = new TextField();
    private final PasswordField kayitSifre = new PasswordField();
    private final PasswordField kayitTekrar = new PasswordField();
    private final HBox kayitMesaj = mesajKutusu("kayitMesaj");
    private DogrulananAlan adAlan;
    private DogrulananAlan epostaAlan;
    private DogrulananAlan sifreAlan;
    private DogrulananAlan tekrarAlan;
    private Button kayitBtn;
    private boolean kayitDenendi; // bos alan hatalari ancak gonderimden sonra gosterilir
    // saklama bilgilendirmesi: isaretlenmeden hesap acilmaz (onay dosyaya yazilmaz)
    private final CheckBox kayitOnay = new CheckBox(
            "Ad soyad ve e-posta bilgilerimin yalnızca bu bilgisayardaki hesaplar.abg dosyasında "
                    + "saklanmasını kabul ediyorum.");
    private final Label kayitOnayHata = lbl("Hesap oluşturmak için bu onayı vermeniz gerekiyor.", "alan-hata-yazi");
    private final Region[] gucCubuklari = new Region[3];
    private Label gucYazi;
    private final Region[] kuralIkonlari = new Region[KURALLAR.length];
    // her sifre kutusunu "gizli" konuma donduren islem (giris, kayit, tekrar, sifirlama sifre ve tekrar)
    private final Runnable[] sifreGizleyiciler = new Runnable[5];
    private int gizleyiciSayisi;

    // sifremi unuttum: e-posta + kurtarma kodu ile yeni sifre
    private final TextField sifirlaEposta = new TextField();
    private final TextField sifirlaKod = new TextField();
    private final PasswordField sifirlaSifre = new PasswordField();
    private final PasswordField sifirlaTekrar = new PasswordField();
    private final HBox sifirlaMesaj = mesajKutusu("sifirlaMesaj");
    private DogrulananAlan sifirlaEpostaAlan;
    private DogrulananAlan sifirlaKodAlan;
    private DogrulananAlan sifirlaSifreAlan;
    private DogrulananAlan sifirlaTekrarAlan;
    private Button sifirlaBtn;
    private boolean sifirlaDenendi;
    private GeriSayim sifirlaSayim;

    // kurtarma kodu paneli (kayit ve sifirlama sonrasi kod bir kez gosterilir)
    private final Label kurtarmaBaslik = lbl("", "giris-form-baslik");
    private final Label kurtarmaAlt = lbl("", "giris-form-alt");
    private final Label kurtarmaKodu = lbl("", "kurtarma-kod");
    private Button kurtarmaKopyala;
    private final CheckBox kurtarmaOnay = new CheckBox("Kodu güvenli bir yere kaydettim");
    private String devamEposta;  // Devam'dan sonra giris formuna yazilacak e-posta
    private String devamMesaji;  // ve gosterilecek basari mesaji

    private GirisEkrani(KullaniciYoneticisi yonetici, Consumer<Oturum> girisBasarili) {
        this.yonetici = yonetici;
        this.girisBasarili = girisBasarili;
    }

    public static Parent olustur(int ucusSayisi, int pistSayisi, int yolcuSayisi, Consumer<Oturum> girisBasarili) {
        GirisEkrani ekran = new GirisEkrani(new KullaniciYoneticisi(), girisBasarili);
        HBox kok = new HBox(solPanel(ucusSayisi, pistSayisi, yolcuSayisi), ekran.sagPanel());
        kok.getStyleClass().add("giris-kok");
        ekran.baslangicModu();
        return kok;
    }

    // ---------- sag panel ----------

    private Node sagPanel() {
        girisFormu = girisFormuKur();
        kayitFormu = kayitFormuKur();
        sifirlaFormu = sifirlaFormuKur();
        kurtarmaPaneli = kurtarmaPaneliKur();
        VBox form = new VBox(22, modSecici(), girisFormu, kayitFormu, sifirlaFormu, kurtarmaPaneli);
        form.setMaxWidth(FORM_GENISLIK);
        form.setMinHeight(Region.USE_PREF_SIZE);

        Label altNot = lbl("© 2026 AirBridge · Veri Yapıları Projesi", "giris-alt-not");
        VBox ic = new VBox(20, esnek(), form, esnek(), altNot);
        ic.setAlignment(Pos.CENTER);
        // giris-sag sinifi .ikon renklerini ezdigi icin burada ayni gorunum satir ici veriliyor
        ic.setStyle("-fx-background-color: -c-surface; -fx-padding: 28 56 20 56;");
        ic.setMinHeight(Region.USE_PREF_SIZE);

        // Kayit formu uzun: kucuk pencerede kirpilmasin, kaydirilabilsin
        ScrollPane kaydirma = new ScrollPane(ic);
        kaydirma.getStyleClass().add("sayfa-kaydirma");
        kaydirma.setFitToWidth(true);
        kaydirma.setFitToHeight(true);
        kaydirma.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        kaydirma.setMinWidth(460);
        kaydirma.setPrefWidth(540);
        return kaydirma;
    }

    private HBox modSecici() {
        girisSekme = sekme("Giriş Yap", Ikon.KILIT, "girisModu");
        kayitSekme = sekme("Hesap Oluştur", Ikon.KISI, "kayitModu");
        girisSekme.setOnAction(e -> modDegistir(false));
        kayitSekme.setOnAction(e -> modDegistir(true));
        segment = new HBox(4, girisSekme, kayitSekme);
        segment.getStyleClass().add("segment");
        return segment;
    }

    private static Button sekme(String metin, String ikon, String id) {
        Label yazi = lbl(metin);
        yazi.setMinWidth(Region.USE_PREF_SIZE);
        HBox ic = satir(7, Ikon.of(ikon, 14), yazi);
        ic.setAlignment(Pos.CENTER);
        Button b = new Button();
        b.setId(id);
        b.setGraphic(ic);
        b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        b.setAccessibleText(metin);
        b.getStyleClass().setAll("segment-item"); // varsayilan buton gorunumu olmasin
        b.setStyle("-fx-padding: 9 14;");
        b.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(b, Priority.ALWAYS);
        b.setCursor(Cursor.HAND);
        return b;
    }

    private void modDegistir(boolean kayit) {
        if (kayitFormu.isVisible() != kayit || girisFormu.isVisible() == kayit) {
            formlariTemizle(); // ayni sekmeye tekrar tiklamak yazilani silmesin
        }
        gorunumAyarla(kayit ? kayitFormu : girisFormu);
    }

    // Verilen formu/paneli gosterir, digerlerini gizler. Sekmeler yalniz giris ve kayitta gorunur:
    // kurtarma kodu panelinden sekmeyle kacilip kod kaybolmasin.
    private void gorunumAyarla(VBox acik) {
        VBox[] hepsi = {girisFormu, kayitFormu, sifirlaFormu, kurtarmaPaneli};
        for (VBox v : hepsi) {
            v.setVisible(v == acik);
            v.setManaged(v == acik);
        }
        boolean sekmeli = acik == girisFormu || acik == kayitFormu;
        segment.setVisible(sekmeli);
        segment.setManaged(sekmeli);
        girisSekme.getStyleClass().remove("segment-aktif");
        kayitSekme.getStyleClass().remove("segment-aktif");
        if (sekmeli) {
            (acik == kayitFormu ? kayitSekme : girisSekme).getStyleClass().add("segment-aktif");
        }
    }

    // Mod degisince sifreler, kurtarma kodu, onay, goster modu ve eski hatalar sonraki kisiye kalmasin
    // (e-posta/ad metni kalir)
    private void formlariTemizle() {
        kayitDenendi = false; // once bu: temizlenen alanlar "bos birakilamaz" hatasi gostermesin
        sifirlaDenendi = false;
        girisSifre.clear();
        kayitSifre.clear();
        kayitTekrar.clear();
        sifirlaKod.clear();
        sifirlaSifre.clear();
        sifirlaTekrar.clear();
        for (int i = 0; i < gizleyiciSayisi; i++) {
            sifreGizleyiciler[i].run();
        }
        DogrulananAlan[] alanlar = {adAlan, epostaAlan, sifreAlan, tekrarAlan,
                sifirlaEpostaAlan, sifirlaKodAlan, sifirlaSifreAlan, sifirlaTekrarAlan};
        for (DogrulananAlan a : alanlar) {
            a.hataGoster(null);
        }
        kayitOnay.setSelected(false);
        onayHatasiGoster(false);
        if (yonetici.dosyaHatasi() == null) {
            // dosya hatasi uyarisi ise kalmali, kayit ve sifirlama butonlari o yuzden pasif
            gizle(kayitMesaj);
            gizle(sifirlaMesaj);
        }
    }

    private void baslangicModu() {
        String dosyaHatasi = yonetici.dosyaHatasi();
        if (dosyaHatasi != null) {
            // dosya okunamadiysa kayit acilmaz: yeni hesap eski dosyanin uzerine yazardi
            modDegistir(false);
            mesajGoster(girisMesaj, dosyaHatasi, HATA);
            mesajGoster(kayitMesaj, dosyaHatasi, HATA);
            mesajGoster(sifirlaMesaj, dosyaHatasi, HATA);
            kayitBtn.setDisable(true);
            sifirlaBtn.setDisable(true);
            return;
        }
        if (yonetici.hesapSayisi() == 0) {
            modDegistir(true);
            mesajGoster(kayitMesaj, "Henüz hesap yok, ilk hesabı oluşturun.", BILGI);
            return;
        }
        modDegistir(false);
    }

    // ---------- giris ----------

    private VBox girisFormuKur() {
        girisEposta.setId("girisEposta");
        girisEposta.setPromptText("ornek@airbridge.com");
        girisEposta.setOnAction(e -> girisYapDene());
        HBox epostaKutu = odakIsaretle(alan(Ikon.POSTA, girisEposta, "alan-buyuk"));
        girisSifre.setId("girisSifre");
        HBox sifreKutu = sifreKutusu(girisSifre, "Şifreniz", this::girisYapDene);

        girisBtn = btn("Giriş Yap", Ikon.ILERI, "btn-ana", "btn-buyuk");
        girisBtn.setId("girisBtn");
        girisBtn.setContentDisplay(ContentDisplay.RIGHT);
        girisBtn.setMaxWidth(Double.MAX_VALUE);
        girisBtn.setOnAction(e -> girisYapDene());
        girisSayim = new GeriSayim(girisEposta, girisBtn, girisMesaj, "Tekrar giriş yapmayı deneyebilirsiniz.");

        Button unuttum = btn("Şifremi unuttum", null, "btn-hayalet", "btn-kucuk");
        unuttum.setId("sifremiUnuttum");
        unuttum.setFocusTraversable(true); // klavyeyle de ulasilsin
        unuttum.setOnAction(e -> sifirlamaAc());

        sinirKoy(girisEposta, KullaniciYoneticisi.EPOSTA_MAX);
        VBox epostaBolum = formAlani("E-posta", epostaKutu);
        epostaBolum.getChildren().add(sinirIpucu(girisEposta, KullaniciYoneticisi.EPOSTA_MAX));
        VBox sifreBolum = new VBox(6, satir(8, lbl("Şifre", "alan-etiket"), esnek(), unuttum), sifreKutu,
                sinirIpucu(girisSifre, KullaniciYoneticisi.SIFRE_MAX));

        return new VBox(16,
                basliklar("Tekrar hoş geldiniz", "Devam etmek için hesabınıza giriş yapın."),
                epostaBolum, sifreBolum, girisMesaj, girisBtn);
    }

    private void girisYapDene() {
        if (yonetici.kilitKalanSaniye(girisEposta.getText()) > 0) {
            girisSayim.baslat();
            return;
        }
        String eposta = yonetici.girisYap(girisEposta.getText(), girisSifre.getText());
        if (eposta != null) {
            gizle(girisMesaj);
            // oturum gercek adi tasir; kenar cubugu ve profil bunu gosterir
            girisBasarili.accept(new Oturum(eposta, yonetici.adSoyadGetir(eposta)));
            return;
        }
        if (yonetici.kilitKalanSaniye(girisEposta.getText()) > 0) {
            girisSayim.baslat();
            return;
        }
        mesajGoster(girisMesaj, yonetici.sonHata(), HATA);
        girisSifre.selectAll();
    }

    // Kilitli e-postada butonu kapatir ve kalan sureyi her saniye yazar; kilit bitince butonu acar.
    // Giris ve sifirlama formunun her birinin kendi sayaci var: biri digerinin butonunu acik/kapali birakmasin.
    private final class GeriSayim {
        final TextField eposta;
        final Button buton;
        final HBox mesaj;
        final String bittiMesaji;
        final Timeline zaman = new Timeline();

        GeriSayim(TextField eposta, Button buton, HBox mesaj, String bittiMesaji) {
            this.eposta = eposta;
            this.buton = buton;
            this.mesaj = mesaj;
            this.bittiMesaji = bittiMesaji;
            zaman.getKeyFrames().add(new KeyFrame(Duration.seconds(1), e -> guncelle()));
            zaman.setCycleCount(Animation.INDEFINITE);
            // kilit e-postaya bagli: geri sayim surerken kilitsiz bir e-posta yazilirsa buton hemen acilsin
            eposta.textProperty().addListener((o, a, b) -> {
                if (zaman.getStatus() == Animation.Status.RUNNING) {
                    guncelle();
                }
            });
        }

        void baslat() {
            buton.setDisable(true);
            guncelle();
            zaman.play();
        }

        void guncelle() {
            String e = eposta.getText();
            if (yonetici.kilitKalanSaniye(e) > 0) {
                mesajGoster(mesaj, yonetici.kilitMesaji(e), HATA);
                return;
            }
            zaman.stop();
            buton.setDisable(false);
            mesajGoster(mesaj, bittiMesaji, BILGI);
        }
    }

    // ---------- kayit ----------

    private VBox kayitFormuKur() {
        kayitAd.setId("kayitAd");
        kayitAd.setPromptText("Ayşe Yılmaz");
        kayitEposta.setId("kayitEposta");
        kayitEposta.setPromptText("ornek@airbridge.com");
        kayitSifre.setId("kayitSifre");
        kayitTekrar.setId("kayitTekrar");

        BooleanSupplier denendi = () -> kayitDenendi;
        adAlan = new DogrulananAlan(kayitAd, odakIsaretle(alan(Ikon.KISI, kayitAd, "alan-buyuk")),
                KullaniciYoneticisi::adHatasi, KullaniciYoneticisi.AD_MAX, denendi);
        epostaAlan = new DogrulananAlan(kayitEposta, odakIsaretle(alan(Ikon.POSTA, kayitEposta, "alan-buyuk")),
                KullaniciYoneticisi::epostaHatasi, KullaniciYoneticisi.EPOSTA_MAX, denendi);
        sifreAlan = new DogrulananAlan(kayitSifre, sifreKutusu(kayitSifre, "En az 8 karakter", this::kayitOl),
                s -> KullaniciYoneticisi.sifreHatasi(s, kayitEposta.getText(), kayitAd.getText()),
                KullaniciYoneticisi.SIFRE_MAX, denendi);
        tekrarAlan = new DogrulananAlan(kayitTekrar, sifreKutusu(kayitTekrar, "Şifrenizi tekrar yazın", this::kayitOl),
                s -> KullaniciYoneticisi.tekrarHatasi(kayitSifre.getText(), s), KullaniciYoneticisi.SIFRE_MAX, denendi);

        // sifre kurali ad ve e-postaya, tekrar da sifreye bagli: biri degisince digeri yeniden denetlenir
        // guc gostergesi de ad/e-posta kuralina bagli (adi iceren sifre Guclu gorunmesin)
        kayitAd.textProperty().addListener((o, a, b) -> {
            sifreAlan.kontrolEt();
            sifreGostergeleriniGuncelle(kayitSifre.getText());
        });
        kayitEposta.textProperty().addListener((o, a, b) -> {
            sifreAlan.kontrolEt();
            sifreGostergeleriniGuncelle(kayitSifre.getText());
        });
        kayitSifre.textProperty().addListener((o, a, b) -> {
            tekrarAlan.kontrolEt();
            sifreGostergeleriniGuncelle(b);
        });
        kayitAd.setOnAction(e -> kayitOl());
        kayitEposta.setOnAction(e -> kayitOl());

        kayitBtn = btn("Hesap Oluştur", Ikon.ONAY, "btn-ana", "btn-buyuk");
        kayitBtn.setId("kayitBtn");
        kayitBtn.setMaxWidth(Double.MAX_VALUE);
        kayitBtn.setOnAction(e -> kayitOl());

        kayitOnay.setId("kayitOnay");
        kayitOnay.setWrapText(true);
        kayitOnay.setMinHeight(Region.USE_PREF_SIZE);
        kayitOnayHata.setId("kayitOnayHata");
        kayitOnayHata.setWrapText(true);
        kayitOnayHata.setMinHeight(Region.USE_PREF_SIZE);
        gizle(kayitOnayHata);
        kayitOnay.selectedProperty().addListener((o, a, secili) -> {
            if (secili) onayHatasiGoster(false);
        });

        VBox sifreBolum = new VBox(6, lbl("Şifre", "alan-etiket"), sifreAlan.kutu, sifreAlan.hataYazi,
                sifreAlan.sinirYazi, gucGostergesi(), kuralListesi());
        sifreGostergeleriniGuncelle("");
        return new VBox(14,
                basliklar("Hesap oluşturun", "Bilgilerinizi girin, hesabınız hemen hazır olsun."),
                kayitMesaj,
                adAlan.bolum("Ad Soyad"),
                epostaAlan.bolum("E-posta"),
                sifreBolum,
                tekrarAlan.bolum("Şifre Tekrar"),
                new VBox(6, kayitOnay, kayitOnayHata),
                kayitBtn);
    }

    // Onay kutusu isaretli degilse kutuyu kirmizi yapar ve nedenini yazar
    private boolean onayKontrol() {
        boolean isaretli = kayitOnay.isSelected();
        onayHatasiGoster(!isaretli);
        return isaretli;
    }

    private void onayHatasiGoster(boolean goster) {
        kayitOnay.getStyleClass().remove("onay-hata");
        if (!goster) {
            gizle(kayitOnayHata);
            return;
        }
        kayitOnay.getStyleClass().add("onay-hata");
        kayitOnayHata.setVisible(true);
        kayitOnayHata.setManaged(true);
    }

    private void kayitOl() {
        if (kayitBtn.isDisabled()) {
            return;
        }
        kayitDenendi = true;
        // & ile hepsi calissin: her alanin hatasi ayni anda gorunsun
        boolean gecerli = adAlan.kontrolEt() & epostaAlan.kontrolEt() & sifreAlan.kontrolEt() & tekrarAlan.kontrolEt()
                & onayKontrol();
        if (!gecerli) {
            mesajGoster(kayitMesaj, "Lütfen işaretli alanları düzeltin.", HATA);
            return;
        }
        String hata = yonetici.hesapOlustur(kayitAd.getText(), kayitEposta.getText(),
                kayitSifre.getText(), kayitTekrar.getText());
        if (hata != null) {
            if (KullaniciYoneticisi.HATA_ZATEN_VAR.equals(hata)) {
                epostaAlan.hataGoster(hata);
            }
            mesajGoster(kayitMesaj, hata, HATA);
            return;
        }

        String eposta = KullaniciYoneticisi.epostaNormallestir(kayitEposta.getText());
        kayitDenendi = false;
        kayitAd.clear();
        kayitEposta.clear();
        formlariTemizle(); // sifreler, onay, goster modu, hatalar ve ust mesaj da temizlenir
        // otomatik giris yok: once kod kaydedilir, sonra kullanici sifresiyle girer
        kurtarmaGoster(yonetici.sonKurtarmaKodu(), "Hesabınız oluşturuldu",
                "Aşağıdaki kurtarma kodunu şimdi kaydedin. Şifrenizi unutursanız yeni şifreyi bu kodla belirlersiniz.",
                eposta, "Hesabınız oluşturuldu, giriş yapabilirsiniz.");
    }

    // ---------- sifremi unuttum ----------

    private VBox sifirlaFormuKur() {
        sifirlaEposta.setId("sifirlaEposta");
        sifirlaEposta.setPromptText("ornek@airbridge.com");
        sifirlaKod.setId("sifirlaKod");
        sifirlaKod.setPromptText("XXXX-XXXX-XXXX-XXXX");
        sifirlaSifre.setId("sifirlaSifre");
        sifirlaTekrar.setId("sifirlaTekrar");

        // kayittaki canli dogrulama yardimcilari; ad bilinmedigi icin sifre kuralina ad verilmez
        // (ad kurali hesap dogrulandiktan sonra KullaniciYoneticisi'nde bakilir)
        BooleanSupplier denendi = () -> sifirlaDenendi;
        sifirlaEpostaAlan = new DogrulananAlan(sifirlaEposta,
                odakIsaretle(alan(Ikon.POSTA, sifirlaEposta, "alan-buyuk")),
                KullaniciYoneticisi::epostaHatasi, KullaniciYoneticisi.EPOSTA_MAX, denendi);
        sifirlaKodAlan = new DogrulananAlan(sifirlaKod, odakIsaretle(alan(Ikon.KILIT, sifirlaKod, "alan-buyuk")),
                GirisEkrani::kodHatasi, KOD_MAX, denendi);
        sifirlaSifreAlan = new DogrulananAlan(sifirlaSifre, sifreKutusu(sifirlaSifre, "En az 8 karakter", this::sifirla),
                s -> KullaniciYoneticisi.sifreHatasi(s, sifirlaEposta.getText(), null),
                KullaniciYoneticisi.SIFRE_MAX, denendi);
        sifirlaTekrarAlan = new DogrulananAlan(sifirlaTekrar,
                sifreKutusu(sifirlaTekrar, "Yeni şifrenizi tekrar yazın", this::sifirla),
                s -> KullaniciYoneticisi.tekrarHatasi(sifirlaSifre.getText(), s), KullaniciYoneticisi.SIFRE_MAX, denendi);
        sifirlaEposta.textProperty().addListener((o, a, b) -> sifirlaSifreAlan.kontrolEt());
        sifirlaSifre.textProperty().addListener((o, a, b) -> sifirlaTekrarAlan.kontrolEt());
        sifirlaEposta.setOnAction(e -> sifirla());
        sifirlaKod.setOnAction(e -> sifirla());

        sifirlaBtn = btn("Şifreyi Sıfırla", Ikon.ONAY, "btn-ana", "btn-buyuk");
        sifirlaBtn.setId("sifirlaBtn");
        sifirlaBtn.setMaxWidth(Double.MAX_VALUE);
        sifirlaBtn.setOnAction(e -> sifirla());
        sifirlaSayim = new GeriSayim(sifirlaEposta, sifirlaBtn, sifirlaMesaj, "Tekrar deneyebilirsiniz.");

        Button geri = btn("Girişe dön", Ikon.SOL, "btn-hayalet", "btn-kucuk");
        geri.setId("sifirlaGeri");
        geri.setContentDisplay(ContentDisplay.LEFT);
        geri.setFocusTraversable(true);
        geri.setOnAction(e -> modDegistir(false));

        return new VBox(14,
                satir(0, geri),
                basliklar("Şifrenizi sıfırlayın",
                        "Hesap oluştururken size gösterilen kurtarma koduyla yeni bir şifre belirleyin."),
                sifirlaMesaj,
                sifirlaEpostaAlan.bolum("E-posta"),
                sifirlaKodAlan.bolum("Kurtarma Kodu"),
                sifirlaSifreAlan.bolum("Yeni Şifre"),
                sifirlaTekrarAlan.bolum("Yeni Şifre Tekrar"),
                sifirlaBtn);
    }

    // Bicim kurali KullaniciYoneticisi ile ayni (bosluk ve '-' sayilmaz, 16 gecerli karakter)
    private static String kodHatasi(String kod) {
        if (kod == null || kod.isBlank()) {
            return "Kurtarma kodu boş bırakılamaz.";
        }
        if (KullaniciYoneticisi.kurtarmaKoduNormallestir(kod) == null) {
            return "Kurtarma kodu 16 harf ve rakamdan oluşur (XXXX-XXXX-XXXX-XXXX).";
        }
        return null;
    }

    private void sifirlamaAc() {
        formlariTemizle();
        sifirlaEposta.setText(girisEposta.getText()); // giriste yazilan e-posta tekrar yazilmasin
        gorunumAyarla(sifirlaFormu);
    }

    private void sifirla() {
        if (sifirlaBtn.isDisabled()) {
            return;
        }
        String eposta = sifirlaEposta.getText();
        if (yonetici.kilitKalanSaniye(eposta) > 0) {
            sifirlaSayim.baslat();
            return;
        }
        sifirlaDenendi = true;
        boolean gecerli = sifirlaEpostaAlan.kontrolEt() & sifirlaKodAlan.kontrolEt()
                & sifirlaSifreAlan.kontrolEt() & sifirlaTekrarAlan.kontrolEt();
        if (!gecerli) {
            mesajGoster(sifirlaMesaj, "Lütfen işaretli alanları düzeltin.", HATA);
            return;
        }
        String hata = yonetici.sifreSifirla(eposta, sifirlaKod.getText(), sifirlaSifre.getText(),
                sifirlaTekrar.getText());
        if (hata != null) {
            // yanlis kod giristeki gibi sayilir; 5. hatada kilit geri sayimi baslar
            if (yonetici.kilitKalanSaniye(eposta) > 0) {
                sifirlaSayim.baslat();
                return;
            }
            mesajGoster(sifirlaMesaj, hata, HATA);
            return;
        }
        String normalEposta = KullaniciYoneticisi.epostaNormallestir(eposta);
        formlariTemizle(); // eski kod ve yeni sifre formda kalmasin
        kurtarmaGoster(yonetici.sonKurtarmaKodu(), "Şifreniz yenilendi",
                "Eski kurtarma kodunuz artık geçersiz. Aşağıdaki yeni kodu şimdi kaydedin.",
                normalEposta, "Şifreniz yenilendi, yeni şifrenizle giriş yapabilirsiniz.");
    }

    // ---------- kurtarma kodu paneli ----------

    private VBox kurtarmaPaneliKur() {
        kurtarmaAlt.setWrapText(true);
        kurtarmaAlt.setMinHeight(Region.USE_PREF_SIZE);
        kurtarmaKodu.setId("kurtarmaKodu");
        kurtarmaKodu.setMinWidth(Region.USE_PREF_SIZE); // kod asla "..." ile kisalmasin

        kurtarmaKopyala = btn("Kopyala", null, "btn-ikincil", "btn-kucuk");
        kurtarmaKopyala.setId("kurtarmaKopyala");
        kurtarmaKopyala.setFocusTraversable(true);
        kurtarmaKopyala.setOnAction(e -> {
            ClipboardContent icerik = new ClipboardContent();
            icerik.putString(kurtarmaKodu.getText());
            Clipboard.getSystemClipboard().setContent(icerik);
            kurtarmaKopyala.setText("Kopyalandı");
        });
        HBox kodKutu = satir(12, kurtarmaKodu, esnek(), kurtarmaKopyala);
        kodKutu.getStyleClass().add("kurtarma-kod-kutu");

        HBox uyari = mesajKutusu("kurtarmaUyari");
        mesajGoster(uyari, "Bu kod bir daha gösterilmez. Şifrenizi unutursanız hesabınıza yalnızca "
                + "bu kodla yeniden erişebilirsiniz.", UYARI);

        kurtarmaOnay.setId("kurtarmaOnay");
        kurtarmaOnay.setWrapText(true);
        kurtarmaOnay.setMinHeight(Region.USE_PREF_SIZE);

        Button devam = btn("Devam", Ikon.ILERI, "btn-ana", "btn-buyuk");
        devam.setId("kurtarmaDevam");
        devam.setContentDisplay(ContentDisplay.RIGHT);
        devam.setMaxWidth(Double.MAX_VALUE);
        devam.setFocusTraversable(true);
        // kod kaydedildigi onaylanmadan gecilmesin
        devam.disableProperty().bind(kurtarmaOnay.selectedProperty().not());
        devam.setOnAction(e -> kurtarmaBitir());

        VBox panel = new VBox(16, new VBox(6, kurtarmaBaslik, kurtarmaAlt), kodKutu, uyari, kurtarmaOnay, devam);
        panel.setId("kurtarmaPanel");
        return panel;
    }

    private void kurtarmaGoster(String kod, String baslik, String aciklama, String eposta, String girisMesaji) {
        devamEposta = eposta;
        devamMesaji = girisMesaji;
        kurtarmaBaslik.setText(baslik);
        kurtarmaAlt.setText(aciklama);
        kurtarmaKodu.setText(kod);
        kurtarmaKopyala.setText("Kopyala");
        kurtarmaOnay.setSelected(false);
        gorunumAyarla(kurtarmaPaneli);
        kurtarmaOnay.requestFocus();
    }

    // Devam: kod ekrandan silinir, giris formu e-posta dolu ve basari mesajiyla acilir
    private void kurtarmaBitir() {
        kurtarmaKodu.setText("");
        modDegistir(false);
        girisEposta.setText(devamEposta);
        mesajGoster(girisMesaj, devamMesaji, BASARI);
        girisSifre.requestFocus();
    }

    private HBox gucGostergesi() {
        HBox cubuklar = new HBox(6);
        for (int i = 0; i < gucCubuklari.length; i++) {
            Region r = new Region();
            r.setMinHeight(5);
            r.setPrefHeight(5);
            r.setMaxHeight(5);
            gucCubuklari[i] = buyut(r);
            cubuklar.getChildren().add(r);
        }
        gucYazi = lbl("", "alan-ipucu");
        gucYazi.setId("sifreGuc");
        gucYazi.setMinWidth(Region.USE_PREF_SIZE);
        HBox h = satir(12, buyut(cubuklar), gucYazi);
        h.setStyle("-fx-padding: 4 0 0 0;");
        return h;
    }

    private GridPane kuralListesi() {
        GridPane g = new GridPane();
        g.setHgap(16);
        g.setVgap(4);
        for (int s = 0; s < 2; s++) {
            ColumnConstraints k = new ColumnConstraints();
            k.setPercentWidth(50);
            g.getColumnConstraints().add(k);
        }
        for (int i = 0; i < KURALLAR.length; i++) {
            kuralIkonlari[i] = Ikon.of(Ikon.ONAY, 13);
            Label yazi = lbl(KURALLAR[i], "alan-ipucu");
            yazi.setMinWidth(Region.USE_PREF_SIZE);
            g.add(satir(6, kuralIkonlari[i], yazi), i % 2, i / 2);
        }
        return g;
    }

    private void sifreGostergeleriniGuncelle(String sifre) {
        boolean[] tamam = {
                sifre.codePointCount(0, sifre.length()) >= 8,
                KullaniciYoneticisi.buyukHarfVar(sifre),
                KullaniciYoneticisi.kucukHarfVar(sifre),
                KullaniciYoneticisi.rakamVar(sifre),
                !sifre.isEmpty() && KullaniciYoneticisi.sifreKarakterHatasi(sifre) == null};
        for (int i = 0; i < tamam.length; i++) {
            kuralIkonlari[i].getStyleClass().removeAll("ikon-yesil", "ikon-soluk");
            kuralIkonlari[i].getStyleClass().add(tamam[i] ? "ikon-yesil" : "ikon-soluk");
        }

        if (sifre.isEmpty()) {
            for (Region r : gucCubuklari) {
                r.setStyle("-fx-background-color: -c-border; -fx-background-radius: 3;");
            }
            gucYazi.setText("Şifre gücü");
            gucYazi.setStyle("");
            return;
        }
        int guc = KullaniciYoneticisi.sifreGucu(sifre, kayitEposta.getText(), kayitAd.getText());
        for (int i = 0; i < gucCubuklari.length; i++) {
            String renk = i <= guc ? GUC_RENK[guc] : "-c-border";
            gucCubuklari[i].setStyle("-fx-background-color: " + renk + "; -fx-background-radius: 3;");
        }
        gucYazi.setText("Şifre gücü: " + GUC_ADLARI[guc]);
        gucYazi.setStyle("-fx-text-fill: " + GUC_YAZI_RENK[guc] + "; -fx-font-weight: bold;");
    }

    // Bir form alani: kutusu, altindaki kendi hata yazisi ve kurali
    private final class DogrulananAlan {
        final TextInputControl girdi;
        final HBox kutu;
        final Label hataYazi = lbl("", "alan-hata-yazi");
        final Kural kural;
        final Label sinirYazi;
        final BooleanSupplier denendi; // alanin formu gonderilmeye calisildi mi

        DogrulananAlan(TextInputControl girdi, HBox kutu, Kural kural, int enCok, BooleanSupplier denendi) {
            this.girdi = girdi;
            this.kutu = kutu;
            this.kural = kural;
            this.denendi = denendi;
            sinirKoy(girdi, enCok);
            sinirYazi = sinirIpucu(girdi, enCok);
            hataYazi.setId(girdi.getId() + "Hata");
            hataYazi.setWrapText(true);
            hataYazi.setMinHeight(Region.USE_PREF_SIZE);
            gizle(hataYazi);
            // canli: yazarken ve alandan cikarken
            girdi.textProperty().addListener((o, a, b) -> kontrolEt());
            kutu.focusWithinProperty().addListener((o, a, icinde) -> {
                if (!icinde) kontrolEt();
            });
        }

        VBox bolum(String etiket) {
            return new VBox(6, lbl(etiket, "alan-etiket"), kutu, hataYazi, sinirYazi);
        }

        // Gecerliyse true. Bos alan hatasi sadece gonderim denendikten sonra gosterilir.
        boolean kontrolEt() {
            String deger = girdi.getText();
            String hata = kural.hata(deger);
            boolean goster = hata != null && (!deger.isEmpty() || denendi.getAsBoolean());
            hataGoster(goster ? hata : null);
            return hata == null;
        }

        void hataGoster(String hata) {
            kutu.getStyleClass().remove("alan-hata");
            if (hata == null) {
                gizle(hataYazi);
                return;
            }
            kutu.getStyleClass().add("alan-hata");
            hataYazi.setText(hata);
            hataYazi.setVisible(true);
            hataYazi.setManaged(true);
        }
    }

    // ---------- ortak parcalar ----------

    private static VBox basliklar(String baslik, String alt) {
        Label altYazi = lbl(alt, "giris-form-alt");
        altYazi.setWrapText(true);
        altYazi.setMinHeight(Region.USE_PREF_SIZE);
        return new VBox(6, lbl(baslik, "giris-form-baslik"), altYazi);
    }

    // Sifre kutusu: goz ikonu gizli/acik metin arasinda gecis yapar (iki alan ayni metne bagli)
    private HBox sifreKutusu(PasswordField gizli, String ipucu, Runnable gonder) {
        gizli.setPromptText(ipucu);
        HBox.setHgrow(gizli, Priority.ALWAYS);
        TextField acik = new TextField();
        acik.setId(gizli.getId() + "Acik");
        acik.setPromptText(ipucu);
        // goster modunda da ayni sinir gecsin
        sinirKoy(gizli, KullaniciYoneticisi.SIFRE_MAX);
        sinirKoy(acik, KullaniciYoneticisi.SIFRE_MAX);
        acik.setManaged(false);
        acik.setVisible(false);
        HBox.setHgrow(acik, Priority.ALWAYS);
        acik.textProperty().bindBidirectional(gizli.textProperty());
        gizli.setOnAction(e -> gonder.run());
        acik.setOnAction(e -> gonder.run());

        Region goz = Ikon.of(Ikon.GOZ, 17);
        goz.setCursor(Cursor.HAND);
        goz.setAccessibleText("Şifreyi göster veya gizle");
        Tooltip.install(goz, new Tooltip("Şifreyi göster / gizle"));
        goz.setOnMouseClicked(e -> {
            boolean goster = !acik.isVisible();
            gosterAyarla(gizli, acik, goz, goster);
            TextField odak = goster ? acik : gizli;
            odak.requestFocus();
            odak.end();
        });
        sifreGizleyiciler[gizleyiciSayisi++] = () -> gosterAyarla(gizli, acik, goz, false);

        HBox kutu = satir(8, Ikon.of(Ikon.KILIT, 16), gizli, acik, goz);
        kutu.getStyleClass().addAll("alan", "alan-buyuk");
        return odakIsaretle(kutu);
    }

    private static void gosterAyarla(PasswordField gizli, TextField acik, Region goz, boolean goster) {
        acik.setVisible(goster);
        acik.setManaged(goster);
        gizli.setVisible(!goster);
        gizli.setManaged(!goster);
        goz.setStyle(goster ? "-fx-background-color: -c-primary;" : "");
    }

    // Sinir yazarken uygulanir: fazla yazilan karakter reddedilir, yapistirilan metin sigan kadar kirpilir
    static void sinirKoy(TextInputControl girdi, int enCok) {
        girdi.setTextFormatter(new TextFormatter<String>(degisiklik -> {
            int fazla = degisiklik.getControlNewText().length() - enCok;
            if (fazla <= 0) {
                return degisiklik;
            }
            String eklenen = degisiklik.getText();
            int kalan = eklenen.length() - fazla;
            if (kalan <= 0) {
                return null; // alan dolu, yeni karakter girmez
            }
            if (Character.isHighSurrogate(eklenen.charAt(kalan - 1))) {
                kalan--; // emoji gibi iki parcali karakter yarida bolunmesin
            }
            degisiklik.setText(eklenen.substring(0, kalan));
            // setText imleci kaydirmaz; imlec kirpilan metnin sonunda kalsin
            int imlec = degisiklik.getRangeStart() + kalan;
            degisiklik.selectRange(imlec, imlec);
            return degisiklik;
        }));
    }

    private static Label sinirIpucu(TextInputControl girdi, int enCok) {
        Label ipucu = lbl("En fazla " + enCok + " karakter girilebilir.", "alan-ipucu");
        ipucu.setId(girdi.getId() + "Sinir");
        gizle(ipucu);
        girdi.textProperty().addListener((o, a, yeni) -> {
            boolean dolu = yeni.length() >= enCok;
            ipucu.setVisible(dolu);
            ipucu.setManaged(dolu);
        });
        return ipucu;
    }

    static HBox odakIsaretle(HBox kutu) {
        kutu.focusWithinProperty().addListener((o, a, icinde) -> {
            kutu.getStyleClass().remove("alan-odak");
            if (icinde) kutu.getStyleClass().add("alan-odak");
        });
        return kutu;
    }

    static HBox mesajKutusu(String id) {
        Label yazi = new Label();
        yazi.setId(id + "Yazi");
        yazi.setWrapText(true);
        yazi.setMinHeight(Region.USE_PREF_SIZE);
        yazi.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(yazi, Priority.ALWAYS);
        HBox kutu = new HBox(10, Ikon.of(Ikon.BILGI, 16), yazi);
        kutu.setId(id);
        kutu.setAlignment(Pos.CENTER_LEFT);
        gizle(kutu);
        return kutu;
    }

    static void mesajGoster(HBox kutu, String metin, String[] tur) {
        kutu.setStyle("-fx-background-color: " + tur[0] + "; -fx-background-radius: 10; -fx-padding: 10 12;");
        kutu.getChildren().set(0, Ikon.of(tur[2], 16, tur[3]));
        Label yazi = (Label) kutu.getChildren().get(1);
        yazi.setText(metin);
        yazi.setStyle("-fx-text-fill: " + tur[1] + "; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        kutu.setVisible(true);
        kutu.setManaged(true);
    }

    static void gizle(Node n) {
        n.setVisible(false);
        n.setManaged(false);
    }

    // ---------- sol marka paneli ----------

    private static VBox solPanel(int ucusSayisi, int pistSayisi, int yolcuSayisi) {
        StackPane logo = sinif(new StackPane(Ikon.of(Ikon.UCAK, 22, "ikon-beyaz")), "logo", "logo-buyuk");
        HBox marka = satir(12, logo, new VBox(1,
                lbl("AirBridge", "marka-ad", "marka-ad-buyuk"),
                lbl("Uçuş Planlama ve Takip Sistemi", "marka-alt")));

        Label baslik = lbl("Gökyüzünü tek ekrandan\nyönetin.", "giris-manset");
        Label aciklama = lbl("Uçuşları planlayın, pistleri yönetin ve yolcuları saniyeler içinde bulun.\n"
                + "Bağlı liste, hash tablosu, BST ve kuyruk — hepsi tek bir arayüzde.", "giris-aciklama");
        // Yazilar dikeyde ezilip satir kaybetmesin; dar panelde alt satira kayabilsin
        baslik.setWrapText(true);
        baslik.setMinHeight(Region.USE_PREF_SIZE);
        aciklama.setWrapText(true);
        aciklama.setMinHeight(Region.USE_PREF_SIZE);

        HBox istatistik = satir(40,
                girisIstatistik(String.valueOf(ucusSayisi), "kayıtlı uçuş"),
                girisIstatistik(String.valueOf(pistSayisi), "aktif pist"),
                girisIstatistik(String.valueOf(yolcuSayisi), "kayıtlı yolcu"));

        VBox sol = new VBox(28, marka, esnek(), baslik, aciklama, olcekliHarita(rotaHaritasi()), esnek(), istatistik);
        sol.getStyleClass().add("giris-sol");
        sol.setPrefWidth(720);
        HBox.setHgrow(sol, Priority.ALWAYS);
        return sol;
    }

    private static VBox girisIstatistik(String deger, String ad) {
        return new VBox(2, lbl(deger, "giris-ist-deger"), lbl(ad, "giris-ist-ad"));
    }

    // Harita 600x260 cizilir; yer azsa en-boy orani korunarak kucultulur
    private static Pane olcekliHarita(Pane harita) {
        Scale olcek = new Scale(1, 1, 0, 0);
        harita.getTransforms().add(olcek);
        Pane kutu = new Pane(harita);
        kutu.setMinSize(240, 104);
        kutu.setPrefSize(600, 260);
        kutu.setMaxSize(600, 260);
        Runnable olcekle = () -> {
            double s = Math.min(1, Math.min(kutu.getWidth() / 600, kutu.getHeight() / 260));
            olcek.setX(s);
            olcek.setY(s);
        };
        kutu.widthProperty().addListener((o, a, b) -> olcekle.run());
        kutu.heightProperty().addListener((o, a, b) -> olcekle.run());
        return kutu;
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
        // Ucak yalniz suslemedir; ustune ucus numarasi yazilmaz (gercek veride olmayan uydurma ucus gosterilmesin)
        p.getChildren().add(ucak);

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
