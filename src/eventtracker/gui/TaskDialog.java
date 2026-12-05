package eventtracker.gui;

import eventtracker.exception.DataNotFoundException;
import eventtracker.exception.InvalidDataException;
import eventtracker.io.TextUtil;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Priority;
import eventtracker.model.Status;
import eventtracker.model.Task;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Dialog form untuk menambah tugas baru atau mengubah tugas yang sudah ada.
public class TaskDialog extends JDialog {
    private static final int FORM_LABEL_WIDTH = 150;

    private Event event;
    private Task taskToEdit;
    private boolean confirmed;

    private JTextField titleTextField;
    private JComboBox<String> divisionComboBox;
    private JTextArea descriptionTextArea;
    private JTextField picTextField;
    private JCheckBox allPicsCheckBox;
    private JComboBox<String> priorityComboBox;
    private JTextField deadlineTextField;
    private JComboBox<String> statusComboBox;
    private JTextArea notesTextArea;
    private JTextField resultLinkTextField;
    private JCheckBox qualityControlCheckBox;

    // Constructor inisialisasi dialog tugas (mode tambah jika taskToEdit bernilai null).
    public TaskDialog(Frame parent, Event event, Task taskToEdit, String defaultDivision) {
        super(parent, (taskToEdit == null ? "Tambah Tugas" : "Ubah Tugas"), true);
        this.event = event;
        this.taskToEdit = taskToEdit;
        this.confirmed = false;

        initComponents(defaultDivision);
        pack();
        setLocationRelativeTo(parent);
    }

