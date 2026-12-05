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
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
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
    private CardLayout contentCardLayout;
    private JPanel contentAreaPanel;
    private List<JButton> sidebarButtons;
    private int activeNavIndex;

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
        buildToolBar();
        buildTabbedPane();
        buildStatusBar();
    }

    // Method mengatur ukuran, posisi, dan aksi penutupan jendela.
    private void configureWindow() {
        setSize(1120, 740);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_APP);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (promptSaveIfDirty()) {
                    shutdownApp();
                }
            }
        });
    }

    // Method membangun popup menu File modern beserta seluruh item aksi berkas.
    private JPopupMenu buildFilePopupMenu() {
        JPopupMenu fileMenu = new JPopupMenu();
        Theme.stylePopupMenu(fileMenu);

        fileMenu.add(Theme.createPopupMenuItem("Event Baru", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onNewEvent();
            }
        }));
        fileMenu.add(Theme.createPopupMenuItem("Buka Event...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onOpenEvent();
            }
        }));
        fileMenu.add(Theme.createPopupMenuItem("Simpan", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSave();
            }
        }));
        fileMenu.add(Theme.createPopupMenuItem("Simpan Sebagai...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSaveAs();
            }
        }));
        fileMenu.add(Theme.createPopupMenuItem("Muat Data Contoh", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onLoadSampleData();
            }
        }));
        fileMenu.add(Theme.createPopupSeparator());
        fileMenu.add(Theme.createPopupMenuItem("Export Laporan TXT...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onExportTxt();
            }
        }));
        fileMenu.add(Theme.createPopupMenuItem("Export Tugas CSV...", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onExportCsv();
            }
        }));
        fileMenu.add(Theme.createPopupSeparator());
        fileMenu.add(Theme.createPopupMenuItem("Keluar", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (promptSaveIfDirty()) {
                    shutdownApp();
                }
            }
        }));

        return fileMenu;
    }

    // Method membangun toolbar atas berisi tombol File modern, info event aktif, dan pilihan pengguna.
    private void buildToolBar() {
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Theme.BG_CARD);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));

        final JButton fileButton = Theme.createMenuDropdownButton("File");
        final JPopupMenu filePopupMenu = buildFilePopupMenu();
        fileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                filePopupMenu.show(fileButton, 0, fileButton.getHeight() + 6);
            }
        });

        JPanel divider = new JPanel();
        divider.setBackground(Theme.BORDER);
        divider.setPreferredSize(new Dimension(1, 22));

        eventInfoLabel = new JLabel("Event: -");
        eventInfoLabel.setFont(Theme.FONT_TITLE);
        eventInfoLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel leftHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHeaderPanel.setOpaque(false);
        leftHeaderPanel.add(fileButton);
        leftHeaderPanel.add(divider);
        leftHeaderPanel.add(eventInfoLabel);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userPanel.setOpaque(false);

        JLabel loginLabel = new JLabel("Masuk sebagai:");
        loginLabel.setFont(Theme.FONT_SMALL);
        loginLabel.setForeground(Theme.TEXT_SECONDARY);

        userComboBox = new JComboBox<>();
        Theme.styleComboBox(userComboBox);
        userComboBox.setPreferredSize(new Dimension(220, 30));
        userComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onUserSelectionChanged();
            }
        });

        userPanel.add(loginLabel);
        userPanel.add(userComboBox);

        headerBar.add(leftHeaderPanel, BorderLayout.WEST);
        headerBar.add(userPanel, BorderLayout.EAST);

        add(headerBar, BorderLayout.NORTH);
    }

    // Method membangun sidebar navigasi modern dan area konten berbasis CardLayout.
    private void buildTabbedPane() {
        dashboardPanel = new DashboardPanel(this);
        taskPanel = new TaskPanel(this);
        divisionPanel = new DivisionPanel(this);
        meetingPanel = new MeetingPanel(this);

        tabPanels.clear();
        tabPanels.add(dashboardPanel);
        tabPanels.add(taskPanel);
        tabPanels.add(divisionPanel);
        tabPanels.add(meetingPanel);

        contentCardLayout = new CardLayout();
        contentAreaPanel = new JPanel(contentCardLayout);
        contentAreaPanel.setBackground(Theme.BG_APP);

        String[] navTitles = new String[] { "Dashboard", "Daftar Tugas", "Divisi & Anggota", "Notulensi Rapat" };
        RefreshablePanel[] panels = new RefreshablePanel[] {
            dashboardPanel, taskPanel, divisionPanel, meetingPanel
        };

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));

        JLabel brandTitle = new JLabel("Event Tracker");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brandTitle.setForeground(Theme.TEXT_SIDEBAR);
        brandTitle.setAlignmentX(LEFT_ALIGNMENT);
        brandTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 2, 8));

        JLabel brandSubtitle = new JLabel("Manajemen Panitia");
        brandSubtitle.setFont(Theme.FONT_SMALL);
        brandSubtitle.setForeground(Theme.TEXT_MUTED);
        brandSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        brandSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 8));

        sidebar.add(brandTitle);
        sidebar.add(brandSubtitle);

        sidebarButtons = new ArrayList<>();
        activeNavIndex = 0;

        for (int i = 0; i < navTitles.length; i++) {
            final int index = i;
            final String cardKey = "CARD_" + i;
            contentAreaPanel.add(panels[i], cardKey);

            JButton navButton = createSidebarButton(navTitles[i], index);
            navButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    activeNavIndex = index;
                    contentCardLayout.show(contentAreaPanel, cardKey);
                    updateSidebarSelection();
                }
            });
            sidebarButtons.add(navButton);
            sidebar.add(navButton);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());
        updateSidebarSelection();

        add(sidebar, BorderLayout.WEST);
        add(contentAreaPanel, BorderLayout.CENTER);
    }

    // Helper membuat tombol navigasi sidebar bergaya modern.
    private JButton createSidebarButton(String text, final int index) {
        final JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (activeNavIndex != index) {
                    btn.setBackground(Theme.BG_SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (activeNavIndex != index) {
                    btn.setBackground(Theme.BG_SIDEBAR);
                }
            }
        });
        return btn;
    }

    // Memperbarui warna tombol sidebar yang sedang aktif.
    private void updateSidebarSelection() {
        for (int i = 0; i < sidebarButtons.size(); i++) {
            JButton btn = sidebarButtons.get(i);
            if (i == activeNavIndex) {
                btn.setBackground(Theme.BG_SIDEBAR_ACTIVE);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(Theme.BG_SIDEBAR);
                btn.setForeground(Theme.TEXT_SIDEBAR);
            }
        }
    }

    // Method membangun status bar di bagian bawah jendela.
    private void buildStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(Theme.BG_CARD);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        statusBarLabel = new JLabel("Siap.");
        statusBarLabel.setFont(Theme.FONT_SMALL);
        statusBarLabel.setForeground(Theme.TEXT_SECONDARY);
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