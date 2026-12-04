package eventtracker.gui;

import eventtracker.io.TextUtil;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Task;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// Panel Dashboard modern dengan KPI cards, progress bar, dan tabel tugas penting.
public class DashboardPanel extends RefreshablePanel {
    private static final String[] TASK_TABLE_COLUMNS = new String[] {
        "Judul Tugas", "Divisi", "PIC", "Deadline"
    };

    private JLabel kpiProgressValue;
    private JLabel kpiTotalValue;
    private JLabel kpiDoneValue;
    private JLabel kpiLateValue;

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
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(createKpiRow(), BorderLayout.NORTH);
        topSection.add(createProgressSection(), BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);
        add(createTaskTablesSection(), BorderLayout.CENTER);
    }

    // Method membangun baris 4 kartu KPI ringkasan event.
    private JPanel createKpiRow() {
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);

        kpiProgressValue = createKpiValueLabel("0%", Theme.PRIMARY);
        kpiTotalValue = createKpiValueLabel("0", Theme.TEXT_PRIMARY);
        kpiDoneValue = createKpiValueLabel("0", Theme.SUCCESS);
        kpiLateValue = createKpiValueLabel("0", Theme.DANGER);

        kpiGrid.add(createKpiCard("Progres Event", kpiProgressValue));
        kpiGrid.add(createKpiCard("Total Tugas", kpiTotalValue));
        kpiGrid.add(createKpiCard("Tugas Selesai", kpiDoneValue));
        kpiGrid.add(createKpiCard("Tugas Terlambat", kpiLateValue));
        return kpiGrid;
    }

    private JLabel createKpiValueLabel(String initialText, Color color) {
        JLabel label = new JLabel(initialText);
        label.setFont(Theme.FONT_KPI);
        label.setForeground(color);
        return label;
    }

    private RoundedCardPanel createKpiCard(String title, JLabel valueLabel) {
        RoundedCardPanel card = new RoundedCardPanel();
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_SMALL);
        titleLbl.setForeground(Theme.TEXT_SECONDARY);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.add(titleLbl);
        inner.add(Box.createVerticalStrut(4));
        inner.add(valueLabel);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    // Method membangun kartu progres keseluruhan dan daftar progres per divisi.
    private RoundedCardPanel createProgressSection() {
        totalSummaryLabel = new JLabel("0 dari 0 tugas selesai");
        totalSummaryLabel.setFont(Theme.FONT_SMALL);
        totalSummaryLabel.setForeground(Theme.TEXT_SECONDARY);

        RoundedCardPanel progressCard = new RoundedCardPanel("Progres Keseluruhan & Divisi", totalSummaryLabel);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        totalProgressBar = new JProgressBar(0, 100);
        totalProgressBar.setStringPainted(true);
        totalProgressBar.setPreferredSize(new Dimension(800, 22));
        Theme.styleProgressBar(totalProgressBar, Theme.PRIMARY);

        divisionListPanel = new JPanel();
        divisionListPanel.setLayout(new BoxLayout(divisionListPanel, BoxLayout.Y_AXIS));
        divisionListPanel.setBackground(Theme.BG_CARD);

        JScrollPane divisionScrollPane = new JScrollPane(divisionListPanel);
        Theme.styleBorderlessScrollPane(divisionScrollPane);
        divisionScrollPane.setPreferredSize(new Dimension(800, 130));

        content.add(totalProgressBar, BorderLayout.NORTH);
        content.add(divisionScrollPane, BorderLayout.CENTER);
        progressCard.add(content, BorderLayout.CENTER);
        return progressCard;
    }

    // Method membangun dua kartu tabel tugas terlambat dan 5 deadline terdekat.
    private JPanel createTaskTablesSection() {
        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        tablesGrid.setOpaque(false);

        lateTasksTableModel = createReadOnlyTableModel(TASK_TABLE_COLUMNS);
        lateTasksTable = new JTable(lateTasksTableModel);
        Theme.styleTable(lateTasksTable);
        JScrollPane lateScrollPane = new JScrollPane(lateTasksTable);
        Theme.styleBorderlessScrollPane(lateScrollPane);
        RoundedCardPanel lateCard = new RoundedCardPanel("Tugas Terlambat");
        lateCard.add(lateScrollPane, BorderLayout.CENTER);

        upcomingTasksTableModel = createReadOnlyTableModel(TASK_TABLE_COLUMNS);
        upcomingTasksTable = new JTable(upcomingTasksTableModel);
        Theme.styleTable(upcomingTasksTable);
        JScrollPane upcomingScrollPane = new JScrollPane(upcomingTasksTable);
        Theme.styleBorderlessScrollPane(upcomingScrollPane);
        RoundedCardPanel upcomingCard = new RoundedCardPanel("5 Deadline Terdekat");
        upcomingCard.add(upcomingScrollPane, BorderLayout.CENTER);

        tablesGrid.add(lateCard);
        tablesGrid.add(upcomingCard);
        return tablesGrid;
    }

    // Method mengosongkan tampilan dashboard saat belum ada event aktif.
    @Override
    protected void resetDisplay() {
        kpiProgressValue.setText("0%");
        kpiTotalValue.setText("0");
        kpiDoneValue.setText("0");
        kpiLateValue.setText("0");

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

    // Method memperbarui KPI cards, progress bar total, dan teks ringkasan status.
    private void refreshSummary(Event event) {
        int totalTasks = event.getTotalTasks();
        int totalDone = event.getTotalDone();
        int progress = event.getProgress();
        Map<String, Integer> statusMap = event.getStatusSummary();

        kpiProgressValue.setText(progress + "%");
        kpiTotalValue.setText(String.valueOf(totalTasks));
        kpiDoneValue.setText(String.valueOf(totalDone));
        kpiLateValue.setText(String.valueOf(statusMap.get("Terlambat")));

        totalProgressBar.setValue(progress);
        totalProgressBar.setString(progress + "%");
        totalSummaryLabel.setText(
                "Belum: " + statusMap.get("Belum")
                + "  |  Proses: " + statusMap.get("Proses")
                + "  |  Tertinggi: " + event.getHighestDivisionProgress() + "%"
                + "  |  Terendah: " + event.getLowestDivisionProgress() + "%");
    }

    // Method mengisi ulang daftar baris progres setiap divisi.
    private void refreshDivisionList(Event event) {
        divisionListPanel.removeAll();
        if (event.getDivisionCount() == 0) {
            JLabel emptyLabel = new JLabel("Belum ada divisi yang terdaftar.");
            emptyLabel.setFont(Theme.FONT_BODY);
            emptyLabel.setForeground(Theme.TEXT_SECONDARY);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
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
        JPanel rowPanel = new JPanel(new BorderLayout(12, 0));
        rowPanel.setOpaque(false);
        rowPanel.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));

        JLabel divisionNameLabel = new JLabel(division.getName());
        divisionNameLabel.setPreferredSize(new Dimension(150, 22));
        divisionNameLabel.setFont(Theme.FONT_BODY_BOLD);
        divisionNameLabel.setForeground(Theme.TEXT_PRIMARY);

        JProgressBar divisionProgressBar = new JProgressBar(0, 100);
        int divProgress = division.getProgress();
        divisionProgressBar.setValue(divProgress);
        divisionProgressBar.setStringPainted(true);
        divisionProgressBar.setString(divProgress + "%");
        divisionProgressBar.setPreferredSize(new Dimension(300, 18));
        Color barColor = divProgress >= 100 ? Theme.SUCCESS : (division.countLate() > 0 ? Theme.WARNING : Theme.PRIMARY);
        Theme.styleProgressBar(divisionProgressBar, barColor);

        JLabel divisionCountLabel = new JLabel(
                division.countDone() + "/" + division.getTaskCount()
                + " selesai (" + division.countLate() + " terlambat)");
        divisionCountLabel.setPreferredSize(new Dimension(170, 22));
        divisionCountLabel.setFont(Theme.FONT_SMALL);
        divisionCountLabel.setForeground(Theme.TEXT_SECONDARY);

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
