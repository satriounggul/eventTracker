package eventtracker.gui;

import eventtracker.exception.InvalidDataException;
import eventtracker.io.FileManager;
import eventtracker.io.ReportExporter;
import eventtracker.io.SampleData;
import eventtracker.io.TextUtil;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Member;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

// Jendela utama aplikasi Event Progress Tracker.
public class MainFrame extends JFrame {
    private static final String APP_TITLE = "Event Progress Tracker";

    private Event currentEvent;
    private File currentFile;
    private boolean dirty;
    private Member currentUser;

    private JComboBox<String> userComboBox;
    private boolean updatingUserComboBox;
    private JLabel eventInfoLabel;
    private JLabel statusBarLabel;

    private DashboardPanel dashboardPanel;
    private TaskPanel taskPanel;
    private DivisionPanel divisionPanel;
    private MeetingPanel meetingPanel;
    private List<RefreshablePanel> tabPanels;

    private Thread monitorThread;
    private boolean monitorRunning;

    // Constructor inisialisasi jendela utama, event default, dan thread pemantau status.
    public MainFrame() {
        super(APP_TITLE);
        dirty = false;
        currentFile = null;
        currentUser = null;
        updatingUserComboBox = false;
        monitorRunning = true;
        tabPanels = new ArrayList<>();

        try {
            currentEvent = new Event("Belum Ada Event", LocalDate.now());
        } catch (InvalidDataException e) {
            // Default aman
        }

        initComponents();
        refreshAll();
        startStatusMonitor();
    }

    // Method menyusun komponen utama jendela aplikasi.
    private void initComponents() {
        configureWindow();
        buildMenuBar();
        buildToolBar();
        buildTabbedPane();
        buildStatusBar();
    }

