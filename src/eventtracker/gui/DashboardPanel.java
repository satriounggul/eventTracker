package eventtracker.gui;

import eventtracker.io.TextUtil;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Task;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// Panel Dashboard untuk menampilkan ringkasan progres event, progres divisi, dan daftar tugas penting.
public class DashboardPanel extends RefreshablePanel {
    private static final String[] TASK_TABLE_COLUMNS = new String[] {
        "Judul Tugas", "Divisi", "PIC", "Deadline"
    };

    private JProgressBar totalProgressBar;
    private JLabel totalSummaryLabel;
    private JPanel divisionListPanel;
    private JTable lateTasksTable;
    private DefaultTableModel lateTasksTableModel;
    private JTable upcomingTasksTable;
    private DefaultTableModel upcomingTasksTableModel;

    // Constructor inisialisasi panel dashboard.
    public DashboardPanel(MainFrame frame) {
        super(frame);
        initComponents();
    }

    // Method menyusun tata letak utama panel dashboard.
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createProgressSection(), BorderLayout.NORTH);
        add(createTaskTablesSplitPane(), BorderLayout.CENTER);
    }

    // Method membangun bagian atas yang berisi progres keseluruhan dan daftar progres divisi.
    private JPanel createProgressSection() {
        JPanel progressSection = new JPanel(new BorderLayout(5, 5));
        progressSection.add(createSummaryPanel(), BorderLayout.NORTH);
        progressSection.add(createDivisionListScrollPane(), BorderLayout.CENTER);
        return progressSection;
    }

    // Method membangun panel progres keseluruhan event.
    private JPanel createSummaryPanel() {
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Progres Keseluruhan Event"),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));

        totalProgressBar = new JProgressBar(0, 100);
        totalProgressBar.setStringPainted(true);
        totalProgressBar.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalProgressBar.setPreferredSize(new Dimension(800, 30));

        totalSummaryLabel = new JLabel("0 dari 0 tugas selesai (0%)");
        totalSummaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        summaryPanel.add(totalProgressBar);
        summaryPanel.add(Box.createVerticalStrut(6));
        summaryPanel.add(totalSummaryLabel);
        return summaryPanel;
    }

    // Method membangun area gulir untuk daftar progres per divisi.
    private JScrollPane createDivisionListScrollPane() {
        divisionListPanel = new JPanel();
        divisionListPanel.setLayout(new BoxLayout(divisionListPanel, BoxLayout.Y_AXIS));

        JScrollPane divisionScrollPane = new JScrollPane(divisionListPanel);
        divisionScrollPane.setBorder(BorderFactory.createTitledBorder("Progres Divisi"));
        divisionScrollPane.setPreferredSize(new Dimension(800, 160));
        return divisionScrollPane;
    }

    // Method membangun panel terpisah untuk tabel tugas terlambat dan 5 deadline terdekat.
    private JSplitPane createTaskTablesSplitPane() {
        lateTasksTableModel = createReadOnlyTableModel(TASK_TABLE_COLUMNS);
        lateTasksTable = new JTable(lateTasksTableModel);
        JScrollPane lateScrollPane = new JScrollPane(lateTasksTable);
        lateScrollPane.setBorder(BorderFactory.createTitledBorder("Tugas Terlambat"));

        upcomingTasksTableModel = createReadOnlyTableModel(TASK_TABLE_COLUMNS);
        upcomingTasksTable = new JTable(upcomingTasksTableModel);
        JScrollPane upcomingScrollPane = new JScrollPane(upcomingTasksTable);
        upcomingScrollPane.setBorder(BorderFactory.createTitledBorder("5 Deadline Terdekat"));

        JSplitPane tablesSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, lateScrollPane, upcomingScrollPane);
        tablesSplitPane.setResizeWeight(0.5);
        tablesSplitPane.setPreferredSize(new Dimension(800, 220));
        return tablesSplitPane;
    }

    // Method mengosongkan tampilan dashboard saat belum ada event aktif.
    @Override
    protected void resetDisplay() {
        totalProgressBar.setValue(0);
        totalProgressBar.setString("0%");
        totalSummaryLabel.setText("Belum ada event.");

        divisionListPanel.removeAll();
        divisionListPanel.revalidate();
        divisionListPanel.repaint();

        lateTasksTableModel.setRowCount(0);
        upcomingTasksTableModel.setRowCount(0);
    }

    // Method memperbarui seluruh statistik dan tabel dashboard dari event aktif.
    @Override
    protected void refreshContent(Event event) {
        refreshSummary(event);
        refreshDivisionList(event);
        populateTaskTable(lateTasksTableModel, event.getLateTasks());
        populateTaskTable(upcomingTasksTableModel, event.getUpcomingTasks());
    }

    // Method memperbarui progress bar total dan teks ringkasan status.
    private void refreshSummary(Event event) {
        int totalTasks = event.getTotalTasks();
        int totalDone = event.getTotalDone();
        int progress = event.getProgress();
        Map<String, Integer> statusMap = event.getStatusSummary();

        totalProgressBar.setValue(progress);
        totalProgressBar.setString(progress + "%");
        totalSummaryLabel.setText(
                totalDone + " dari " + totalTasks + " tugas selesai (" + progress + "%)"
                + " | Belum: " + statusMap.get("Belum")
                + ", Proses: " + statusMap.get("Proses")
                + ", Terlambat: " + statusMap.get("Terlambat")
                + " | Divisi Tertinggi: " + event.getHighestDivisionProgress() + "%"
                + ", Terendah: " + event.getLowestDivisionProgress() + "%");
    }

    // Method mengisi ulang daftar baris progres setiap divisi.
    private void refreshDivisionList(Event event) {
        divisionListPanel.removeAll();
        if (event.getDivisionCount() == 0) {
            JLabel emptyLabel = new JLabel("Belum ada divisi yang terdaftar.");
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            divisionListPanel.add(emptyLabel);
        } else {
            for (int i = 0; i < event.getDivisionCount(); i++) {
                Division division = event.getDivision(i);
                divisionListPanel.add(createDivisionRowPanel(division));
            }
        }
        divisionListPanel.revalidate();
        divisionListPanel.repaint();
    }

    // Method membuat satu baris visual berisi nama divisi, progress bar, dan jumlah selesai.
    private JPanel createDivisionRowPanel(Division division) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 5));
        rowPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel divisionNameLabel = new JLabel(division.getName());
        divisionNameLabel.setPreferredSize(new Dimension(160, 22));
        divisionNameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JProgressBar divisionProgressBar = new JProgressBar(0, 100);
        divisionProgressBar.setValue(division.getProgress());
        divisionProgressBar.setStringPainted(true);
        divisionProgressBar.setString(division.getProgress() + "%");
        divisionProgressBar.setPreferredSize(new Dimension(300, 20));

        JLabel divisionCountLabel = new JLabel(
                division.countDone() + "/" + division.getTaskCount()
                + " selesai (" + division.countLate() + " terlambat)");
        divisionCountLabel.setPreferredSize(new Dimension(160, 22));

        rowPanel.add(divisionNameLabel, BorderLayout.WEST);
        rowPanel.add(divisionProgressBar, BorderLayout.CENTER);
        rowPanel.add(divisionCountLabel, BorderLayout.EAST);
        return rowPanel;
    }

    // Method mengisi tabel tugas dashboard (terlambat maupun deadline terdekat).
    private void populateTaskTable(DefaultTableModel tableModel, List<Task> tasks) {
        tableModel.setRowCount(0);
        for (Task task : tasks) {
            Object[] row = new Object[] {
                task.getTitle(),
                task.getDivisionName(),
                task.getPicText(),
                TextUtil.formatDate(task.getDeadline())
            };
            tableModel.addRow(row);
        }
    }
}