package airbridge.fx;

import static airbridge.fx.FxBilesen.*;

import airbridge.datastructures.PistVeDiziler;
import airbridge.datastructures.UcusBagliListe;
import airbridge.datastructures.UcusHashTable;
import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
            int kuyrukSayisi,
            String aktifKullanici,
            boolean koyuTema,
            IntConsumer sayfaSec,
            Runnable temaDegistir,
            Runnable cikisYap,
            Runnable ekraniYenile) {

        List<UcusNode> tumUcuslar = tumUcuslariAl(ucusListesi);
        ObservableList<UcusNode> tabloVerisi = FXCollections.observableArrayList(tumUcuslar);

        // Aktif durum filtresi (null = Tumu)
        final FlightStatus[] seciliDurum = {null};

        // --- Ust filtre cubugu ---
        TextField aramaTf = new TextField();
        aramaTf.setPromptText("Kod, şehir veya uçak ara");
        HBox aramaKutusu = genislik(alan(Ikon.FILTRE, aramaTf), 240);

        Button excelBtn = btn("Excel'e Aktar", Ikon.INDIR, "btn-ikincil");

        HBox cipTumu = cip("Tümü", String.valueOf(tumUcuslar.size()), true);
        HBox cipZamaninda = cip("Zamanında", String.valueOf(say(tumUcuslar, FlightStatus.ZAMANINDA)), false);
        HBox cipGecikmeli = cip("Gecikmeli", String.valueOf(say(tumUcuslar, FlightStatus.GECIKMELI)), false);
        HBox cipHavada = cip("Havada", String.valueOf(say(tumUcuslar, FlightStatus.HAVADA)), false);
        HBox cipIndi = cip("İndi", String.valueOf(say(tumUcuslar, FlightStatus.INDI)), false);
        HBox cipIptal = cip("İptal", String.valueOf(say(tumUcuslar, FlightStatus.IPTAL)), false);

        List<HBox> tumCipler = List.of(cipTumu, cipZamaninda, cipGecikmeli, cipHavada, cipIndi, cipIptal);

        Label sayacLbl = lbl(tumUcuslar.size() + " uçuş gösteriliyor", "kucuk-soluk");

        Runnable filtrele = () -> {
            String q = aramaTf.getText() == null ? "" : aramaTf.getText().trim().toLowerCase();
            List<UcusNode> sonuc = new ArrayList<>();
            for (UcusNode u : tumUcuslar) {
                if (seciliDurum[0] != null && u.durum != seciliDurum[0]) {
                    continue;
                }
                if (!q.isEmpty()) {
                    String birlesik = (u.ucusKodu + " " + u.havayolu + " " + u.ucakId + " "
                            + u.kalkisYeri + " " + u.varisYeri).toLowerCase();
                    if (!birlesik.contains(q)) {
                        continue;
                    }
                }
                sonuc.add(u);
            }
            tabloVerisi.setAll(sonuc);
            sayacLbl.setText(tumUcuslar.size() + " uçuştan " + sonuc.size() + " tanesi gösteriliyor");
        };

        cipBagla(cipTumu, null, tumCipler, seciliDurum, filtrele);
        cipBagla(cipZamaninda, FlightStatus.ZAMANINDA, tumCipler, seciliDurum, filtrele);
        cipBagla(cipGecikmeli, FlightStatus.GECIKMELI, tumCipler, seciliDurum, filtrele);
        cipBagla(cipHavada, FlightStatus.HAVADA, tumCipler, seciliDurum, filtrele);
        cipBagla(cipIndi, FlightStatus.INDI, tumCipler, seciliDurum, filtrele);
        cipBagla(cipIptal, FlightStatus.IPTAL, tumCipler, seciliDurum, filtrele);

        aramaTf.textProperty().addListener((o, a, b) -> filtrele.run());

        HBox filtreler = satir(8,
                cipTumu, cipZamaninda, cipGecikmeli, cipHavada, cipIndi, cipIptal,
                esnek(), aramaKutusu, excelBtn);

        // --- Ucus tablosu ---
        TableView<UcusNode> tablo = new TableView<>(tabloVerisi);
        tablo.getStyleClass().add("tablo");
        tablo.setFixedCellSize(64);
        tablo.setPlaceholder(lbl("Henüz eşleşen uçuş bulunamadı.", "kucuk-soluk"));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("UÇUŞ", 175, u -> satir(12,
                havayoluRozeti(u, 34),
                new VBox(2, lbl(u.ucusKodu, "kalin"), lbl(u.havayolu, "kucuk-soluk")))));

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("ROTA", 155, u -> new VBox(2,
                lbl(sehirKodu(u.kalkisYeri) + "  →  " + sehirKodu(u.varisYeri), "kalin"),
                lbl(sehirAdi(u.kalkisYeri) + " – " + sehirAdi(u.varisYeri), "kucuk-soluk"))));

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("UÇAK", 90, u -> lbl(u.ucakId, "mono")));

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("SAAT", 125, u -> new VBox(2,
                lbl(u.kalkisSaati + " – " + u.varisSaati, "kalin"),
                lbl(u.tarih, "kucuk-soluk"))));

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("DOLULUK", 120, u -> {
            int yolcu = u.yolcular.yolcuSayisi();
            double oran = yolcu / 72.0;
            boolean iptal = u.durum == FlightStatus.IPTAL;
            return new VBox(6,
                    lbl(iptal ? "—" : "%" + Math.round(oran * 100) + "  ·  " + yolcu + "/72", "kucuk"),
                    cubuk(iptal ? 0 : oran, 84, dolulukTuru(oran)));
        }));

        tablo.getColumns().add(FxBilesen.<UcusNode>kolon("DURUM", 115, u -> pill(u.durum)));
        dikeyBuyut(tablo);

        // --- Secim aksiyon cubugu ---
        Label seciliKodLbl = lbl("İşlem için tablodan bir uçuş seçin", "kalin");
        Label seciliDetayLbl = lbl("", "kucuk-soluk");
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
                        + " · " + yeni.kalkisSaati + " · " + yeni.durum.getLabel());
            } else {
                seciliKodLbl.setText("İşlem için tablodan bir uçuş seçin");
                seciliDetayLbl.setText("");
            }
        });

        durumBtn.setOnAction(e -> {
            UcusNode secilen = tablo.getSelectionModel().getSelectedItem();
            if (secilen == null) return;
            ChoiceDialog<FlightStatus> dialog = new ChoiceDialog<>(secilen.durum, FlightStatus.values());
            dialog.setTitle("Durum Güncelle");
            dialog.setHeaderText(secilen.ucusKodu + " uçuşunun yeni durumunu seçin");
            dialog.setContentText("Durum:");
            dialog.showAndWait().ifPresent(yeniDurum -> {
                if (ucusListesi.durumGuncelle(secilen.ucusKodu, yeniDurum)) {
                    ekraniYenile.run();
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
                        ekraniYenile.run();
                    }
                }
            });
        });

        excelBtn.setOnAction(e -> csvAktar(tablo, tumUcuslar));

        HBox secimCubugu = satir(10,
                Ikon.of(Ikon.ONAY, 18, "ikon-mavi"),
                seciliKodLbl, seciliDetayLbl, esnek(),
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
            String temiz = b == null ? "" : b.trim().toUpperCase();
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

        HBox rotaSatiri = new HBox(8,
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

        HBox bilgiKutu = satir(10, Ikon.of(Ikon.AGAC, 16, "ikon-mavi"),
                lbl("Kayıt; bağlı listeye, hash tablosuna ve\nkalkış saatine göre BST'ye eklenir.", "kucuk"));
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
            String kod = kodTf.getText().trim().toUpperCase();
            String havayolu = comboDegeri(havayoluCb);
            String ucak = comboDegeri(ucakCb);
            String kalkis = comboDegeri(kalkisCb);
            String varis = comboDegeri(varisCb);
            String tarihStr = tarihDp.getValue() == null ? LocalDate.now().format(TARIH_FMT) : tarihDp.getValue().format(TARIH_FMT);
            String kSaat = kSaatTf.getText().trim();
            String vSaat = vSaatTf.getText().trim();

            if (kod.isEmpty() || havayolu.isEmpty() || ucak.isEmpty()
                    || kalkis.isEmpty() || varis.isEmpty() || kSaat.isEmpty() || vSaat.isEmpty()) {
                hataGoster(formHataLbl, "Lütfen tüm alanları doldurun.");
                return;
            }
            if (kalkis.equalsIgnoreCase(varis)) {
                hataGoster(formHataLbl, "Kalkış ve varış yeri aynı olamaz.");
                return;
            }

            kule.havayoluEkle(havayolu);
            kule.ucakIdEkle(ucak);
            kule.sehirEkle(kalkis);
            kule.sehirEkle(varis);

            UcusNode yeni = new UcusNode(kod, ucak, havayolu, kalkis, varis, tarihStr, kSaat, vSaat);
            if (ucusListesi.ucusEkle(yeni)) {
                ucusHashTablosu.ekle(yeni);
                ekraniYenile.run();
            } else {
                hataGoster(formHataLbl, "Eklenemedi: Aynı uçuş kodu mevcut veya ';' karakteri var.");
            }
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
        genislik(cekmece, 360);

        HBox govde = new HBox(20, tabloKart, cekmece);
        dikeyBuyut(govde);
        VBox icerik = new VBox(16, filtreler, govde);

        Button ustYeniBtn = btn("Yeni Uçuş", Ikon.ARTI, "btn-ana");
        ustYeniBtn.setOnAction(e -> kodTf.requestFocus());

        return kabuk(1, tumUcuslar.size(), kuyrukSayisi,
                aktifKullanici, koyuTema, sayfaSec, temaDegistir, cikisYap,
                "Uçuş Operasyon", "Uçuş ekle, güncelle, ertele veya sil",
                icerik, ustYeniBtn);
    }

    private static List<UcusNode> tumUcuslariAl(UcusBagliListe liste) {
        List<UcusNode> sonuc = new ArrayList<>();
        UcusNode g = liste.getHead();
        while (g != null) {
            sonuc.add(g);
            g = g.next;
        }
        return sonuc;
    }

    private static long say(List<UcusNode> liste, FlightStatus durum) {
        return liste.stream().filter(u -> u.durum == durum).count();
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
        h.setMaxWidth(Region.USE_PREF_SIZE);
        h.setCursor(Cursor.HAND);
        return h;
    }

    private static void cipBagla(HBox cip, FlightStatus durum, List<HBox> hepsi,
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
        try {
            LocalTime t1 = LocalTime.parse(k.trim());
            LocalTime t2 = LocalTime.parse(v.trim());
            long dk = Duration.between(t1, t2).toMinutes();
            if (dk < 0) dk += 24 * 60;
            return "Uçuş süresi: " + (dk / 60) + " sa " + (dk % 60) + " dk";
        } catch (Exception e) {
            return "Saat formatı: SS:DD (örn. 16:45)";
        }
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
        dialog.getDialogPane().setContent(gp);

        Optional<ButtonType> sonuc = dialog.showAndWait();
        if (sonuc.isPresent() && sonuc.get() == kaydet) {
            if (ucusListesi.saatErtele(secilen.ucusKodu, yk.getText().trim(), yv.getText().trim())) {
                ekraniYenile.run();
            }
        }
    }

    private static void csvAktar(TableView<UcusNode> tablo, List<UcusNode> ucuslar) {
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