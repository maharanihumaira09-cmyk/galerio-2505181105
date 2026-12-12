package gui;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/** Menjalankan pekerjaan lambat (basis data, berkas) di thread latar agar jendela tidak membeku. */
// Dibantu AI (Claude): pembungkus SwingWorker (syarat teknis 8: pekerjaan berat di luar EDT).
public final class KerjaLatar {

    private KerjaLatar() {
    }

    public static <T> void jalankan(Callable<T> kerja, Consumer<T> berhasil, Consumer<Exception> gagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                try {
                    berhasil.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable sebab = e.getCause();
                    gagal.accept(sebab instanceof Exception ex ? ex : new Exception(sebab));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
