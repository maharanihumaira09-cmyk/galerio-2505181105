package gui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Memuat gambar karya dari folder gambar di dalam JAR dan menyimpannya agar tidak dibaca ulang. */
// Dibantu AI (Claude): pemuat gambar dari classpath dengan cadangan gambar polos (syarat teknis 8).
public final class PemuatGambar {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private PemuatGambar() {
    }

    public static synchronized BufferedImage ambil(String berkas) {
        return CACHE.computeIfAbsent(berkas, PemuatGambar::muat);
    }

    private static BufferedImage muat(String berkas) {
        try (InputStream in = PemuatGambar.class.getResourceAsStream("/gambar/" + berkas)) {
            if (in != null) {
                BufferedImage g = ImageIO.read(in);
                if (g != null) {
                    return g;
                }
            }
        } catch (IOException e) {
            System.err.println("Gambar " + berkas + " tidak terbaca: " + e.getMessage());
        }
        return pengganti();
    }

    private static BufferedImage pengganti() {
        BufferedImage g = new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = g.createGraphics();
        g2.setPaint(new GradientPaint(0, 0, new Color(0x3A3F4F), 640, 480, new Color(0xC8A24A)));
        g2.fillRect(0, 0, 640, 480);
        g2.dispose();
        return g;
    }
}
