package eventtracker.gui;

import eventtracker.exception.DataNotFoundException;
import eventtracker.exception.InvalidDataException;
import eventtracker.io.TextUtil;
import eventtracker.model.DivisionHead;
import eventtracker.model.Event;
import eventtracker.model.Meeting;
import eventtracker.model.Member;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

// Panel untuk mencatat, melihat detail, dan menghapus notulensi rapat event.
public class MeetingPanel extends RefreshablePanel {
    private static final String DEFAULT_DIVISION_ITEM = "Semua";
    private static final int FORM_LABEL_WIDTH = 150;
    private static final String[] MEETING_COLUMNS = new String[] {
            "No", "Tanggal", "Divisi", "Cuplikan Isi"
    };
    private static final int[] MEETING_COLUMN_WIDTHS = new int[] {
            40, 100, 120, 450
    };

    private JTable meetingTable;
    private DefaultTableModel meetingTableModel;

    private JTextField dateTextField;
    private JComboBox<String> divisionComboBox;
    private JTextArea contentTextArea;
    private JTextArea decisionTextArea;

    private JButton clearFormButton;
    private JButton addMeetingButton;
    private JButton deleteMeetingButton;

    // Constructor inisialisasi panel notulensi rapat.
    public MeetingPanel(MainFrame frame) {
        super(frame);
        initComponents();
    }

