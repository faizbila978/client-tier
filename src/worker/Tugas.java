package worker;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;

/** SwingWorker serbaguna: kerja di background, hasil kembali di EDT. */
public class Tugas<T> extends SwingWorker<T, Void> {
    private final Callable<T> kerja;
    private final Consumer<T> selesai;

    public Tugas(Callable<T> kerja, Consumer<T> selesai) {
        this.kerja = kerja;
        this.selesai = selesai;
    }

    @Override
    protected T doInBackground() throws Exception {
        return kerja.call();
    }

    @Override
    protected void done() {
        try {
            selesai.accept(get());
        } catch (Exception e) {
            Throwable c = e.getCause() != null ? e.getCause() : e;
            JOptionPane.showMessageDialog(null, c.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
