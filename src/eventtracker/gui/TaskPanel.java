package eventtracker.gui;

import eventtracker.exception.DataNotFoundException;
import eventtracker.io.TextUtil;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Member;
import eventtracker.model.Status;
import eventtracker.model.Task;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

// Panel untuk memfilter, mencari, dan mengelola daftar tugas seluruh divisi.
public class TaskPanel extends RefreshablePanel {
    private static final String ALL_DIVISIONS_ITEM = "Semua Divisi";
    private static final String ALL_STATUS_ITEM = "Semua Status";
    private static final String[] TASK_COLUMNS = new String[] {
            "No", "Judul", "Divisi", "PIC", "Prioritas", "Deadline", "Status", "QC"
    };
    private static final int[] TASK_COLUMN_WIDTHS = new int[] {
            40, 200, 100, 150, 80, 90, 80, 50
    };

    private JComboBox<String> divisionFilterComboBox;
    private JComboBox<String> statusFilterComboBox;
    private JTextField searchTextField;
    private JButton resetFilterButton;
    private boolean updatingFilterComboBox;

    private JTable taskTable;
    private DefaultTableModel taskTableModel;

    private JButton addTaskButton;
    private JButton editTaskButton;
    private JButton deleteTaskButton;
    private JButton markDoneButton;

    private List<Task> displayedTasks;

    // Constructor inisialisasi panel daftar tugas.
    public TaskPanel(MainFrame frame) {
        super(frame);
        displayedTasks = new ArrayList<>();
        updatingFilterComboBox = false;
        initComponents();
    }

