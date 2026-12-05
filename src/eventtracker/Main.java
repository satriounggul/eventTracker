package eventtracker;

import eventtracker.gui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Titik masuk aplikasi GUI Event Progress Tracker.
public class Main {
    public static void main(String[] args) {
        // Coba atur Look and Feel sistem
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Gunakan default Look and Feel jika sistem tidak tersedia
        }
        eventtracker.gui.Theme.applyGlobalTheme();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame();

                // Gunakan untuk memasukkan data dummy pada run
                eventtracker.model.Event sampleEvent = eventtracker.io.SampleData.create();
                if (sampleEvent != null) {
                    frame.setEvent(sampleEvent);
                }

                frame.setVisible(true);
            }
        });
    }
}
