package airbridge.datastructures;

import airbridge.DosyaYoneticisi;
import airbridge.model.FlightStatus;
import airbridge.model.UcusNode;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class UcusBagliListe {

    private UcusNode head;

    public UcusBagliListe() {
        head = null;
    }

    private boolean noktaliVirgulVarMi(UcusNode u) {
        String[] alanlar = {
            u.ucusKodu, u.ucakId, u.havayolu, u.kalkisYeri,
            u.varisYeri, u.tarih, u.kalkisSaati, u.varisSaati
        };
        for (String alan : alanlar) {
            if (alan == null || alan.trim().isEmpty() || alan.contains(";")) {
                return true;
            }
        }
        return false;
    }

    public boolean ucusEkle(UcusNode yeniUcus) {
        if (yeniUcus == null || noktaliVirgulVarMi(yeniUcus)) {
            return false;
        }
        // Y2: Ayni ucus kodu zaten varsa ekleme
        if (ucusBul(yeniUcus.ucusKodu) != null) {
            return false;
        }

        if (head == null) {
            head = yeniUcus;
        } else {
            UcusNode gecici = head;
            while (gecici.next != null) {
                gecici = gecici.next;
            }
            gecici.next = yeniUcus;
        }

        DosyaYoneticisi.dosyayaSatirYaz("ucuslar.abg", dosyaFormatinaCevir(yeniUcus));
        return true;
    }

    public void ucuslariListele() {
        if (head == null) {
            System.out.println("Henuz ucus eklenmedi.");
            return;
        }

        UcusNode gecici = head;
        while (gecici != null) {
            System.out.println("Ucus Kodu: " + gecici.ucusKodu
                    + " | " + gecici.kalkisYeri + " -> " + gecici.varisYeri
                    + " | Saat: " + gecici.kalkisSaati
                    + " | Durum: " + gecici.durum.getLabel());
            System.out.println("--------------------");
            gecici = gecici.next;
        }
    }

    public boolean ucusSil(String ucusKodu) {
        if (head == null) {
            return false;
        }

        if (head.ucusKodu.equals(ucusKodu)) {
            head = head.next;
            ucuslariKaydet();
            DosyaYoneticisi.ucusunYolculariniDosyadanSil(ucusKodu);
            return true;
        }

        UcusNode gecici = head;
        while (gecici.next != null) {
            if (gecici.next.ucusKodu.equals(ucusKodu)) {
                gecici.next = gecici.next.next;
                ucuslariKaydet();
                DosyaYoneticisi.ucusunYolculariniDosyadanSil(ucusKodu);
                return true;
            }
            gecici = gecici.next;
        }

        return false;
    }

    public boolean durumGuncelle(String ucusKodu, FlightStatus yeniDurum) {
        UcusNode gecici = head;
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                gecici.durum = yeniDurum;
                ucuslariKaydet();
                return true;
            }
            gecici = gecici.next;
        }
        return false;
    }

    public void ucuslariKaydet() {
        StringBuilder tumVeriler = new StringBuilder();
        UcusNode gecici = head;
        while (gecici != null) {
            tumVeriler.append(dosyaFormatinaCevir(gecici)).append("\n");
            gecici = gecici.next;
        }
        DosyaYoneticisi.ucuslariDosyayaKaydet(tumVeriler.toString());
    }

    public void dosyadanUcuslariYukle() {
        head = null;

        try (BufferedReader br = new BufferedReader(new FileReader("ucuslar.abg"))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }

                String[] veriler = satir.split(";");
                if (veriler.length != 9) {
                    continue;
                }

                // Y4: Bozuk durum degeri varsa program cokmesin, satiri atla
                FlightStatus durum;
                try {
                    durum = FlightStatus.valueOf(veriler[8].trim());
                } catch (IllegalArgumentException e) {
                    continue;
                }

                if (ucusBul(veriler[0]) != null) {
                    continue;
                }

                UcusNode yeniUcus = new UcusNode(
                    veriler[0], veriler[1], veriler[2], veriler[3],
                    veriler[4], veriler[5], veriler[6], veriler[7]
                );
                yeniUcus.durum = durum;

                if (head == null) {
                    head = yeniUcus;
                } else {
                    UcusNode gecici = head;
                    while (gecici.next != null) {
                        gecici = gecici.next;
                    }
                    gecici.next = yeniUcus;
                }
            }
        } catch (IOException e) {
            System.out.println("Dosya okuma hatasi: " + e.getMessage());
        }

        DosyaYoneticisi.dosyadanYolculariYukle(this);
    }

    public UcusNode ucusBul(String ucusKodu) {
        UcusNode gecici = head;
        while (gecici != null) {
            if (gecici.ucusKodu.equals(ucusKodu)) {
                return gecici;
            }
            gecici = gecici.next;
        }
        return null;
    }

    public boolean saatErtele(String ucusKodu, String yeniKalkis, String yeniVaris) {
        if (yeniKalkis == null || yeniVaris == null || yeniKalkis.contains(";") || yeniVaris.contains(";")) {
            return false;
        }
        UcusNode ucus = ucusBul(ucusKodu);
        if (ucus == null) {
            return false;
        }

        ucus.kalkisSaati = yeniKalkis;
        ucus.varisSaati = yeniVaris;
        ucus.durum = FlightStatus.GECIKMELI;
        ucuslariKaydet();
        return true;
    }

    private String dosyaFormatinaCevir(UcusNode ucus) {
        return ucus.ucusKodu + ";" +
               ucus.ucakId + ";" +
               ucus.havayolu + ";" +
               ucus.kalkisYeri + ";" +
               ucus.varisYeri + ";" +
               ucus.tarih + ";" +
               ucus.kalkisSaati + ";" +
               ucus.varisSaati + ";" +
               ucus.durum.name();
    }

    public void rotayaGoreAra(String kalkis, String varis) {
        UcusNode gecici = head;
        boolean bulundu = false;

        while (gecici != null) {
            if (gecici.kalkisYeri.toLowerCase().contains(kalkis.toLowerCase()) &&
                gecici.varisYeri.toLowerCase().contains(varis.toLowerCase())) {
                System.out.println(gecici.ucusKodu + " - "
                        + gecici.kalkisYeri + " -> "
                        + gecici.varisYeri + " - "
                        + gecici.kalkisSaati);
                bulundu = true;
            }
            gecici = gecici.next;
        }

        if (!bulundu) {
            System.out.println("Bu rotaya ait ucus bulunamadi.");
        }
    }

    public UcusNode getHead() {
        return head;
    }
}