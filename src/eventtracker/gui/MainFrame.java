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
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

// Jendela utama aplikasi Event Progress Tracker.
public class MainFrame extends JFrame {
    private static final String APP_TITLE = "Progresync";

    private Event currentEvent;
    private File currentFile;
    private boolean dirty;
    private Member currentUser;

    private JComboBox<String> userComboBox;
    private boolean updatingUserComboBox;
    private JLabel eventInfoLabel;
    private JLabel eventDateLabel;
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

    // Constructor inisialisasi jendela utama, event default, dan thread pemantau
    // status.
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

        // Muat ikon jendela dari classpath resource (format PNG)
        URL iconUrl = MainFrame.class.getResource("/eventtracker/img/logo1.png");
        if (iconUrl != null) {
            try {
                BufferedImage windowIcon = ImageIO.read(iconUrl);
                if (windowIcon != null) {
                    setIconImage(windowIcon);
                }
            } catch (IOException ignored) {
                // Abaikan jika ikon jendela gagal dimuat agar aplikasi tetap berjalan
            }
        }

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

    // Method membangun toolbar atas berisi tombol File modern, info event aktif,
    // dan pilihan pengguna.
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
        divider.setPreferredSize(new Dimension(1, 28));

        eventInfoLabel = new JLabel("-");
        eventInfoLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        eventInfoLabel.setForeground(Theme.TEXT_PRIMARY);

        eventDateLabel = new JLabel("");
        eventDateLabel.setFont(Theme.FONT_SMALL);
        eventDateLabel.setForeground(Theme.TEXT_SECONDARY);

        JPanel eventTextPanel = new JPanel(new GridLayout(2, 1, 0, 1));
        eventTextPanel.setOpaque(false);
        eventTextPanel.add(eventInfoLabel);
        eventTextPanel.add(eventDateLabel);

        JPanel leftHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftHeaderPanel.setOpaque(false);
        leftHeaderPanel.add(fileButton);
        leftHeaderPanel.add(divider);
        leftHeaderPanel.add(eventTextPanel);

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

    // import java.awt.image.BufferedImage;

private static BufferedImage cropToContent(Image src) {
    int w = src.getWidth(null), h = src.getHeight(null);
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = img.createGraphics();
    g.drawImage(src, 0, 0, null);
    g.dispose();

    int bg = img.getRGB(0, 0);
    boolean transparentBg = (bg >>> 24) == 0;
    int minX = w, minY = h, maxX = -1, maxY = -1;

    for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
            int p = img.getRGB(x, y);
            boolean isBg = transparentBg ? (p >>> 24) == 0 : p == bg;
            if (!isBg) {
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }
        }
    }
    if (maxX < 0) return img; // gambar kosong, kembalikan apa adanya
    return img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
}

    // Mengecilkan gambar secara bertahap (setengah-setengah) agar tetap tajam.
    private static BufferedImage scaleSmooth(BufferedImage src, int targetW) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (targetW <= 0 || w <= 0 || h <= 0) {
            return src;
        }
        int targetH = Math.max(1, (int) Math.round((double) h * targetW / w));
        BufferedImage cur = src;
        while (cur.getWidth() / 2 > targetW) {
            int nextW = Math.max(targetW, cur.getWidth() / 2);
            int nextH = Math.max(1, (int) Math.round((double) cur.getHeight() * nextW / cur.getWidth()));
            cur = drawScaled(cur, nextW, nextH);
        }
        if (cur.getWidth() != targetW || cur.getHeight() != targetH) {
            cur = drawScaled(cur, targetW, targetH);
        }
        return cur;
    }

    // Menggambar ulang BufferedImage ke ukuran tertentu dengan interpolasi bilinear berkualitas tinggi.
    private static BufferedImage drawScaled(BufferedImage src, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dst.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(src, 0, 0, w, h, null);
        g2.dispose();
        return dst;
    }

    // Komponen kustom untuk menampilkan bitmap fisik logo ke dalam ukuran logis HiDPI.
    private static class LogoView extends JComponent {
        private final BufferedImage img;
        private final int logicalW;
        private final int logicalH;

        LogoView(BufferedImage img, int logicalW) {
            this.img = img;
            this.logicalW = logicalW;
            this.logicalH = Math.max(1, (int) Math.round((double) img.getHeight() * logicalW / img.getWidth()));
            setOpaque(false);
            Dimension size = new Dimension(this.logicalW, this.logicalH);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(img, 0, 0, logicalW, logicalH, null);
            g2.dispose();
        }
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

        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setAlignmentX(LEFT_ALIGNMENT);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 8));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(LEFT_ALIGNMENT);
        logoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); // cegah BoxLayout meregangkan panel

        BufferedImage logoImage = null;
        URL logoUrl = MainFrame.class.getResource("/eventtracker/img/logo1.png");
        if (logoUrl != null) {
            try {
                logoImage = ImageIO.read(logoUrl);
            } catch (IOException ignored) {
                // Gunakan fallback teks jika gambar gagal dibaca
            }
        }
        if (logoImage != null && logoImage.getWidth() > 0 && logoImage.getHeight() > 0) {
            BufferedImage cropped = cropToContent(logoImage);

            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            double sx = gd.getDefaultConfiguration().getDefaultTransform().getScaleX(); // 1.0 di 100%, 1.25 di 125%, dst.

            int logicalW = 170;
            int physicalW = (int) Math.round(logicalW * sx);
            BufferedImage scaled = scaleSmooth(cropped, physicalW);
            logoRow.add(new LogoView(scaled, logicalW));
        } else {
            JLabel fallbackLabel = new JLabel("Progresync");
            fallbackLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            fallbackLabel.setForeground(Theme.TEXT_SIDEBAR);
            logoRow.add(fallbackLabel);
        }
        brandPanel.add(logoRow);

        sidebar.add(brandPanel);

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

    // Runnable untuk memperbarui status event dan ukuran file secara berkala di
    // background.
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

    // Runnable untuk mengekspor laporan TXT atau CSV di background thread agar GUI
    // tetap responsif.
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
                final String successMessage = (exportAsCsv ? "Daftar tugas berhasil diexport ke: "
                        : "Laporan berhasil diexport ke: ")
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

    // Method memperbarui judul jendela aplikasi.
    private void updateWindowTitle() {
        setTitle(APP_TITLE);
    }

    // Method memperbarui label informasi event dan tanggal di toolbar.
    private void updateEventInfoLabel() {
        if (currentEvent != null) {
            eventInfoLabel.setText(currentEvent.getName());
            eventDateLabel.setText(TextUtil.formatIndonesianDate(currentEvent.getDate()));
        } else {
            eventInfoLabel.setText("-");
            eventDateLabel.setText("");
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

    // Method menanyakan konfirmasi simpan bila terdapat perubahan yang belum
    // disimpan.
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
    private JFileChooser createFileChooser(String title, String filterDescription, String extension,
            String defaultFileName) {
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
                showInfo("Event berhasil dibuka dari: " + selectedFile.getName() + " (" + selectedFile.length()
                        + " bytes)");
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
                showInfo("Data berhasil disimpan ke: " + selectedFile.getName() + " (" + selectedFile.length()
                        + " bytes)");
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

    // Method mengekspor laporan progres event ke file TXT melalui background
    // thread.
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