    // Method menyusun tata letak vertikal antara tabel notulensi dan form input.
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                createMeetingTableSection(),
                createMeetingFormSection());
        splitPane.setResizeWeight(0.55);
        Theme.styleSplitPane(splitPane);

        add(splitPane, BorderLayout.CENTER);
    }

    // Method membangun bagian tabel daftar notulensi rapat.
    private JPanel createMeetingTableSection() {
        meetingTableModel = createReadOnlyTableModel(MEETING_COLUMNS);
        meetingTable = new JTable(meetingTableModel);
        meetingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(meetingTable);
        configureTableColumnWidths(meetingTable, MEETING_COLUMN_WIDTHS);

        meetingTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                onTableRowSelected();
            }
        });

        JScrollPane tableScrollPane = new JScrollPane(meetingTable);
        Theme.styleBorderlessScrollPane(tableScrollPane);
        RoundedCardPanel tableCard = new RoundedCardPanel("Daftar Notulensi Rapat");
        tableCard.add(tableScrollPane, BorderLayout.CENTER);
        return tableCard;
    }

    // Method membangun bagian form detail dan tambah notulensi rapat.
    private JPanel createMeetingFormSection() {
        RoundedCardPanel formCard = new RoundedCardPanel("Detail / Tambah Notulensi");
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        dateTextField = new JTextField(TextUtil.formatDate(LocalDate.now()), 15);
        Theme.styleTextField(dateTextField);
        divisionComboBox = new JComboBox<>(new String[] { DEFAULT_DIVISION_ITEM });
        Theme.styleComboBox(divisionComboBox);

        contentTextArea = new JTextArea(3, 30);
        contentTextArea.setLineWrap(true);
        contentTextArea.setWrapStyleWord(true);
        Theme.styleTextArea(contentTextArea);

        decisionTextArea = new JTextArea(2, 30);
        decisionTextArea.setLineWrap(true);
        decisionTextArea.setWrapStyleWord(true);
        Theme.styleTextArea(decisionTextArea);

        JScrollPane contentScroll = new JScrollPane(contentTextArea);
        Theme.styleScrollPane(contentScroll);
        JScrollPane decisionScroll = new JScrollPane(decisionTextArea);
        Theme.styleScrollPane(decisionScroll);

        formPanel.add(createFormRow("Tanggal (dd-MM-yyyy):", dateTextField, FORM_LABEL_WIDTH));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(createFormRow("Divisi:", divisionComboBox, FORM_LABEL_WIDTH));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(createFormRow("Isi Rapat:", contentScroll, FORM_LABEL_WIDTH));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(createFormRow("Keputusan:", decisionScroll, FORM_LABEL_WIDTH));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(createMeetingButtonPanel());

        JScrollPane formScrollPane = new JScrollPane(formPanel);
        formScrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Theme.styleBorderlessScrollPane(formScrollPane);

        formCard.add(formScrollPane, BorderLayout.CENTER);
        return formCard;
    }

    // Method membangun panel tombol aksi form notulensi.
    private JPanel createMeetingButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        buttonPanel.setOpaque(false);
        clearFormButton = Theme.createSecondaryButton("Form Baru");
        addMeetingButton = Theme.createPrimaryButton("Tambah Notulensi");
        deleteMeetingButton = Theme.createDangerButton("Hapus Notulensi");

        clearFormButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
                meetingTable.clearSelection();
            }
        });

        addMeetingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAddMeeting();
            }
        });

        deleteMeetingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDeleteMeeting();
            }
        });

        buttonPanel.add(clearFormButton);
        buttonPanel.add(addMeetingButton);
        buttonPanel.add(deleteMeetingButton);
        return buttonPanel;
    }

    // Method mengosongkan tampilan saat belum ada event aktif.
    @Override
    protected void resetDisplay() {
        populateDivisionComboBox(divisionComboBox, DEFAULT_DIVISION_ITEM, null);
        meetingTableModel.setRowCount(0);
    }

    // Method memperbarui dropdown divisi dan tabel notulensi dari event aktif.
    @Override
    protected void refreshContent(Event event) {
        populateDivisionComboBox(divisionComboBox, DEFAULT_DIVISION_ITEM, event);
        refreshMeetingTable(event);
    }

    // Method mengisi ulang baris tabel notulensi rapat.
    private void refreshMeetingTable(Event event) {
        meetingTableModel.setRowCount(0);
        for (int i = 0; i < event.getMeetingCount(); i++) {
            Meeting meeting = event.getMeeting(i);
            Object[] row = new Object[] {
                    (i + 1),
                    TextUtil.formatDate(meeting.getDate()),
                    meeting.getDivisionName(),
                    formatContentSnippet(meeting.getContent())
            };
            meetingTableModel.addRow(row);
        }
    }

    // Method memotong cuplikan isi rapat agar tetap ringkas di dalam tabel.
    private String formatContentSnippet(String content) {
        if (content.length() > 60) {
            return content.substring(0, 57) + "...";
        }
        return content;
    }

    // Method menampilkan detail notulensi ke form saat baris tabel dipilih.
    private void onTableRowSelected() {
        int selectedRow = meetingTable.getSelectedRow();
        Event event = frame.getEvent();
        if (event != null && selectedRow >= 0 && selectedRow < event.getMeetingCount()) {
            Meeting meeting = event.getMeeting(selectedRow);
            dateTextField.setText(TextUtil.formatDate(meeting.getDate()));
            divisionComboBox.setSelectedItem(meeting.getDivisionName());
            contentTextArea.setText(meeting.getContent());
            decisionTextArea.setText(meeting.getDecision());
        }
        updateButtonStates();
    }

    // Method mereset isian form notulensi ke kondisi awal.
    private void clearForm() {
        dateTextField.setText(TextUtil.formatDate(LocalDate.now()));
        if (divisionComboBox.getItemCount() > 0) {
            divisionComboBox.setSelectedIndex(0);
        }
        contentTextArea.setText("");
        decisionTextArea.setText("");
        updateButtonStates();
    }

    // Method memperbarui status aktif/nonaktif tombol sesuai hak akses pengguna.
    @Override
    protected void updateButtonStates() {
        Member user = frame.getCurrentUser();
        Event event = frame.getEvent();

        if (event == null) {
            addMeetingButton.setEnabled(false);
            deleteMeetingButton.setEnabled(false);
            return;
        }

        // Tamu, koordinator, dan ketua divisi boleh menambahkan notulensi.
        boolean canAdd = (user == null || user.canManageEvent() || user instanceof DivisionHead);
        addMeetingButton.setEnabled(canAdd);

        int selectedRow = meetingTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= event.getMeetingCount()) {
            deleteMeetingButton.setEnabled(false);
        } else {
            Meeting selectedMeeting = event.getMeeting(selectedRow);
            boolean canDelete = (user == null || user.canManageEvent()
                    || selectedMeeting.getDivisionName().equalsIgnoreCase(user.getDivisionName()));
            deleteMeetingButton.setEnabled(canDelete);
        }
    }

    // Method menangani aksi penambahan notulensi rapat baru.
    private void onAddMeeting() {
        Event event = frame.getEvent();
        if (event == null) {
            return;
        }

        String divisionName = (String) divisionComboBox.getSelectedItem();
        if (divisionName == null) {
            divisionName = DEFAULT_DIVISION_ITEM;
        }

        Member user = frame.getCurrentUser();
        if (user != null && !user.canManageEvent() && !divisionName.equalsIgnoreCase(user.getDivisionName())) {
            frame.showError(
                    "Anda hanya dapat menambahkan notulensi untuk divisi Anda (" + user.getDivisionName() + ").");
            return;
        }

        LocalDate meetingDate;
        try {
            meetingDate = TextUtil.parseDate(dateTextField.getText().trim());
        } catch (InvalidDataException ex) {
            frame.showError(ex.getMessage());
            return;
        }

        String content = contentTextArea.getText().trim();
        if (content.isEmpty()) {
            frame.showError("Isi notulensi rapat tidak boleh kosong.");
            return;
        }

        String decision = decisionTextArea.getText().trim();
        try {
            Meeting meeting = new Meeting(meetingDate, divisionName, content, decision);
            event.addMeeting(meeting);
            clearForm();
            frame.dataChanged();
        } catch (InvalidDataException ex) {
            frame.showError(ex.getMessage());
        }
    }

    // Method menangani aksi penghapusan notulensi rapat terpilih.
    private void onDeleteMeeting() {
        Event event = frame.getEvent();
        if (event == null) {
            return;
        }

        int selectedRow = meetingTable.getSelectedRow();
        if (selectedRow < 0) {
            frame.showError("Pilih baris dulu.");
            return;
        }

        Meeting meeting = event.getMeeting(selectedRow);
        Member user = frame.getCurrentUser();
        if (user != null && !user.canManageEvent()
                && !meeting.getDivisionName().equalsIgnoreCase(user.getDivisionName())) {
            frame.showError("Anda tidak memiliki hak akses untuk menghapus notulensi divisi ini.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame,
                "Apakah Anda yakin ingin menghapus notulensi rapat tanggal " + TextUtil.formatDate(meeting.getDate())
                        + "?",
                "Konfirmasi Hapus Notulensi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                event.removeMeeting(meeting);
                clearForm();
                frame.dataChanged();
            } catch (DataNotFoundException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }
}