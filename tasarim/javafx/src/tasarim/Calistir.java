package tasarim;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Transform;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

// Ekranlari pencere acmadan olusturup 2x cozunurlukte PNG olarak kaydeder
public class Calistir extends Application {
    static final double GEN = 1440;
    static final double YUK = 900;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        List<String> a = getParameters().getRaw();
        Path cikti = Path.of(a.get(0));
        String css = Path.of(a.get(1)).toUri().toString();
        String sadece = a.size() > 2 ? a.get(2) : null;
        Files.createDirectories(cikti);
        Object[][] ekranlar = {
                {"1_giris", (Supplier<Parent>) Ekranlar::giris},
                {"2_genel_bakis", (Supplier<Parent>) Ekranlar::genelBakis},
                {"3_ucus_operasyon", (Supplier<Parent>) Ekranlar::ucusOperasyon},
                {"4_kontrol_kulesi", (Supplier<Parent>) Ekranlar::kontrolKulesi},
                {"5_yolcu_islemleri", (Supplier<Parent>) Ekranlar::yolcuIslemleri},
                {"6_sorgulama_siralama", (Supplier<Parent>) Ekranlar::sorgulama},
                {"7_binis_karti", (Supplier<Parent>) Ekranlar::binisKarti},
                {"8_genel_bakis_koyu", (Supplier<Parent>) Ekranlar::genelBakisKoyu},
        };
        try {
            for (Object[] e : ekranlar) {
                String ad = (String) e[0];
                if (sadece != null && !ad.contains(sadece)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Parent kok = ((Supplier<Parent>) e[1]).get();
                kaydet(kok, css, cikti.resolve(ad + ".png"));
                System.out.println("kaydedildi: " + ad);
            }
        } finally {
            Platform.exit();
        }
    }

    static void kaydet(Parent kok, String css, Path dosya) throws Exception {
        if (kok instanceof Region r) {
            r.setMinSize(GEN, YUK);
            r.setPrefSize(GEN, YUK);
            r.setMaxSize(GEN, YUK);
        }
        Scene sahne = new Scene(kok, GEN, YUK);
        sahne.getStylesheets().add(css);
        kok.setClip(new Rectangle(GEN, YUK));
        for (int i = 0; i < 3; i++) {
            kok.applyCss();
            kok.resize(GEN, YUK);
            kok.layout();
        }
        SnapshotParameters p = new SnapshotParameters();
        p.setTransform(Transform.scale(2, 2));
        p.setFill(Color.WHITE);
        WritableImage img = kok.snapshot(p, null);
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        int[] pikseller = new int[w * h];
        PixelReader okuyucu = img.getPixelReader();
        okuyucu.getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pikseller, 0, w);
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        bi.setRGB(0, 0, w, h, pikseller, 0, w);
        ImageIO.write(bi, "png", dosya.toFile());
    }
}
