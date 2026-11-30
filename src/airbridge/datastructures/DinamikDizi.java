package airbridge.datastructures;

// Dolunca kendiliginden buyuyen dizi (kendi yazdigimiz basit ArrayList benzeri)
public class DinamikDizi<T> {
    private static final int BASLANGIC_KAPASITE = 4;

    private Object[] elemanlar;
    private int boyut;

    public DinamikDizi() {
        elemanlar = new Object[BASLANGIC_KAPASITE];
        boyut = 0;
    }

    // sona ekler, dizi doluysa once kapasiteyi 2 katina cikarir
    public void ekle(T eleman) {
        if (boyut == elemanlar.length) {
            Object[] yeniDizi = new Object[elemanlar.length * 2];
            for (int i = 0; i < boyut; i++) {
                yeniDizi[i] = elemanlar[i];
            }
            elemanlar = yeniDizi;
        }

        elemanlar[boyut] = eleman;
        boyut++;
    }

    // indeksteki elemani dondurur, sinir disiysa null
    @SuppressWarnings("unchecked")
    public T getir(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            return null;
        }
        return (T) elemanlar[indeks];
    }

    // indeksteki elemani siler, sonrakileri bir sola kaydirir
    public boolean sil(int indeks) {
        if (indeks < 0 || indeks >= boyut) {
            return false;
        }

        for (int i = indeks; i < boyut - 1; i++) {
            elemanlar[i] = elemanlar[i + 1];
        }
        elemanlar[boyut - 1] = null; // eski son kutu bos kalsin
        boyut--;
        return true;
    }

    public int boyut() {
        return boyut;
    }
}