    // Method menyusun panel form dan tombol aksi dialog.
    private void initComponents(String defaultDivision) {
        getContentPane().setBackground(Theme.BG_CARD);
        setLayout(new BorderLayout(10, 10));
        add(createFormPanel(defaultDivision), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        if (taskToEdit != null) {
            populateFormForEdit();
        }
    }

    // Method membangun seluruh baris input form tugas.
    private JPanel createFormPanel(String defaultDivision) {
        JPanel formPanel = new JPanel();
        formPanel.setBackground(Theme.BG_CARD);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

        titleTextField = new JTextField(25);
        Theme.styleTextField(titleTextField);
        divisionComboBox = createDivisionComboBox(defaultDivision);
        descriptionTextArea = new JTextArea(3, 25);
        Theme.styleTextArea(descriptionTextArea);
        picTextField = new JTextField(25);
        Theme.styleTextField(picTextField);
        allPicsCheckBox = createAllPicsCheckBox();
        priorityComboBox = createPriorityComboBox();
        deadlineTextField = new JTextField(TextUtil.formatDate(LocalDate.now().plusDays(7)), 15);
        Theme.styleTextField(deadlineTextField);
        statusComboBox = createStatusComboBox();
        notesTextArea = new JTextArea(2, 25);
        Theme.styleTextArea(notesTextArea);
        resultLinkTextField = new JTextField(25);
        Theme.styleTextField(resultLinkTextField);
        qualityControlCheckBox = new JCheckBox("Quality Control (QC)");
        qualityControlCheckBox.setOpaque(false);
        qualityControlCheckBox.setFont(Theme.FONT_BODY);
        qualityControlCheckBox.setForeground(Theme.TEXT_PRIMARY);

        formPanel.add(createFormRow("Judul Tugas:", titleTextField));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Divisi:", divisionComboBox));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Deskripsi:", createScrollableTextArea(descriptionTextArea)));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("PIC (pisahkan koma):", picTextField));
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(createFormRow("", allPicsCheckBox));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Prioritas:", priorityComboBox));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Deadline (dd-MM-yyyy):", deadlineTextField));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Status:", statusComboBox));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Catatan:", createScrollableTextArea(notesTextArea)));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("Link Hasil:", resultLinkTextField));
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(createFormRow("", qualityControlCheckBox));

        return formPanel;
    }

    // Method membangun dropdown pilihan divisi dari event aktif.
    private JComboBox<String> createDivisionComboBox(String defaultDivision) {
        String[] divisionNames = new String[event.getDivisionCount()];
        for (int i = 0; i < event.getDivisionCount(); i++) {
            divisionNames[i] = event.getDivision(i).getName();
        }
        JComboBox<String> comboBox = new JComboBox<>(divisionNames);
        Theme.styleComboBox(comboBox);
        if (defaultDivision != null && !defaultDivision.isEmpty()) {
            comboBox.setSelectedItem(defaultDivision);
        }
        return comboBox;
    }

    // Method membangun checkbox opsi semua anggota divisi sebagai PIC.
    private JCheckBox createAllPicsCheckBox() {
        JCheckBox checkBox = new JCheckBox("Semua anggota divisi");
        checkBox.setOpaque(false);
        checkBox.setFont(Theme.FONT_BODY);
        checkBox.setForeground(Theme.TEXT_PRIMARY);
        checkBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                picTextField.setEnabled(!checkBox.isSelected());
            }
        });
        return checkBox;
    }

    // Method membangun dropdown pilihan prioritas tugas.
    private JComboBox<String> createPriorityComboBox() {
        JComboBox<String> comboBox = new JComboBox<>(new String[] {
            Priority.RENDAH.getLabel(),
            Priority.SEDANG.getLabel(),
            Priority.TINGGI.getLabel()
        });
        Theme.styleComboBox(comboBox);
        comboBox.setSelectedIndex(1); // Default SEDANG
        return comboBox;
    }

    // Method membangun dropdown pilihan status pengerjaan tugas.
    private JComboBox<String> createStatusComboBox() {
        JComboBox<String> comboBox = new JComboBox<>(new String[] {
            Status.BELUM.getLabel(),
            Status.PROSES.getLabel(),
            Status.SELESAI.getLabel()
        });
        Theme.styleComboBox(comboBox);
        return comboBox;
    }

    // Method membungkus text area dengan word wrap dan scroll pane.
    private JScrollPane createScrollableTextArea(JTextArea textArea) {
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        Theme.styleScrollPane(scrollPane);
        return scrollPane;
    }

    // Method membuat satu baris form label dan komponen input.
    private JPanel createFormRow(String labelText, JComponent field) {
        JPanel rowPanel = new JPanel(new BorderLayout(8, 0));
        rowPanel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY);
        label.setForeground(Theme.TEXT_SECONDARY);
        label.setPreferredSize(new Dimension(FORM_LABEL_WIDTH, 24));
        rowPanel.add(label, BorderLayout.WEST);
        rowPanel.add(field, BorderLayout.CENTER);
        return rowPanel;
    }

    // Method membangun panel tombol Simpan dan Batal.
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Theme.BG_CARD);
        JButton saveButton = Theme.createPrimaryButton("Simpan");
        JButton cancelButton = Theme.createSecondaryButton("Batal");

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSave();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        return buttonPanel;
    }

    // Method mengisi seluruh input form dengan data tugas saat mode ubah.
    private void populateFormForEdit() {
        titleTextField.setText(taskToEdit.getTitle());
        divisionComboBox.setSelectedItem(taskToEdit.getDivisionName());
        descriptionTextArea.setText(taskToEdit.getDescription());
        picTextField.setText(TextUtil.joinPicsWithComma(taskToEdit.getPics()));
        allPicsCheckBox.setSelected(taskToEdit.isAllPics());
        picTextField.setEnabled(!taskToEdit.isAllPics());

        selectPriority(taskToEdit.getPriority());
        deadlineTextField.setText(TextUtil.formatDate(taskToEdit.getDeadline()));
        selectStatus(taskToEdit.getStatus());

        notesTextArea.setText(taskToEdit.getNotes());
        resultLinkTextField.setText(taskToEdit.getResultLink());
        qualityControlCheckBox.setSelected(taskToEdit.isQualityChecked());
    }

    // Method memilih indeks dropdown prioritas sesuai enum Priority.
    private void selectPriority(Priority priority) {
        if (priority == Priority.RENDAH) {
            priorityComboBox.setSelectedIndex(0);
        } else if (priority == Priority.SEDANG) {
            priorityComboBox.setSelectedIndex(1);
        } else {
            priorityComboBox.setSelectedIndex(2);
        }
    }

    // Method memilih indeks dropdown status sesuai enum Status.
    private void selectStatus(Status status) {
        if (status == Status.BELUM) {
            statusComboBox.setSelectedIndex(0);
        } else if (status == Status.PROSES) {
            statusComboBox.setSelectedIndex(1);
        } else {
            statusComboBox.setSelectedIndex(2);
        }
    }

    // Method mengonversi pilihan dropdown menjadi enum Priority.
    private Priority getSelectedPriority() {
        int index = priorityComboBox.getSelectedIndex();
        if (index == 0) {
            return Priority.RENDAH;
        } else if (index == 1) {
            return Priority.SEDANG;
        }
        return Priority.TINGGI;
    }

    // Method mengonversi pilihan dropdown menjadi enum Status.
    private Status getSelectedStatus() {
        int index = statusComboBox.getSelectedIndex();
        if (index == 0) {
            return Status.BELUM;
        } else if (index == 1) {
            return Status.PROSES;
        }
        return Status.SELESAI;
    }

    // Method memvalidasi input dan menyimpan perubahan tugas.
    private void onSave() {
        String title = titleTextField.getText().trim();
        if (title.isEmpty()) {
            showValidationWarning("Judul tugas tidak boleh kosong.");
            return;
        }

        String divisionName = (String) divisionComboBox.getSelectedItem();
        if (divisionName == null || divisionName.isEmpty()) {
            showValidationWarning("Pilih divisi untuk tugas ini.");
            return;
        }

        boolean allPics = allPicsCheckBox.isSelected();
        Set<String> pics = TextUtil.splitPicsToSet(picTextField.getText());
        if (!allPics && pics.isEmpty()) {
            showValidationWarning("PIC tidak boleh kosong jika opsi Semua tidak dicentang.");
            return;
        }

        LocalDate deadline;
        try {
            deadline = TextUtil.parseDate(deadlineTextField.getText());
        } catch (InvalidDataException ex) {
            showValidationWarning(ex.getMessage());
            return;
        }

        Priority priority = getSelectedPriority();
        Status status = getSelectedStatus();

        try {
            if (taskToEdit == null) {
                createNewTask(title, divisionName, pics, allPics, priority, deadline, status);
            } else {
                updateExistingTask(title, divisionName, pics, allPics, priority, deadline, status);
            }
            confirmed = true;
            dispose();
        } catch (InvalidDataException ex) {
            showErrorDialog(ex.getMessage());
        } catch (DataNotFoundException ex) {
            showErrorDialog(ex.getMessage());
        }
    }

    // Method membuat objek tugas baru dan memasukkannya ke divisi tujuan.
    private void createNewTask(
            String title, String divisionName, Set<String> pics, boolean allPics,
            Priority priority, LocalDate deadline, Status status)
            throws InvalidDataException, DataNotFoundException {
        Division targetDivision = event.findDivision(divisionName);
        Task newTask = new Task(title, targetDivision.getName(), priority, deadline);
        applyOptionalTaskFields(newTask, pics, allPics, status);
        targetDivision.addTask(newTask);
    }

    // Method memperbarui data tugas yang sudah ada dan memindahkannya jika divisi berubah.
    private void updateExistingTask(
            String title, String divisionName, Set<String> pics, boolean allPics,
            Priority priority, LocalDate deadline, Status status)
            throws InvalidDataException, DataNotFoundException {
        String oldDivisionName = taskToEdit.getDivisionName();
        taskToEdit.setTitle(title);
        taskToEdit.setPriority(priority);
        taskToEdit.setDeadline(deadline);
        applyOptionalTaskFields(taskToEdit, pics, allPics, status);

        if (!oldDivisionName.equalsIgnoreCase(divisionName)) {
            Division oldDivision = event.findDivision(oldDivisionName);
            Division newDivision = event.findDivision(divisionName);
            oldDivision.removeTask(taskToEdit);
            newDivision.addTask(taskToEdit);
        }
    }

    // Method mengisi atribut tambahan tugas dari komponen form.
    private void applyOptionalTaskFields(Task task, Set<String> pics, boolean allPics, Status status) {
        task.setDescription(descriptionTextArea.getText().trim());
        task.setPics(pics);
        task.setAllPics(allPics);
        task.setStatus(status);
        task.setNotes(notesTextArea.getText().trim());
        task.setResultLink(resultLinkTextField.getText().trim());
        task.setQualityChecked(qualityControlCheckBox.isSelected());
    }

    // Method menampilkan dialog peringatan validasi input.
    private void showValidationWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    // Method menampilkan dialog kesalahan saat penyimpanan gagal.
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    // Method mengecek apakah pengguna menekan tombol Simpan.
    public boolean isConfirmed() {
        return confirmed;
    }
}