    // Method mengatur ukuran, posisi, dan aksi penutupan jendela.
    private void configureWindow() {
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (promptSaveIfDirty()) {
                    shutdownApp();
                }
            }
        });
    }

    // Method membangun menu bar utama (File dan Tampilan).
    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(buildFileMenu());
        menuBar.add(buildViewMenu());
        setJMenuBar(menuBar);
    }

    // Method membangun menu File beserta seluruh item aksi berkas.
    private JMenu buildFileMenu() {
        JMenu fileMenu = new JMenu("File");

        fileMenu.add(createMenuItem("Event Baru", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onNewEvent();
            }
        }));
        fileMenu.add(createMenuItem("Buka Event...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onOpenEvent();
            }
        }));
        fileMenu.add(createMenuItem("Simpan", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSave();
            }
        }));
        fileMenu.add(createMenuItem("Simpan Sebagai...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSaveAs();
            }
        }));
        fileMenu.add(createMenuItem("Muat Data Contoh", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onLoadSampleData();
            }
        }));
        fileMenu.addSeparator();
        fileMenu.add(createMenuItem("Export Laporan TXT...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onExportTxt();
            }
        }));
        fileMenu.add(createMenuItem("Export Tugas CSV...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onExportCsv();
            }
        }));
        fileMenu.addSeparator();
        fileMenu.add(createMenuItem("Keluar", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (promptSaveIfDirty()) {
                    shutdownApp();
                }
            }
        }));

        return fileMenu;
    }

    // Method membangun menu Tampilan untuk memilih Look and Feel Swing.
    private JMenu buildViewMenu() {
        JMenu viewMenu = new JMenu("Tampilan");
        UIManager.LookAndFeelInfo[] lafs = UIManager.getInstalledLookAndFeels();
        ButtonGroup lafGroup = new ButtonGroup();
        String currentLafClass = UIManager.getLookAndFeel().getClass().getName();

        for (int i = 0; i < lafs.length; i++) {
            final UIManager.LookAndFeelInfo laf = lafs[i];
            JRadioButtonMenuItem lafItem = new JRadioButtonMenuItem(laf.getName());
            if (laf.getClassName().equals(currentLafClass)) {
                lafItem.setSelected(true);
            }
            lafGroup.add(lafItem);
            lafItem.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    applyLookAndFeel(laf.getClassName());
                }
            });
            viewMenu.add(lafItem);
        }

        return viewMenu;
    }

    // Helper membuat item menu dengan ActionListener.
    private JMenuItem createMenuItem(String label, ActionListener listener) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(listener);
        return item;
    }

    // Method mengganti tema Look and Feel aplikasi.
    private void applyLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(MainFrame.this);
        } catch (Exception ex) {
            showError("Gagal mengganti tema: " + ex.getMessage());
        }
    }

    // Method membangun toolbar atas berisi pilihan pengguna dan info event aktif.
    private void buildToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

        userComboBox = new JComboBox<>();
        userComboBox.setPreferredSize(new Dimension(220, 26));
        userComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onUserSelectionChanged();
            }
        });

        eventInfoLabel = new JLabel("Event: -");
        eventInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        toolBar.add(new JLabel("Masuk sebagai:"));
        toolBar.add(userComboBox);
        toolBar.add(new JSeparator(JSeparator.VERTICAL));
        toolBar.add(eventInfoLabel);

        add(toolBar, BorderLayout.NORTH);
    }

    // Method membangun tab utama dan mendaftarkannya ke list polimorfik tabPanels.
    private void buildTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        dashboardPanel = new DashboardPanel(this);
        taskPanel = new TaskPanel(this);
        divisionPanel = new DivisionPanel(this);
        meetingPanel = new MeetingPanel(this);

        tabPanels.clear();
        tabPanels.add(dashboardPanel);
        tabPanels.add(taskPanel);
        tabPanels.add(divisionPanel);
        tabPanels.add(meetingPanel);

        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Tugas", taskPanel);
        tabbedPane.addTab("Divisi dan Anggota", divisionPanel);
        tabbedPane.addTab("Notulensi", meetingPanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    // Method membangun status bar di bagian bawah jendela.
    private void buildStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusBarLabel = new JLabel("Siap.");
        statusBarLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusPanel.add(statusBarLabel, BorderLayout.WEST);
        add(statusPanel, BorderLayout.SOUTH);
    }

    // Method menangani perpindahan pengguna aktif pada dropdown toolbar.
    private void onUserSelectionChanged() {
        if (updatingUserComboBox) {
            return;
        }
        int selectedIndex = userComboBox.getSelectedIndex();
        if (selectedIndex <= 0 || currentEvent == null || selectedIndex > currentEvent.getMemberCount()) {
            currentUser = null;
        } else {
            currentUser = currentEvent.getMember(selectedIndex - 1);
        }
        refreshAll();
    }

    // Method menjalankan background thread pemantau status bar.
    private void startStatusMonitor() {
        monitorThread = new Thread(new StatusMonitor());
        monitorThread.start();
    }

    // Method tersinkronisasi mengecek apakah thread pemantau masih aktif.
    private synchronized boolean isMonitorRunning() {
        return monitorRunning;
    }

    // Method tersinkronisasi menghentikan loop thread pemantau.
    private synchronized void stopMonitor() {
        monitorRunning = false;
    }

    // Method menghentikan thread background dan menutup aplikasi secara bersih.
    private void shutdownApp() {
        stopMonitor();
        if (monitorThread != null) {
            monitorThread.interrupt();
        }
        dispose();
        System.exit(0);
    }

    // Runnable untuk memperbarui status event dan ukuran file secara berkala di background.
    private class StatusMonitor implements Runnable {
        @Override
        public void run() {
            while (isMonitorRunning()) {
                final String statusText = buildStatusText();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        if (statusBarLabel != null) {
                            statusBarLabel.setText(statusText);
                        }
                    }
                });
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    // Runnable untuk mengekspor laporan TXT atau CSV di background thread agar GUI tetap responsif.
    private class ExportWorker implements Runnable {
        private Event eventToExport;
        private File targetFile;
        private boolean exportAsCsv;

        public ExportWorker(Event eventToExport, File targetFile, boolean exportAsCsv) {
            this.eventToExport = eventToExport;
            this.targetFile = targetFile;
            this.exportAsCsv = exportAsCsv;
        }

        @Override
        public void run() {
            try {
                if (exportAsCsv) {
                    ReportExporter.exportCsv(eventToExport, targetFile);
                } else {
                    ReportExporter.exportTxt(eventToExport, targetFile);
                }
                final String successMessage = (exportAsCsv ? "Daftar tugas berhasil diexport ke: " : "Laporan berhasil diexport ke: ")
                        + targetFile.getName() + " (" + targetFile.length() + " bytes)";
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        showInfo(successMessage);
                    }
                });
            } catch (final IOException ex) {
                final String errorMessage = (exportAsCsv ? "Gagal menulis CSV: " : "Gagal menulis laporan: ")
                        + ex.getMessage();
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        showError(errorMessage);
                    }
                });
            }
        }
    }

    // Method tersinkronisasi menyusun teks ringkasan pada status bar.
    private synchronized String buildStatusText() {
        StringBuilder sb = new StringBuilder();
        if (currentEvent != null) {
            sb.append("Tugas: ").append(currentEvent.getTotalDone())
              .append("/").append(currentEvent.getTotalTasks())
              .append(" selesai | Terlambat: ").append(currentEvent.getTotalLate());
        } else {
            sb.append("Belum ada event aktif");
        }

        if (currentFile != null && currentFile.exists()) {
            sb.append(" | File: ").append(currentFile.getName())
              .append(" (").append(currentFile.length()).append(" bytes)");
        } else {
            sb.append(" | File belum disimpan");
        }

        if (dirty) {
            sb.append(" [Perubahan belum disimpan]");
        }
        return sb.toString();
    }

    // Method getter event aktif.
    public Event getEvent() {
        return currentEvent;
    }

    // Method setter event aktif sekaligus mereset status simpan dan pengguna.
    public void setEvent(Event event) {
        this.currentEvent = event;
        this.dirty = false;
        this.currentFile = null;
        this.currentUser = null;
        refreshAll();
    }

    // Method getter pengguna yang sedang aktif.
    public Member getCurrentUser() {
        return currentUser;
    }

    // Method mengecek hak akses edit pada divisi tertentu.
    public boolean canEdit(String divisionName) {
        if (currentUser == null) {
            return true;
        }
        return currentUser.canEdit(divisionName);
    }

    // Method mengecek hak akses pengelolaan event (divisi & anggota).
    public boolean canManage() {
        if (currentUser == null) {
            return true;
        }
        return currentUser.canManageEvent();
    }

    // Method menandai adanya perubahan data dan memperbarui seluruh tampilan.
    public void dataChanged() {
        dirty = true;
        refreshAll();
    }

    // Method menyegarkan seluruh elemen UI jendela utama dan semua tab panel.
    public void refreshAll() {
        updateWindowTitle();
        updateEventInfoLabel();
        refreshUserComboBox();
        refreshAllPanels();
        updateStatusBar();
    }

    // Method memperbarui judul jendela dengan nama event dan tanda perubahan.
    private void updateWindowTitle() {
        StringBuilder title = new StringBuilder(APP_TITLE);
        if (currentEvent != null) {
            title.append(" - ").append(currentEvent.getName());
        }
        if (dirty) {
            title.append(" *");
        }
        setTitle(title.toString());
    }

    // Method memperbarui label informasi event di toolbar.
    private void updateEventInfoLabel() {
        if (currentEvent != null) {
            eventInfoLabel.setText("Event: " + currentEvent.getName()
                    + " (" + TextUtil.formatDate(currentEvent.getDate()) + ")");
        } else {
            eventInfoLabel.setText("Event: -");
        }
    }

    // Method mengisi ulang dropdown pengguna sesuai daftar anggota event.
    private void refreshUserComboBox() {
        updatingUserComboBox = true;
        userComboBox.removeAllItems();
        userComboBox.addItem("(Akses Penuh / Tamu)");

        if (currentEvent != null) {
            for (int i = 0; i < currentEvent.getMemberCount(); i++) {
                userComboBox.addItem(currentEvent.getMember(i).toString());
            }
        }

        int selectedIndex = findCurrentUserIndex();
        if (selectedIndex == -1) {
            currentUser = null;
            userComboBox.setSelectedIndex(0);
        } else {
            userComboBox.setSelectedIndex(selectedIndex);
        }
        updatingUserComboBox = false;
    }

    // Method mencari posisi indeks currentUser di dalam dropdown pengguna.
    private int findCurrentUserIndex() {
        if (currentUser == null) {
            return 0;
        }
        if (currentEvent != null) {
            for (int i = 0; i < currentEvent.getMemberCount(); i++) {
                if (currentEvent.getMember(i) == currentUser) {
                    return i + 1;
                }
            }
        }
        return -1;
    }

    // Method memperbarui seluruh panel tab secara polimorfik.
    private void refreshAllPanels() {
        for (RefreshablePanel panel : tabPanels) {
            panel.refresh();
        }
    }

    // Method memperbarui teks status bar secara langsung.
    private void updateStatusBar() {
        if (statusBarLabel != null) {
            statusBarLabel.setText(buildStatusText());
        }
    }

    // Method menampilkan dialog pesan kesalahan.
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    // Method menampilkan dialog pesan informasi.
    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    // Method menanyakan konfirmasi simpan bila terdapat perubahan yang belum disimpan.
    public boolean promptSaveIfDirty() {
        if (!dirty) {
            return true;
        }
        int option = JOptionPane.showConfirmDialog(
                this,
                "Ada perubahan yang belum disimpan. Simpan sekarang?",
                "Konfirmasi Simpan",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            return onSave();
        } else if (option == JOptionPane.NO_OPTION) {
            return true;
        }
        return false;
    }

    // Helper menyiapkan JFileChooser dengan filter ekstensi dan nama file bawaan.
    private JFileChooser createFileChooser(String title, String filterDescription, String extension, String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter(filterDescription, extension));
        if (defaultFileName != null && !defaultFileName.isEmpty()) {
            chooser.setSelectedFile(new File(defaultFileName));
        }
        return chooser;
    }

    // Helper memastikan file keluaran memiliki ekstensi yang sesuai.
    private File ensureFileExtension(File file, String extension) {
        String dotExt = "." + extension.toLowerCase();
        if (!file.getName().toLowerCase().endsWith(dotExt)) {
            return new File(file.getAbsolutePath() + dotExt);
        }
        return file;
    }

    // Method menangani pembuatan event baru melalui dialog form.
    private void onNewEvent() {
        if (!promptSaveIfDirty()) {
            return;
        }

        JTextField nameTextField = new JTextField(20);
        JTextField dateTextField = new JTextField(TextUtil.formatDate(LocalDate.now().plusDays(30)), 12);
        JTextField divisionTextField = new JTextField(20);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        formPanel.add(new JLabel("Nama Event:"));
        formPanel.add(nameTextField);
        formPanel.add(new JLabel("Tanggal Event (dd-MM-yyyy):"));
        formPanel.add(dateTextField);
        formPanel.add(new JLabel("Divisi Awal (pisahkan koma):"));
        formPanel.add(divisionTextField);

        int result = JOptionPane.showConfirmDialog(
                this, formPanel, "Buat Event Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            createEventFromInput(nameTextField.getText(), dateTextField.getText(), divisionTextField.getText());
        }
    }

    // Method memvalidasi input dialog dan mengaktifkan event baru.
    private void createEventFromInput(String rawName, String rawDate, String rawDivisions) {
        String name = rawName.trim();
        if (name.isEmpty()) {
            showError("Nama event tidak boleh kosong.");
            return;
        }

        LocalDate eventDate;
        try {
            eventDate = TextUtil.parseDate(rawDate);
        } catch (InvalidDataException ex) {
            showError(ex.getMessage());
            return;
        }

        try {
            Event newEvent = new Event(name, eventDate);
            List<String> initialDivisions = TextUtil.splitPics(rawDivisions);
            for (String divisionName : initialDivisions) {
                if (!divisionName.isEmpty()) {
                    newEvent.addDivision(new Division(divisionName, ""));
                }
            }
            setEvent(newEvent);
        } catch (InvalidDataException ex) {
            showError(ex.getMessage());
        }
    }

    // Method menangani pembukaan file event (.evt).
    private void onOpenEvent() {
        if (!promptSaveIfDirty()) {
            return;
        }

        JFileChooser chooser = createFileChooser("Buka File Event", "Event File (*.evt)", "evt", null);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                Event loadedEvent = FileManager.load(selectedFile);
                currentEvent = loadedEvent;
                currentFile = selectedFile;
                dirty = false;
                currentUser = null;
                refreshAll();
                showInfo("Event berhasil dibuka dari: " + selectedFile.getName() + " (" + selectedFile.length() + " bytes)");
            } catch (InvalidDataException ex) {
                showError(ex.getMessage());
            } catch (IOException ex) {
                showError("Gagal membaca file: " + ex.getMessage());
            }
        }
    }

    // Method menyimpan event ke file aktif atau membuka dialog Simpan Sebagai.
    private boolean onSave() {
        if (currentEvent == null) {
            showError("Tidak ada event yang aktif.");
            return false;
        }
        if (currentFile == null) {
            return onSaveAs();
        }
        try {
            FileManager.save(currentEvent, currentFile);
            dirty = false;
            refreshAll();
            showInfo("Data berhasil disimpan (" + currentFile.length() + " bytes).");
            return true;
        } catch (IOException ex) {
            showError("Gagal menyimpan file: " + ex.getMessage());
            return false;
        }
    }

    // Method menyimpan event ke lokasi file baru (.evt).
    private boolean onSaveAs() {
        if (currentEvent == null) {
            showError("Tidak ada event yang aktif.");
            return false;
        }

        String defaultFileName = TextUtil.sanitizeFileName(currentEvent.getName()) + ".evt";
        JFileChooser chooser = createFileChooser("Simpan Event Sebagai", "Event File (*.evt)", "evt", defaultFileName);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = ensureFileExtension(chooser.getSelectedFile(), "evt");
            try {
                FileManager.save(currentEvent, selectedFile);
                currentFile = selectedFile;
                dirty = false;
                refreshAll();
                showInfo("Data berhasil disimpan ke: " + selectedFile.getName() + " (" + selectedFile.length() + " bytes)");
                return true;
            } catch (IOException ex) {
                showError("Gagal menyimpan file: " + ex.getMessage());
                return false;
            }
        }
        return false;
    }

    // Method memuat data contoh bawaan aplikasi.
    private void onLoadSampleData() {
        if (!promptSaveIfDirty()) {
            return;
        }

        Event sampleEvent = SampleData.create();
        if (sampleEvent != null) {
            setEvent(sampleEvent);
            showInfo("Data contoh berhasil dimuat.");
        } else {
            showError("Gagal memuat data contoh.");
        }
    }

    // Method mengekspor laporan progres event ke file TXT melalui background thread.
    private void onExportTxt() {
        if (currentEvent == null) {
            showError("Tidak ada event yang aktif.");
            return;
        }

        String defaultFileName = "Laporan_" + TextUtil.sanitizeFileName(currentEvent.getName()) + ".txt";
        JFileChooser chooser = createFileChooser("Export Laporan TXT", "Text File (*.txt)", "txt", defaultFileName);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File targetFile = ensureFileExtension(chooser.getSelectedFile(), "txt");
            Thread exportThread = new Thread(new ExportWorker(currentEvent, targetFile, false));
            exportThread.start();
        }
    }

    // Method mengekspor daftar tugas event ke file CSV melalui background thread.
    private void onExportCsv() {
        if (currentEvent == null) {
            showError("Tidak ada event yang aktif.");
            return;
        }

        String defaultFileName = "Tugas_" + TextUtil.sanitizeFileName(currentEvent.getName()) + ".csv";
        JFileChooser chooser = createFileChooser("Export Tugas CSV", "CSV File (*.csv)", "csv", defaultFileName);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File targetFile = ensureFileExtension(chooser.getSelectedFile(), "csv");
            Thread exportThread = new Thread(new ExportWorker(currentEvent, targetFile, true));
            exportThread.start();
        }
    }
}