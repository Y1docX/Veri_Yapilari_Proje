package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.UcusKurallari;
import airbridge.YolcuKurallari;
import airbridge.datastructures.PistKuyrugu;
import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.FlightStatus;
import airbridge.model.Oturum;
import airbridge.model.UcusNode;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.function.IntConsumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public final class UcusOperasyonEkrani {
    private static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private UcusOperasyonEkrani() {
    }

    public static Parent olustur(
            UcusBagliListe ucusListesi,
            UcusHashTable ucusHashTablosu,
            PistVeDiziler kule,
            PistKuyrugu pistKuyrugu,
            int kuyrukSayisi,
            Oturum oturum,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap,
            Runnable ekraniYenile) {

        UcusNode[] tumUcuslar = tumUcuslariAl(ucusListesi);
        ObservableList<UcusNode> tabloVerisi = FXCollections.observableArrayList(tumUcuslar);

        // Aktif durum filtresi (null = Tumu)
        final FlightStatus[] seciliDurum = {null};

        // --- Ust filtre cubugu ---
        TextField aramaTf = new TextField();
        aramaTf.setPromptText("Kod, şehir veya uçak ara");
        HBox aramaKutusu = alan(Ikon.FILTRE, aramaTf);
        aramaKutusu.setMinWidth(180);
        aramaKutusu.setPrefWidth(240);
        aramaKutusu.setMaxWidth(240);

        Button excelBtn = btn("Excel'e Aktar", Ikon.INDIR, "btn-ikincil");

        HBox cipTumu = cip("Tümü", String.valueOf(tumUcuslar.length), true);
        HBox cipZamaninda = cip("Zamanında", String.valueOf(say(tumUcuslar, FlightStatus.ZAMANINDA)), false);
        HBox cipGecikmeli = cip("Gecikmeli", String.valueOf(say(tumUcuslar, FlightStatus.GECIKMELI)), false);
        HBox cipHavada = cip("Havada", String.valueOf(say(tumUcuslar, FlightStatus.HAVADA)), false);
        HBox cipIndi = cip("İndi", String.valueOf(say(tumUcuslar, FlightStatus.INDI)), false);
        HBox cipIptal = cip("İptal", String.valueOf(say(tumUcuslar, FlightStatus.IPTAL)), false);

        HBox[] tumCipler = {cipTumu, cipZamaninda, cipGecikmeli, cipHavada, cipIndi, cipIptal};

        Label sayacLbl = lbl(tumUcuslar.length + " uçuş gösteriliyor", "kucuk-soluk");

        Runnable filtrele = () -> {
            // Locale.ROOT: Turkce sistemde "IST" -> "ıst" olup "ist" aramasini kacirmasin
            String q = aramaTf.getText() == null ? "" : aramaTf.getText().trim().toLowerCase(Locale.ROOT);
            UcusNode[] gecici = new UcusNode[tumUcuslar.length];
            int adet = 0;
            for (UcusNode u : tumUcuslar) {
                if (seciliDurum[0] != null && u.durum != seciliDurum[0]) {
                    continue;
                }
                if (!q.isEmpty()) {
                    String birlesik = (u.ucusKodu + " " + u.havayolu + " " + u.ucakId + " "
                            + u.kalkisYeri + " " + u.varisYeri).toLowerCase(Locale.ROOT);
                    if (!birlesik.contains(q)) {
                        continue;
                    }
                }
                gecici[adet] = u;
                adet++;
            }
            // setAll tam boyutlu dizi ister
            UcusNode[] sonuc = new UcusNode[adet];
            for (int i = 0; i < adet; i++) {
                sonuc[i] = gecici[i];
            }
            tabloVerisi.setAll(sonuc);
            sayacLbl.setText(tumUcuslar.length + " uçuştan " + adet + " tanesi gösteriliyor");
        };

        cipBagla(cipTumu, null, tumCipler, seciliDurum, filtrele);
        cipBagla(cipZamaninda, FlightStatus.ZAMANINDA, tumCipler, seciliDurum, filtrele);
        cipBagla(cipGecikmeli, FlightStatus.GECIKMELI, tumCipler, seciliDurum, filtrele);
        cipBagla(cipHavada, FlightStatus.HAVADA, tumCipler, seciliDurum, filtrele);
        cipBagla(cipIndi, FlightStatus.INDI, tumCipler, seciliDurum, filtrele);
        cipBagla(cipIptal, FlightStatus.IPTAL, tumCipler, seciliDurum, filtrele);

        aramaTf.textProperty().addListener((o, a, b) -> filtrele.run());

        // Dar pencerede cipler kesilmek yerine alt satira gecsin
        FlowPane cipKutusu = new FlowPane(8, 8,
                cipTumu, cipZamaninda, cipGecikmeli, cipHavada, cipIndi, cipIptal);
        cipKutusu.setAlignment(Pos.CENTER_LEFT);
        buyut(cipKutusu);

        HBox filtreler = satir(8, cipKutusu, aramaKutusu, excelBtn);
        // cipler iki satira inince arama kutusu uzamasin
        filtreler.setFillHeight(false);

        // --- Ucus tablosu ---
        TableView<UcusNode> tablo = new TableView<>(tabloVerisi);
        tablo.getStyleClass().add("tablo");
        tablo.setFixedCellSize(64);
        tablo.setPlaceholder(lbl("Henüz eşleşen uçuş bulunamadı.", "kucuk-soluk"));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        // Kritik sutunlarin (kod, rota, saat, durum) en kucuk genisligi var, yazilari kesilmez.
        TableColumn<UcusNode, UcusNode> ucusKolon = FxBilesen.<UcusNode>kolon("UÇUŞ", 175, u -> satir(12,
                havayoluRozeti(u, 34),
                new VBox(2, tamGoster(lbl(u.ucusKodu, "kalin")), lbl(u.havayolu, "kucuk-soluk"))));
        ucusKolon.setMinWidth(130);

        TableColumn<UcusNode, UcusNode> rotaKolon = FxBilesen.<UcusNode>kolon("ROTA", 165, u -> new VBox(2,
                tamGoster(lbl(sehirKodu(u.kalkisYeri) + "  →  " + sehirKodu(u.varisYeri), "kalin")),
                tamGoster(lbl(sehirAdi(u.kalkisYeri) + " – " + sehirAdi(u.varisYeri), "kucuk-soluk"))));
        rotaKolon.setMinWidth(130);

        TableColumn<UcusNode, UcusNode> ucakKolon = FxBilesen.<UcusNode>kolon("UÇAK", 90, u -> lbl(u.ucakId, "mono"));
        ucakKolon.setMinWidth(85);

        TableColumn<UcusNode, UcusNode> saatKolon = FxBilesen.<UcusNode>kolon("SAAT", 125, u -> new VBox(2,
                tamGoster(lbl(u.kalkisSaati + " – " + u.varisSaati, "kalin")),
                tamGoster(lbl(u.tarih, "kucuk-soluk"))));
        saatKolon.setMinWidth(115);

        TableColumn<UcusNode, UcusNode> dolulukKolon = FxBilesen.<UcusNode>kolon("DOLULUK", 120, u -> {
            int yolcu = u.yolcular.yolcuSayisi();
            double oran = (double) yolcu / YolcuKurallari.KAPASITE;
            boolean iptal = u.durum == FlightStatus.IPTAL;
            return new VBox(6,
                    tamGoster(lbl(iptal ? "—" : "%" + Math.round(oran * 100) + "  ·  " + yolcu + "/" + YolcuKurallari.KAPASITE, "kucuk")),
                    cubuk(iptal ? 0 : oran, 84, dolulukTuru(oran)));
        });
        dolulukKolon.setMinWidth(120);

        TableColumn<UcusNode, UcusNode> durumKolon = FxBilesen.<UcusNode>kolon("DURUM", 150, u -> pill(u.durum));
        durumKolon.setMinWidth(150);

        tablo.getColumns().add(ucusKolon);
        tablo.getColumns().add(rotaKolon);
        tablo.getColumns().add(ucakKolon);
        tablo.getColumns().add(saatKolon);
        tablo.getColumns().add(dolulukKolon);
        tablo.getColumns().add(durumKolon);

        // Dar tabloda yazilari kesmek yerine kritik olmayan sutunlari gizle
        // (ucak kodu secim cubugunda da yazar).
        double kritikGenislik = ucusKolon.getMinWidth() + rotaKolon.getMinWidth()
                + saatKolon.getMinWidth() + durumKolon.getMinWidth();
        double dolulukSiniri = kritikGenislik + dolulukKolon.getMinWidth() + 4;
        dolulukKolon.visibleProperty().bind(tablo.widthProperty().greaterThan(dolulukSiniri));
        ucakKolon.visibleProperty().bind(tablo.widthProperty().greaterThan(dolulukSiniri + ucakKolon.getMinWidth()));
        dikeyBuyut(tablo);

        // --- Secim aksiyon cubugu ---
        Label seciliKodLbl = lbl("Tablodan bir uçuş seçin", "kalin");
        Label seciliDetayLbl = lbl("", "kucuk-soluk");
        // bos detay satiri yer kaplamasin, baslik ortada dursun
        seciliDetayLbl.managedProperty().bind(seciliDetayLbl.textProperty().isNotEmpty());
        Button durumBtn = btn("Durum Güncelle", Ikon.DUZENLE, "btn-ikincil", "btn-kucuk");
        Button erteleBtn = btn("Saat Ertele", Ikon.SAAT, "btn-ikincil", "btn-kucuk");
        Button silBtn = btn("Sil", Ikon.SIL, "btn-tehlike", "btn-kucuk");
        durumBtn.setDisable(true);
        erteleBtn.setDisable(true);
        silBtn.setDisable(true);

        tablo.getSelectionModel().selectedItemProperty().addListener((o, eski, yeni) -> {
            boolean secili = yeni != null;
            durumBtn.setDisable(!secili);
            erteleBtn.setDisable(!secili);
            silBtn.setDisable(!secili);
            if (secili) {
                seciliKodLbl.setText(yeni.ucusKodu + " seçildi");
                seciliDetayLbl.setText(sehirKodu(yeni.kalkisYeri) + " → " + sehirKodu(yeni.varisYeri)
                        + " · " + yeni.kalkisSaati + " · " + yeni.ucakId + " · " + yeni.durum.getLabel());
            } else {
                seciliKodLbl.setText("Tablodan bir uçuş seçin");
                seciliDetayLbl.setText("");
            }
        });

        durumBtn.setOnAction(e -> {
            UcusNode secilen = tablo.getSelectionModel().getSelectedItem();
            if (secilen == null) return;
            // Enum adlari yerine Turkce etiketler listelenir, secim geri enum'a cevrilir
            FlightStatus[] durumlar = FlightStatus.values();
            String[] etiketler = new String[durumlar.length];
            for (int i = 0; i < durumlar.length; i++) {
                etiketler[i] = durumlar[i].getLabel();
            }
            ChoiceDialog<String> dialog = new ChoiceDialog<>(secilen.durum.getLabel(), etiketler);
            dialog.setTitle("Durum Güncelle");
            dialog.setHeaderText(secilen.ucusKodu + " uçuşunun yeni durumunu seçin");
            dialog.setContentText("Durum:");
            dialog.showAndWait().ifPresent(etiket -> {
                FlightStatus yeniDurum = etikettenDurum(etiket);
                if (yeniDurum != null && ucusListesi.durumGuncelle(secilen.ucusKodu, yeniDurum)) {
                    // iptal edilen ucus kuyrukta beklemesin ve pisti tutmasin
                    if (yeniDurum == FlightStatus.IPTAL) {
                        pistKuyrugu.kuyrukttanCikar(secilen.ucusKodu);
                        kule.ucusPistiniBosalt(secilen.ucusKodu);
                    }
                    ekraniYenile.run();
                } else {
                    hataPenceresi("Durum Güncellenemedi", secilen.ucusKodu + " uçuşunun durumu kaydedilemedi.");
                }
            });
        });

        erteleBtn.setOnAction(e -> {
            UcusNode secilen = tablo.getSelectionModel().getSelectedItem();
            if (secilen == null) return;
            saatErteleDialog(secilen, ucusListesi, ekraniYenile);
        });

        silBtn.setOnAction(e -> {
            UcusNode secilen = tablo.getSelectionModel().getSelectedItem();
            if (secilen == null) return;
            Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
            onay.setTitle("Uçuş Sil");
            onay.setHeaderText(secilen.ucusKodu + " uçuşu silinsin mi?");
            onay.setContentText("Bu uçuşa bağlı tüm yolcu kayıtları da silinecektir.");
            onay.showAndWait().ifPresent(cevap -> {
                if (cevap == ButtonType.OK) {
                    if (ucusListesi.ucusSil(secilen.ucusKodu)) {
                        ucusHashTablosu.sil(secilen.ucusKodu);
                        // silinen ucus bekleme kuyrugunda ve pistte kalmasin
                        pistKuyrugu.kuyrukttanCikar(secilen.ucusKodu);
                        kule.ucusPistiniBosalt(secilen.ucusKodu);
                        ekraniYenile.run();
                    } else {
                        // liste ucusu geri baglar; hash, kuyruk ve pistlere dokunulmaz, ekran zaten tutarli
                        hataPenceresi("Uçuş Silinemedi", "Uçuş silinemedi: dosyaya yazılamadı veya dosya okunamadı.");
                    }
                }
            });
        });

        excelBtn.setOnAction(e -> csvAktar(tablo, tumUcuslar));

        // Kod ve detay alt alta: dar tabloda butonlara yer kalsin
        HBox secimCubugu = satir(10,
                Ikon.of(Ikon.ONAY, 18, "ikon-mavi"),
                new VBox(2, seciliKodLbl, seciliDetayLbl), esnek(),
                durumBtn, erteleBtn, silBtn);
        secimCubugu.getStyleClass().add("secim-cubugu");

        HBox altBilgi = satir(8, sayacLbl, esnek(), lbl("ucuslar.abg ile senkronize", "kucuk-soluk"));
        altBilgi.getStyleClass().add("tablo-alt");

        VBox tabloKart = new VBox(secimCubugu, tablo, altBilgi);
        tabloKart.getStyleClass().addAll("kart", "kart-bosluksuz");
        buyut(tabloKart);

        // --- Sag cekmece: Yeni Ucus Formu ---
        ComboBox<String> havayoluCb = secim(kule.getHavayollari());
        havayoluCb.setEditable(true);

        ComboBox<String> ucakCb = secim(kule.getUcakIdleri());
        ucakCb.setEditable(true);

        String[] sehirler = kule.getSehirler();
        ComboBox<String> kalkisCb = secim(sehirler);
        kalkisCb.setEditable(true);

        ComboBox<String> varisCb = secim(sehirler);
        varisCb.setEditable(true);
        if (sehirler.length > 1) {
            varisCb.setValue(sehirler[1]);
        }

        TextField kodTf = new TextField();
        kodTf.setPromptText("TK2026");
        HBox kodKutu = alan(Ikon.DIYEZ, kodTf);

        Label formHataLbl = lbl("", "alan-hata-yazi");
        formHataLbl.setVisible(false);
        formHataLbl.setManaged(false);

        kodTf.textProperty().addListener((o, a, b) -> {
            String temiz = b == null ? "" : b.trim().toUpperCase(Locale.ROOT);
            boolean varMi = !temiz.isEmpty() && ucusListesi.ucusBul(temiz) != null;
            if (varMi) {
                if (!kodKutu.getStyleClass().contains("alan-hata")) {
                    kodKutu.getStyleClass().add("alan-hata");
                }
                formHataLbl.setText("Bu uçuş kodu zaten kayıtlı.");
                formHataLbl.setVisible(true);
                formHataLbl.setManaged(true);
            } else {
                kodKutu.getStyleClass().remove("alan-hata");
                formHataLbl.setVisible(false);
                formHataLbl.setManaged(false);
            }
        });

        HBox kodSatiri = new HBox(12,
                buyut(formAlani("Uçuş Kodu", kodKutu)),
                buyut(formAlani("Uçak", ucakCb)));

        Button degistirBtn = ikonBtn(Ikon.DEGISTIR, "ikon-btn-kucuk");
        degistirBtn.setOnAction(e -> {
            String k = comboDegeri(kalkisCb);
            String v = comboDegeri(varisCb);
            kalkisCb.setValue(v);
            varisCb.setValue(k);
        });

        // dar cekmecede (1180-1280) "IST - Istanbul" kesiliyordu: ok boslugu ve aralik daraltildi (stil: rota-secim).
        // Alt alta dizmek yerine boyle; o zaman 1360x840'ta "Uçuşu Kaydet" ekranin altina iniyordu
        kalkisCb.getStyleClass().add("rota-secim");
        varisCb.getStyleClass().add("rota-secim");
        HBox rotaSatiri = new HBox(6,
                buyut(formAlani("Kalkış", kalkisCb)),
                degistirBtn,
                buyut(formAlani("Varış", varisCb)));
        rotaSatiri.setAlignment(Pos.BOTTOM_LEFT);

        DatePicker tarihDp = tarih(LocalDate.now());

        TextField kSaatTf = new TextField("10:00");
        kSaatTf.setPromptText("SS:DD");
        TextField vSaatTf = new TextField("11:20");
        vSaatTf.setPromptText("SS:DD");

        HBox saatSatiri = new HBox(12,
                buyut(formAlani("Kalkış Saati", alan(Ikon.SAAT, kSaatTf))),
                buyut(formAlani("Varış Saati", alan(Ikon.SAAT, vSaatTf))));

        Label sureLbl = lbl("Uçuş süresi: 1 sa 20 dk", "alan-ipucu");
        Runnable sureHesapla = () -> sureLbl.setText(sureMetni(kSaatTf.getText(), vSaatTf.getText()));
        kSaatTf.textProperty().addListener((o, a, b) -> sureHesapla.run());
        vSaatTf.textProperty().addListener((o, a, b) -> sureHesapla.run());
        HBox sureSatiri = satir(6, Ikon.of(Ikon.BILGI, 14, "ikon-soluk"), sureLbl);

        Label bilgiLbl = lbl("Uçuş bağlı listeye ve hash tablosuna kaydedilir; "
                + "sorgulama ekranında tarih ve kalkış saatine göre sıralanır.", "kucuk");
        bilgiLbl.setWrapText(true);
        HBox bilgiKutu = satir(10, Ikon.of(Ikon.AGAC, 16, "ikon-mavi"), bilgiLbl);
        bilgiKutu.getStyleClass().add("bilgi-kutu");

        Button vazgecBtn = btn("Temizle", null, "btn-ikincil");
        vazgecBtn.setOnAction(e -> {
            kodTf.clear();
            kSaatTf.setText("10:00");
            vSaatTf.setText("11:20");
            formHataLbl.setVisible(false);
            formHataLbl.setManaged(false);
            kodKutu.getStyleClass().remove("alan-hata");
        });

        Button kaydetBtn = btn("Uçuşu Kaydet", Ikon.ONAY, "btn-ana");
        buyut(kaydetBtn);

        kaydetBtn.setOnAction(e -> {
            String kodHam = kodTf.getText() == null ? "" : kodTf.getText();
            String havayolu = comboDegeri(havayoluCb);
            String ucak = comboDegeri(ucakCb);
            String kalkis = comboDegeri(kalkisCb);
            String varis = comboDegeri(varisCb);
            String kSaatHam = kSaatTf.getText() == null ? "" : kSaatTf.getText().trim();
            String vSaatHam = vSaatTf.getText() == null ? "" : vSaatTf.getText().trim();

            if (kodHam.isBlank() || havayolu.isEmpty() || ucak.isEmpty()
                    || kalkis.isEmpty() || varis.isEmpty() || kSaatHam.isEmpty() || vSaatHam.isEmpty()) {
                hataGoster(formHataLbl, "Lütfen tüm alanları doldurun.");
                return;
            }
            String kod = ucusKoduNormalle(kodHam);
            if (kod == null) {
                hataGoster(formHataLbl, "Uçuş kodu boşluk veya ';' içeremez.");
                return;
            }
            if (ucusListesi.ucusBul(kod) != null) {
                hataGoster(formHataLbl, "Bu uçuş kodu zaten kayıtlı.");
                return;
            }
            if (kalkis.equalsIgnoreCase(varis)) {
                hataGoster(formHataLbl, "Kalkış ve varış yeri aynı olamaz.");
                return;
            }
            if (havayolu.contains(";") || ucak.contains(";") || kalkis.contains(";") || varis.contains(";")) {
                hataGoster(formHataLbl, "Alanlarda ';' karakteri kullanılamaz.");
                return;
            }
            String kSaat = saatNormalle(kSaatHam);
            String vSaat = saatNormalle(vSaatHam);
            if (kSaat == null || vSaat == null) {
                hataGoster(formHataLbl, "Saatler SS:DD biçiminde olmalı (00:00 – 23:59).");
                return;
            }
            // Bos veya gecersiz tarih kaydi durdurur; ne bugune ne eski tarihe cevrilir
            LocalDate tarihDegeri = tarihOku(tarihDp);
            if (tarihDegeri == null) {
                String tarihMetni = tarihDp.getEditor().getText();
                boolean tarihBos = tarihMetni == null || tarihMetni.isBlank();
                hataGoster(formHataLbl, tarihBos ? "Tarih seçin."
                        : "Tarih GG.AA.YYYY biçiminde ve gerçek bir gün olmalı.");
                return;
            }
            String tarihStr = tarihDegeri.format(TARIH_FMT);

            UcusNode yeni = new UcusNode(kod, ucak, havayolu, kalkis, varis, tarihStr, kSaat, vSaat);
            if (!ucusListesi.ucusEkle(yeni)) {
                // veri katmani son bekci: ekranin yakalamadigi nedeni (or. okunamayan dosya) gosterir
                String neden = ucusListesi.ucusEkleHatasi(yeni);
                hataGoster(formHataLbl, neden != null ? neden
                        : "Uçuş kaydedilemedi. Bilgileri kontrol edip tekrar deneyin.");
                return;
            }
            ucusHashTablosu.ekle(yeni);
            // Tanimlar ancak kayit basarili olunca eklenir; reddedilen kayit tanimlar.abg'yi kirletmez
            kule.havayoluEkle(havayolu);
            kule.ucakIdEkle(ucak);
            kule.sehirEkle(kalkis);
            kule.sehirEkle(varis);
            ekraniYenile.run();
        });

        HBox altButon = new HBox(10, vazgecBtn, kaydetBtn);

        VBox cekmece = kart(
                kartBaslik("Yeni Uçuş", "Bilgileri doldurup kaydedin"),
                ayirici(),
                formAlani("Havayolu", havayoluCb),
                kodSatiri,
                rotaSatiri,
                formAlani("Tarih", tarihDp),
                new VBox(6, saatSatiri, sureSatiri),
                formHataLbl,
                bilgiKutu,
                esnek(),
                altButon);
        cekmece.setSpacing(12);
        // Dar pencerede biraz daralabilir; yukseklik kisilmaz ki "Uçuşu Kaydet" kirpilmasin
        cekmece.setMinWidth(310);
        cekmece.setPrefWidth(360);
        cekmece.setMaxWidth(360);
        cekmece.setMinHeight(Region.USE_PREF_SIZE);

        // Tablo en az kritik sutunlar kadar genis kalir; dar pencerede form da biraz daralir
        tabloKart.setMinWidth(kritikGenislik + 2);
        tabloKart.setPrefWidth(kritikGenislik + dolulukKolon.getMinWidth() + ucakKolon.getMinWidth() + 2);

        HBox govde = new HBox(20, tabloKart, cekmece);
        dikeyBuyut(govde);
        VBox icerik = new VBox(16, filtreler, govde);

        Button ustYeniBtn = btn("Yeni Uçuş", Ikon.ARTI, "btn-ana");
        ustYeniBtn.setOnAction(e -> kodTf.requestFocus());

        return kabuk(1, tumUcuslar.length, kuyrukSayisi,
                oturum, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Uçuş Operasyon", "Uçuş ekle, güncelle, ertele veya sil",
                icerik, ustYeniBtn);
    }

    // bagli listeyi once sayar, sonra tam boyutlu diziye doldurur
    private static UcusNode[] tumUcuslariAl(UcusBagliListe liste) {
        int sayi = 0;
        UcusNode g = liste.getHead();
        while (g != null) {
            sayi++;
            g = g.next;
        }
        UcusNode[] sonuc = new UcusNode[sayi];
        g = liste.getHead();
        for (int i = 0; i < sayi; i++) {
            sonuc[i] = g;
            g = g.next;
        }
        return sonuc;
    }

    private static int say(UcusNode[] liste, FlightStatus durum) {
        int sayi = 0;
        for (UcusNode u : liste) {
            if (u.durum == durum) {
                sayi++;
            }
        }
        return sayi;
    }

    private static HBox cip(String metin, String sayi, boolean aktif) {
        HBox h = satir(8, lbl(metin));
        if (sayi != null) {
            h.getChildren().add(lbl(sayi, "cip-sayi"));
        }
        h.getStyleClass().add("cip");
        if (aktif) {
            h.getStyleClass().add("cip-aktif");
        }
        // Cip daralip "..." olmasin; yer yoksa FlowPane alt satira tasir
        h.setMinWidth(Region.USE_PREF_SIZE);
        h.setMaxWidth(Region.USE_PREF_SIZE);
        h.setCursor(Cursor.HAND);
        return h;
    }

    // Hucredeki yazi daralip "..." olmasin
    private static Label tamGoster(Label l) {
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    // "9:30" -> "09:30"; SS:DD (00:00-23:59) degilse null. Kural tek yerde: UcusKurallari
    static String saatNormalle(String saat) {
        return UcusKurallari.saatNormalle(saat);
    }

    // tk1 ile TK1 ayni ucus; bos, bosluklu veya ';' iceren kod icin null. Kural tek yerde: UcusKurallari
    static String ucusKoduNormalle(String kod) {
        return UcusKurallari.ucusKoduNormalle(kod);
    }

    private static FlightStatus etikettenDurum(String etiket) {
        for (FlightStatus d : FlightStatus.values()) {
            if (d.getLabel().equals(etiket)) return d;
        }
        return null;
    }

    private static void hataPenceresi(String baslik, String mesaj) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(baslik);
        a.setHeaderText(null);
        a.setContentText(mesaj);
        a.showAndWait();
    }

    private static void cipBagla(HBox cip, FlightStatus durum, HBox[] hepsi,
                                 FlightStatus[] seciliDurum, Runnable filtrele) {
        cip.setOnMouseClicked(e -> {
            seciliDurum[0] = durum;
            for (HBox c : hepsi) {
                c.getStyleClass().remove("cip-aktif");
            }
            cip.getStyleClass().add("cip-aktif");
            filtrele.run();
        });
    }

    private static String comboDegeri(ComboBox<String> cb) {
        if (cb.isEditable() && cb.getEditor() != null && !cb.getEditor().getText().trim().isEmpty()) {
            return cb.getEditor().getText().trim();
        }
        return cb.getValue() == null ? "" : cb.getValue().trim();
    }

    private static void hataGoster(Label lbl, String metin) {
        lbl.setText(metin);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private static String sureMetni(String k, String v) {
        String kn = saatNormalle(k);
        String vn = saatNormalle(v);
        if (kn == null || vn == null) {
            return "Saat formatı: SS:DD (örn. 16:45)";
        }
        long dk = Duration.between(LocalTime.parse(kn), LocalTime.parse(vn)).toMinutes();
        if (dk < 0) dk += 24 * 60;
        return "Uçuş süresi: " + (dk / 60) + " sa " + (dk % 60) + " dk";
    }

    private static void saatErteleDialog(UcusNode secilen, UcusBagliListe ucusListesi, Runnable ekraniYenile) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Uçuş Saati Ertele");
        dialog.setHeaderText(secilen.ucusKodu + " (" + secilen.kalkisSaati + " – " + secilen.varisSaati + ") saatini güncelle");

        ButtonType kaydet = new ButtonType("Ertele", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(kaydet, ButtonType.CANCEL);

        TextField yk = new TextField(secilen.kalkisSaati);
        TextField yv = new TextField(secilen.varisSaati);

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);
        gp.add(new Label("Yeni Kalkış Saati:"), 0, 0);
        gp.add(yk, 1, 0);
        gp.add(new Label("Yeni Varış Saati:"), 0, 1);
        gp.add(yv, 1, 1);
        Label hataLbl = lbl("", "alan-hata-yazi");
        gp.add(hataLbl, 0, 2, 2, 1);
        dialog.getDialogPane().setContent(gp);

        // Gecersiz saatte veya ertelenemeyen ucusta (iptal/indi) dialog kapanmasin, nedeni altta yazsin
        dialog.getDialogPane().lookupButton(kaydet).addEventFilter(ActionEvent.ACTION, e -> {
            if (saatNormalle(yk.getText()) == null || saatNormalle(yv.getText()) == null) {
                hataLbl.setText("Saatler SS:DD biçiminde olmalı (00:00 – 23:59).");
                e.consume();
                return;
            }
            String neden = ucusListesi.saatErteleHatasi(secilen.ucusKodu, yk.getText(), yv.getText());
            if (neden != null) {
                hataLbl.setText(neden);
                e.consume();
            }
        });

        Optional<ButtonType> sonuc = dialog.showAndWait();
        if (sonuc.isPresent() && sonuc.get() == kaydet) {
            String yeniKalkis = saatNormalle(yk.getText());
            String yeniVaris = saatNormalle(yv.getText());
            if (yeniKalkis != null && yeniVaris != null
                    && ucusListesi.saatErtele(secilen.ucusKodu, yeniKalkis, yeniVaris)) {
                ekraniYenile.run();
            } else {
                String neden = ucusListesi.saatErteleHatasi(secilen.ucusKodu, yk.getText(), yv.getText());
                hataPenceresi("Saat Ertelenemedi", neden != null ? neden
                        : secilen.ucusKodu + " uçuşunun saati kaydedilemedi.");
            }
        }
    }

    private static void csvAktar(TableView<UcusNode> tablo, UcusNode[] ucuslar) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Uçuşları Excel (CSV) Olarak Kaydet");
        fc.setInitialFileName("ucuslar_rapor.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Dosyası", "*.csv"));
        File dosya = fc.showSaveDialog(tablo.getScene().getWindow());
        if (dosya == null) return;

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Ucus Kodu;Ucak ID;Havayolu;Kalkis;Varis;Tarih;Kalkis Saati;Varis Saati;Durum;Yolcu Sayisi\n");
        for (UcusNode u : ucuslar) {
            sb.append(u.ucusKodu).append(";")
              .append(u.ucakId).append(";")
              .append(u.havayolu).append(";")
              .append(u.kalkisYeri).append(";")
              .append(u.varisYeri).append(";")
              .append(u.tarih).append(";")
              .append(u.kalkisSaati).append(";")
              .append(u.varisSaati).append(";")
              .append(u.durum.getLabel()).append(";")
              .append(u.yolcular.yolcuSayisi()).append("\n");
        }
        try {
            Files.writeString(dosya.toPath(), sb.toString(), StandardCharsets.UTF_8);
            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Dışa Aktarma Tamamlandı");
            bilgi.setHeaderText(null);
            bilgi.setContentText("Rapor kaydedildi: " + dosya.getAbsolutePath());
            bilgi.showAndWait();
        } catch (Exception ex) {
            Alert hata = new Alert(Alert.AlertType.ERROR);
            hata.setTitle("Hata");
            hata.setContentText("Dosya kaydedilemedi: " + ex.getMessage());
            hata.showAndWait();
        }
    }
}