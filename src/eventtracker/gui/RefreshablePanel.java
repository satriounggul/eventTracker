package eventtracker.gui;

import eventtracker.model.Event;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// Kelas dasar abstrak untuk semua panel tab yang dapat diperbarui ulang.
public abstract class RefreshablePanel extends JPanel {
    protected MainFrame frame;

    // Constructor inisialisasi referensi ke jendela utama.
    public RefreshablePanel(MainFrame frame) {
        this.frame = frame;
    }

    // Alur refresh seragam untuk seluruh panel anak.
    public void refresh() {
        Event event = frame.getEvent();
        if (event == null) {
            resetDisplay();
        } else {
            refreshContent(event);
        }
        updateButtonStates();
    }

    // Method abstrak untuk mengosongkan tampilan saat belum ada event.
    protected abstract void resetDisplay();

    // Method abstrak untuk mengisi ulang konten panel berdasarkan data event.
    protected abstract void refreshContent(Event event);

    // Hook untuk memperbarui status aktif/nonaktif tombol sesuai hak akses.
    protected void updateButtonStates() {
        // Implementasi default kosong untuk panel tanpa tombol aksi.
    }

    // Helper membuat model tabel yang tidak dapat diedit langsung oleh pengguna.
    protected DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Helper mengatur lebar kolom tabel secara berurutan.
    protected void configureTableColumnWidths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // Helper membuat satu baris form berisi label di kiri dan komponen input di kanan.
    protected JPanel createFormRow(String labelText, JComponent field, int labelWidth) {
        JPanel rowPanel = new JPanel(new BorderLayout(8, 0));
        rowPanel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_SECONDARY);
        label.setPreferredSize(new Dimension(labelWidth, 26));
        rowPanel.add(label, BorderLayout.WEST);
        rowPanel.add(field, BorderLayout.CENTER);
        return rowPanel;
    }

    // Helper mengisi ulang dropdown divisi sambil mempertahankan pilihan sebelumnya.
    protected void populateDivisionComboBox(JComboBox<String> comboBox, String defaultItem, Event event) {
        String previousSelection = (String) comboBox.getSelectedItem();
        comboBox.removeAllItems();
        comboBox.addItem(defaultItem);

        if (event != null) {
            for (int i = 0; i < event.getDivisionCount(); i++) {
                comboBox.addItem(event.getDivision(i).getName());
            }
        }

        if (previousSelection != null) {
            comboBox.setSelectedItem(previousSelection);
            if (comboBox.getSelectedIndex() < 0) {
                comboBox.setSelectedIndex(0);
            }
        }
    }
}