    // Method menyusun tata letak panel filter, tabel tugas, dan tombol aksi.
    private void initComponents() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(createFilterPanel(), BorderLayout.NORTH);
        add(createTaskTableSection(), BorderLayout.CENTER);
        add(createActionButtonPanel(), BorderLayout.SOUTH);
    }

    // Method membangun panel filter divisi, status, dan pencarian teks.
    private JPanel createFilterPanel() {
        RoundedCardPanel filterCard = new RoundedCardPanel("Filter dan Pencarian");
        JPanel filterPanel = new JPanel();
        filterPanel.setOpaque(false);
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));

        JPanel primaryFilterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        primaryFilterRow.setOpaque(false);

        JPanel searchFilterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        searchFilterRow.setOpaque(false);

        divisionFilterComboBox = new JComboBox<>(new String[] { ALL_DIVISIONS_ITEM });
        Theme.styleComboBox(divisionFilterComboBox);
        divisionFilterComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!updatingFilterComboBox) {
                    applyFilter();
                }
            }
        });

        statusFilterComboBox = new JComboBox<>(new String[] {
                ALL_STATUS_ITEM, "Belum", "Proses", "Selesai", "Terlambat"
        });
        Theme.styleComboBox(statusFilterComboBox);
        statusFilterComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyFilter();
            }
        });

        searchTextField = new JTextField(16);
        Theme.styleTextField(searchTextField);
        searchTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });

        resetFilterButton = Theme.createSecondaryButton("Reset");
        resetFilterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetFilters();
            }
        });

        JLabel divLabel = new JLabel("Divisi:");
        divLabel.setFont(Theme.FONT_BODY);
        divLabel.setForeground(Theme.TEXT_SECONDARY);
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(Theme.FONT_BODY);
        statusLabel.setForeground(Theme.TEXT_SECONDARY);
        JLabel searchLabel = new JLabel("Cari:");
        searchLabel.setFont(Theme.FONT_BODY);
        searchLabel.setForeground(Theme.TEXT_SECONDARY);

        primaryFilterRow.add(divLabel);
        primaryFilterRow.add(divisionFilterComboBox);
        primaryFilterRow.add(statusLabel);
        primaryFilterRow.add(statusFilterComboBox);

        searchFilterRow.add(searchLabel);
        searchFilterRow.add(searchTextField);
        searchFilterRow.add(resetFilterButton);

        filterPanel.add(primaryFilterRow);
        filterPanel.add(Box.createVerticalStrut(4));
        filterPanel.add(searchFilterRow);
        filterCard.add(filterPanel, BorderLayout.CENTER);
        return filterCard;
    }

    // Method membangun tabel daftar tugas beserta scroll pane.
    private JPanel createTaskTableSection() {
        taskTableModel = createReadOnlyTableModel(TASK_COLUMNS);
        taskTable = new JTable(taskTableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(taskTable);
        configureTableColumnWidths(taskTable, TASK_COLUMN_WIDTHS);
        taskTable.getColumnModel().getColumn(4).setCellRenderer(Theme.createStatusBadgeRenderer());
        taskTable.getColumnModel().getColumn(6).setCellRenderer(Theme.createStatusBadgeRenderer());

        taskTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                updateButtonStates();
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);
        Theme.styleBorderlessScrollPane(scrollPane);

        RoundedCardPanel tableCard = new RoundedCardPanel("Daftar Tugas");
        tableCard.add(scrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    // Method membangun panel tombol aksi CRUD dan tandai selesai.
    private JPanel createActionButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        buttonPanel.setOpaque(false);
        addTaskButton = Theme.createPrimaryButton("Tambah Tugas");
        editTaskButton = Theme.createSecondaryButton("Ubah Tugas");
        deleteTaskButton = Theme.createDangerButton("Hapus Tugas");
        markDoneButton = Theme.createSuccessButton("Tandai Selesai");

        addTaskButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAddTask();
            }
        });

        editTaskButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onEditTask();
            }
        });

        deleteTaskButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDeleteTask();
            }
        });

        markDoneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onMarkTaskDone();
            }
        });

        buttonPanel.add(addTaskButton);
        buttonPanel.add(editTaskButton);
        buttonPanel.add(deleteTaskButton);
        buttonPanel.add(markDoneButton);
        return buttonPanel;
    }

    // Method mengosongkan daftar tugas saat belum ada event aktif.
    @Override
    protected void resetDisplay() {
        updatingFilterComboBox = true;
        populateDivisionComboBox(divisionFilterComboBox, ALL_DIVISIONS_ITEM, null);
        updatingFilterComboBox = false;
        taskTableModel.setRowCount(0);
        displayedTasks.clear();
    }

    // Method memperbarui dropdown filter divisi dan menampilkan tugas sesuai
    // filter.
    @Override
    protected void refreshContent(Event event) {
        updatingFilterComboBox = true;
        populateDivisionComboBox(divisionFilterComboBox, ALL_DIVISIONS_ITEM, event);
        updatingFilterComboBox = false;
        applyFilter();
    }

    // Method mereset semua pilihan filter dan kata kunci pencarian.
    private void resetFilters() {
        updatingFilterComboBox = true;
        divisionFilterComboBox.setSelectedIndex(0);
        statusFilterComboBox.setSelectedIndex(0);
        searchTextField.setText("");
        updatingFilterComboBox = false;
        applyFilter();
    }

    // Method menyaring tugas berdasarkan divisi, status, dan kata kunci pencarian.
    private void applyFilter() {
        Event event = frame.getEvent();
        taskTableModel.setRowCount(0);
        displayedTasks.clear();

        if (event == null) {
            updateButtonStates();
            return;
        }

        String selectedDivision = (String) divisionFilterComboBox.getSelectedItem();
        String selectedStatus = (String) statusFilterComboBox.getSelectedItem();
        String keyword = searchTextField.getText().trim().toLowerCase();

        for (int i = 0; i < event.getDivisionCount(); i++) {
            Division division = event.getDivision(i);
            if (!matchesDivisionFilter(division, selectedDivision)) {
                continue;
            }
            for (int j = 0; j < division.getTaskCount(); j++) {
                Task task = division.getTask(j);
                if (matchesStatusFilter(task, selectedStatus) && matchesKeywordFilter(task, keyword)) {
                    addTaskRow(task);
                }
            }
        }

        updateButtonStates();
    }

    // Method mengecek kecocokan divisi dengan filter dropdown.
    private boolean matchesDivisionFilter(Division division, String selectedDivision) {
        if (selectedDivision == null || selectedDivision.equals(ALL_DIVISIONS_ITEM)) {
            return true;
        }
        return division.getName().equalsIgnoreCase(selectedDivision);
    }

    // Method mengecek kecocokan status tugas dengan filter status.
    private boolean matchesStatusFilter(Task task, String selectedStatus) {
        if (selectedStatus == null || selectedStatus.equals(ALL_STATUS_ITEM)) {
            return true;
        }
        if (selectedStatus.equals("Terlambat")) {
            return task.isLate();
        } else if (selectedStatus.equals("Belum")) {
            return task.getStatus() == Status.BELUM && !task.isLate();
        } else if (selectedStatus.equals("Proses")) {
            return task.getStatus() == Status.PROSES && !task.isLate();
        } else if (selectedStatus.equals("Selesai")) {
            return task.getStatus() == Status.SELESAI;
        }
        return true;
    }

    // Method mengecek kecocokan judul atau PIC tugas dengan kata kunci pencarian.
    private boolean matchesKeywordFilter(Task task, String keyword) {
        if (keyword.isEmpty()) {
            return true;
        }
        boolean matchTitle = task.getTitle().toLowerCase().contains(keyword);
        boolean matchPic = task.getPicText().toLowerCase().contains(keyword);
        return matchTitle || matchPic;
    }

    // Method menambahkan satu baris tugas ke daftar tampil dan model tabel.
    private void addTaskRow(Task task) {
        displayedTasks.add(task);
        Object[] row = new Object[] {
                displayedTasks.size(),
                task.getTitle(),
                task.getDivisionName(),
                task.getPicText(),
                task.getPriority().getLabel(),
                TextUtil.formatDate(task.getDeadline()),
                task.getStatusLabel(),
                task.isQualityChecked() ? "Ya" : "Tidak"
        };
        taskTableModel.addRow(row);
    }

    // Method mengambil objek tugas sesuai baris tabel yang sedang dipilih.
    private Task getSelectedTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < displayedTasks.size()) {
            return displayedTasks.get(selectedRow);
        }
        return null;
    }

    // Method memperbarui status aktif/nonaktif tombol berdasarkan hak akses dan
    // baris terpilih.
    @Override
    protected void updateButtonStates() {
        Event event = frame.getEvent();
        Member user = frame.getCurrentUser();

        addTaskButton.setEnabled(canAddAnyTask(event, user));

        Task selectedTask = getSelectedTask();
        if (selectedTask == null) {
            editTaskButton.setEnabled(false);
            deleteTaskButton.setEnabled(false);
            markDoneButton.setEnabled(false);
        } else {
            boolean canEditTask = frame.canEdit(selectedTask.getDivisionName());
            editTaskButton.setEnabled(canEditTask);
            deleteTaskButton.setEnabled(canEditTask);
            markDoneButton.setEnabled(canEditTask);
        }
    }

    // Method mengecek apakah pengguna aktif boleh menambahkan tugas pada minimal
    // satu divisi.
    private boolean canAddAnyTask(Event event, Member user) {
        if (event == null || event.getDivisionCount() == 0) {
            return false;
        }
        if (user == null || user.canManageEvent()) {
            return true;
        }
        for (int i = 0; i < event.getDivisionCount(); i++) {
            if (user.canEdit(event.getDivision(i).getName())) {
                return true;
            }
        }
        return false;
    }

    // Method menangani aksi buka dialog tambah tugas baru.
    private void onAddTask() {
        Event event = frame.getEvent();
        if (event == null || event.getDivisionCount() == 0) {
            frame.showError("Belum ada divisi. Buat divisi terlebih dahulu di tab Divisi dan Anggota.");
            return;
        }

        String defaultDivision = "";
        Member user = frame.getCurrentUser();
        if (user != null && !user.canManageEvent()) {
            defaultDivision = user.getDivisionName();
        }

        TaskDialog dialog = new TaskDialog(frame, event, null, defaultDivision);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            frame.dataChanged();
        }
    }

    // Method menangani aksi buka dialog ubah tugas terpilih.
    private void onEditTask() {
        Task selectedTask = getSelectedTask();
        if (selectedTask == null) {
            frame.showError("Pilih baris dulu.");
            return;
        }
        if (!frame.canEdit(selectedTask.getDivisionName())) {
            frame.showError("Anda tidak memiliki hak akses untuk mengubah tugas di divisi ini.");
            return;
        }

        TaskDialog dialog = new TaskDialog(frame, frame.getEvent(), selectedTask, selectedTask.getDivisionName());
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            frame.dataChanged();
        }
    }

    // Method menangani aksi hapus tugas terpilih.
    private void onDeleteTask() {
        Task selectedTask = getSelectedTask();
        if (selectedTask == null) {
            frame.showError("Pilih baris dulu.");
            return;
        }
        if (!frame.canEdit(selectedTask.getDivisionName())) {
            frame.showError("Anda tidak memiliki hak akses untuk menghapus tugas di divisi ini.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame,
                "Apakah Anda yakin ingin menghapus tugas \"" + selectedTask.getTitle() + "\"?",
                "Konfirmasi Hapus Tugas",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                Division division = frame.getEvent().findDivision(selectedTask.getDivisionName());
                division.removeTask(selectedTask);
                frame.dataChanged();
            } catch (DataNotFoundException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }

    // Method menandai tugas terpilih sebagai selesai.
    private void onMarkTaskDone() {
        Task selectedTask = getSelectedTask();
        if (selectedTask == null) {
            frame.showError("Pilih baris dulu.");
            return;
        }
        if (!frame.canEdit(selectedTask.getDivisionName())) {
            frame.showError("Anda tidak memiliki hak akses untuk mengubah status tugas ini.");
            return;
        }

        selectedTask.setStatus(Status.SELESAI);
        frame.dataChanged();
    }
}