package airbridge;

import airbridge.model.UcusNode;
import java.util.Locale;

// UcusKurallari yardimcilarini elle kontrol eden basit test (kutuphane yok, dosyaya yazmaz)
public class UcusKurallariTest {
    static int toplam = 0;
    static int gecen = 0;

    static void kontrol(String ad, boolean sonuc) {
        toplam++;
        if (sonuc) {
            gecen++;
        }
        System.out.println((sonuc ? "GECTI  " : "KALDI  ") + ad);
    }

    static boolean esit(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    // Tum alanlari dolu, gecerli bir ucus; testler tek alani bozar
    static UcusNode ucus() {
        return new UcusNode("TK1", "TC-ABC", "THY", "IST - Istanbul", "ESB - Ankara", "08.12.2026", "09:30", "10:45");
    }

    // Ornek verideki (S/entegre-run/ucuslar.abg) 17 satir, aynen
    static final String[] ORNEK_SATIRLAR = {
        "TK2000;TC-JRO;Turk Hava Yollari;ESB - Ankara;IST - Istanbul;08.12.2026;13:15;14:40;ZAMANINDA",
        "TK2001;TC-JRO;Pegasus;IST - Istanbul;MLX - Malatya;08.12.2026;19:15;20:40;GECIKMELI",
        "TK2002;TC-JRO;AJet;MLX - Malatya;AYT - Antalya;08.12.2026;11:15;12:40;HAVADA",
        "TK2003;TC-JRO;SunExpress;IST - Istanbul;MLX - Malatya;08.12.2026;05:15;06:40;INDI",
        "TK2004;TC-JRO;Turk Hava Yollari;MLX - Malatya;AYT - Antalya;08.12.2026;05:15;06:40;IPTAL",
        "TK2005;TC-JRO;Pegasus;MLX - Malatya;ADB - Izmir;08.12.2026;12:15;13:40;ZAMANINDA",
        "TK2006;TC-JRO;AJet;AYT - Antalya;IST - Istanbul;08.12.2026;15:15;16:40;GECIKMELI",
        "TK2007;TC-JRO;SunExpress;IST - Istanbul;AYT - Antalya;08.12.2026;05:15;06:40;HAVADA",
        "TK2008;TC-JRO;Turk Hava Yollari;AYT - Antalya;IST - Istanbul;08.12.2026;17:15;18:40;INDI",
        "TK2009;TC-JRO;Pegasus;ESB - Ankara;MLX - Malatya;08.12.2026;05:15;06:40;IPTAL",
        "TK2010;TC-JRO;AJet;AYT - Antalya;ESB - Ankara;08.12.2026;19:15;20:40;ZAMANINDA",
        "TK2011;TC-JRO;SunExpress;MLX - Malatya;ESB - Ankara;08.12.2026;16:15;17:40;GECIKMELI",
        "TK2012;TC-JRO;Turk Hava Yollari;ESB - Ankara;AYT - Antalya;08.12.2026;19:15;20:40;HAVADA",
        "TK2013;TC-JRO;Pegasus;ADB - Izmir;IST - Istanbul;08.12.2026;18:15;19:40;INDI",
        "TK2014;TC-JRO;AJet;AYT - Antalya;IST - Istanbul;08.12.2026;10:15;11:40;IPTAL",
        "TK2015;TC-JRO;SunExpress;ADB - Izmir;IST - Istanbul;08.12.2026;15:15;16:40;ZAMANINDA",
        "PC9999;TC-SNN;Cok Uzun Isimli Charter Havacilik ve Turizm Anonim Sirketi;IST - Istanbul;AYT - Antalya;08.12.2026;09:00;10:20;ZAMANINDA"
    };

    public static void main(String[] args) {
        // saat
        kontrol("9:30 -> 09:30", esit(UcusKurallari.saatNormalle("9:30"), "09:30"));
        kontrol("09:30 aynen", esit(UcusKurallari.saatNormalle("09:30"), "09:30"));
        kontrol("00:00 gecerli", esit(UcusKurallari.saatNormalle("00:00"), "00:00"));
        kontrol("23:59 gecerli", esit(UcusKurallari.saatNormalle("23:59"), "23:59"));
        kontrol("24:00 null", UcusKurallari.saatNormalle("24:00") == null);
        kontrol("12:60 null", UcusKurallari.saatNormalle("12:60") == null);
        kontrol("12:5 null", UcusKurallari.saatNormalle("12:5") == null);
        kontrol("1230 null", UcusKurallari.saatNormalle("1230") == null);
        kontrol("ab:cd null", UcusKurallari.saatNormalle("ab:cd") == null);
        kontrol("bos saat null", UcusKurallari.saatNormalle("") == null);
        kontrol("null saat null", UcusKurallari.saatNormalle(null) == null);

        // tarih
        kontrol("8.12.2026 -> 08.12.2026", esit(UcusKurallari.tarihNormalle("8.12.2026"), "08.12.2026"));
        kontrol("8.1.2026 -> 08.01.2026", esit(UcusKurallari.tarihNormalle("8.1.2026"), "08.01.2026"));
        kontrol("31.02.2027 null", UcusKurallari.tarihNormalle("31.02.2027") == null);
        kontrol("29.02.2028 gecerli", esit(UcusKurallari.tarihNormalle("29.02.2028"), "29.02.2028"));
        kontrol("29.02.2027 null", UcusKurallari.tarihNormalle("29.02.2027") == null);
        kontrol("31.04.2026 null", UcusKurallari.tarihNormalle("31.04.2026") == null);
        kontrol("00.12.2026 null", UcusKurallari.tarihNormalle("00.12.2026") == null);
        kontrol("12.13.2026 null", UcusKurallari.tarihNormalle("12.13.2026") == null);
        kontrol("08.12.26 null", UcusKurallari.tarihNormalle("08.12.26") == null);
        kontrol("2026-12-08 null", UcusKurallari.tarihNormalle("2026-12-08") == null);
        kontrol("null tarih null", UcusKurallari.tarihNormalle(null) == null);

        // ucus kodu
        kontrol("' tk1 ' -> TK1", esit(UcusKurallari.ucusKoduNormalle(" tk1 "), "TK1"));
        Locale eski = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        kontrol("Turkce yerelde pi10 -> PI10", esit(UcusKurallari.ucusKoduNormalle("pi10"), "PI10"));
        Locale.setDefault(eski);
        kontrol("'T K' null", UcusKurallari.ucusKoduNormalle("T K") == null);
        kontrol("'A;B' null", UcusKurallari.ucusKoduNormalle("A;B") == null);
        kontrol("bos kod null", UcusKurallari.ucusKoduNormalle("   ") == null);
        kontrol("null kod null", UcusKurallari.ucusKoduNormalle(null) == null);

        // zaman anahtari
        kontrol("9:30 < 10:00",
                UcusKurallari.zamanAnahtari("08.12.2026", "9:30") < UcusKurallari.zamanAnahtari("08.12.2026", "10:00"));
        kontrol("01.01 10:00 < 02.01 09:00",
                UcusKurallari.zamanAnahtari("01.01.2027", "10:00") < UcusKurallari.zamanAnahtari("02.01.2027", "09:00"));
        kontrol("yil onceligi",
                UcusKurallari.zamanAnahtari("31.12.2026", "23:59") < UcusKurallari.zamanAnahtari("01.01.2027", "00:00"));
        kontrol("anahtar degeri YYYYAAGGSSDD",
                UcusKurallari.zamanAnahtari("8.12.2026", "9:30") == 202612080930L);
        kontrol("bozuk saat MAX", UcusKurallari.zamanAnahtari("08.12.2026", "25:00") == Long.MAX_VALUE);
        kontrol("bozuk tarih MAX", UcusKurallari.zamanAnahtari("31.02.2027", "10:00") == Long.MAX_VALUE);
        kontrol("null MAX", UcusKurallari.zamanAnahtari(null, null) == Long.MAX_VALUE);

        // ucusHatasi her dal
        kontrol("gecerli ucus null", UcusKurallari.ucusHatasi(ucus()) == null);
        kontrol("null dugum", esit(UcusKurallari.ucusHatasi(null), "Ucus bilgisi bos."));

        String bosMesaj = "Tum alanlar doldurulmali.";
        UcusNode u = ucus();
        u.ucakId = null;
        kontrol("null alan", esit(UcusKurallari.ucusHatasi(u), bosMesaj));
        u = ucus();
        u.varisSaati = "  ";
        kontrol("bos alan", esit(UcusKurallari.ucusHatasi(u), bosMesaj));
        u = ucus();
        u.ucusKodu = "";
        kontrol("bos kod", esit(UcusKurallari.ucusHatasi(u), bosMesaj));

        String noktaliMesaj = "Alanlarda ';' karakteri kullanilamaz.";
        u = ucus();
        u.havayolu = "TH;Y";
        kontrol("';' iceren alan", esit(UcusKurallari.ucusHatasi(u), noktaliMesaj));
        u = ucus();
        u.kalkisYeri = "IST\nX";
        kontrol("satir sonu iceren alan", esit(UcusKurallari.ucusHatasi(u), noktaliMesaj));
        u = ucus();
        u.ucusKodu = "A;B";
        kontrol("';' iceren kod", esit(UcusKurallari.ucusHatasi(u), noktaliMesaj));

        u = ucus();
        u.ucusKodu = "T K";
        kontrol("bosluklu kod", esit(UcusKurallari.ucusHatasi(u), "Ucus kodu bosluk iceremez."));

        String tarihMesaj = "Tarih GG.AA.YYYY biciminde ve gercek bir gun olmali.";
        u = ucus();
        u.tarih = "31.02.2027";
        kontrol("gercek olmayan gun", esit(UcusKurallari.ucusHatasi(u), tarihMesaj));
        u = ucus();
        u.tarih = "2026-12-08";
        kontrol("bicimsiz tarih", esit(UcusKurallari.ucusHatasi(u), tarihMesaj));

        String saatMesaj = "Saatler SS:DD biciminde olmali (00:00 - 23:59).";
        u = ucus();
        u.kalkisSaati = "24:00";
        kontrol("bozuk kalkis saati", esit(UcusKurallari.ucusHatasi(u), saatMesaj));
        u = ucus();
        u.varisSaati = "12:60";
        kontrol("bozuk varis saati", esit(UcusKurallari.ucusHatasi(u), saatMesaj));

        u = ucus();
        u.varisYeri = " ist - istanbul ";
        kontrol("ayni kalkis-varis", esit(UcusKurallari.ucusHatasi(u), "Kalkis ve varis yeri ayni olamaz."));

        u = ucus();
        u.tarih = "01.01.2020";
        kontrol("gecmis tarih serbest", UcusKurallari.ucusHatasi(u) == null);

        u = ucus();
        u.ucusKodu = " tk1 ";
        u.kalkisSaati = "9:30";
        UcusKurallari.ucusHatasi(u);
        kontrol("ucusHatasi dugumu degistirmez", u.ucusKodu.equals(" tk1 ") && u.kalkisSaati.equals("9:30"));

        // ornek verinin tamami gecerli olmali
        int gecerli = 0;
        for (String satir : ORNEK_SATIRLAR) {
            String[] a = satir.split(";");
            UcusNode o = new UcusNode(a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7]);
            if (UcusKurallari.ucusHatasi(o) == null) {
                gecerli++;
            }
        }
        kontrol("ornek verideki 17 ucusun hepsi gecerli", gecerli == 17);

        int kalan = toplam - gecen;
        System.out.println("Toplam: " + toplam + ", gecen: " + gecen + ", kalan: " + kalan);
        if (kalan > 0) {
            System.exit(1);
        }
    }
}
