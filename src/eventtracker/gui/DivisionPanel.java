package eventtracker.gui;

import eventtracker.exception.DataNotFoundException;
import eventtracker.exception.InvalidDataException;
import eventtracker.model.Division;
import eventtracker.model.Event;
import eventtracker.model.Member;
import eventtracker.model.Position;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// Panel untuk mengelola daftar divisi dan daftar anggota panitia event.
public class DivisionPanel extends RefreshablePanel {
    private static final String[] DIVISION_COLUMNS = new String[] {
        "No", "Nama Divisi", "Ketua Divisi", "Jumlah Tugas", "Progres"
    };
    private static final int[] DIVISION_COLUMN_WIDTHS = new int[] {
        35, 120, 120, 90, 70
    };
    private static final String[] MEMBER_COLUMNS = new String[] {
        "No", "Nama", "Jabatan", "Divisi"
    };
    private static final int[] MEMBER_COLUMN_WIDTHS = new int[] {
        35, 130, 100, 110
    };

    private JTable divisionTable;
    private DefaultTableModel divisionTableModel;
    private JButton addDivisionButton;
    private JButton editDivisionButton;
    private JButton deleteDivisionButton;

    private JTable memberTable;
    private DefaultTableModel memberTableModel;
    private JButton addMemberButton;
    private JButton deleteMemberButton;

    // Constructor inisialisasi panel divisi dan anggota.
    public DivisionPanel(MainFrame frame) {
        super(frame);
        initComponents();
    }

    // Method menyusun tata letak panel kiri (divisi) dan kanan (anggota).
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                createDivisionSection(),
                createMemberSection());
        splitPane.setResizeWeight(0.5);
        Theme.styleSplitPane(splitPane);

        add(splitPane, BorderLayout.CENTER);
    }

    // Method membangun bagian daftar divisi beserta tombol aksinya.
    private JPanel createDivisionSection() {
        RoundedCardPanel divisionSectionPanel = new RoundedCardPanel("Daftar Divisi");

        divisionTableModel = createReadOnlyTableModel(DIVISION_COLUMNS);
        divisionTable = new JTable(divisionTableModel);
        divisionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(divisionTable);
        configureTableColumnWidths(divisionTable, DIVISION_COLUMN_WIDTHS);

        JScrollPane scrollPane = new JScrollPane(divisionTable);
        Theme.styleBorderlessScrollPane(scrollPane);
        divisionSectionPanel.add(scrollPane, BorderLayout.CENTER);
        divisionSectionPanel.add(createDivisionButtonPanel(), BorderLayout.SOUTH);
        return divisionSectionPanel;
    }

    // Method membangun panel tombol aksi untuk pengelolaan divisi.
    private JPanel createDivisionButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        buttonPanel.setOpaque(false);
        addDivisionButton = Theme.createPrimaryButton("Tambah Divisi");
        editDivisionButton = Theme.createSecondaryButton("Ubah Divisi");
        deleteDivisionButton = Theme.createDangerButton("Hapus Divisi");

        addDivisionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAddDivision();
            }
        });

        editDivisionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onEditDivision();
            }
        });

        deleteDivisionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDeleteDivision();
            }
        });

        buttonPanel.add(addDivisionButton);
        buttonPanel.add(editDivisionButton);
        buttonPanel.add(deleteDivisionButton);
        return buttonPanel;
    }

    // Method membangun bagian daftar anggota beserta tombol aksinya.
    private JPanel createMemberSection() {
        RoundedCardPanel memberSectionPanel = new RoundedCardPanel("Daftar Anggota");

        memberTableModel = createReadOnlyTableModel(MEMBER_COLUMNS);
        memberTable = new JTable(memberTableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(memberTable);
        configureTableColumnWidths(memberTable, MEMBER_COLUMN_WIDTHS);

        JScrollPane scrollPane = new JScrollPane(memberTable);
        Theme.styleBorderlessScrollPane(scrollPane);
        memberSectionPanel.add(scrollPane, BorderLayout.CENTER);
        memberSectionPanel.add(createMemberButtonPanel(), BorderLayout.SOUTH);
        return memberSectionPanel;
    }

    // Method membangun panel tombol aksi untuk pengelolaan anggota.
    private JPanel createMemberButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        buttonPanel.setOpaque(false);
        addMemberButton = Theme.createPrimaryButton("Tambah Anggota");
        deleteMemberButton = Theme.createDangerButton("Hapus Anggota");

        addMemberButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAddMember();
            }
        });

        deleteMemberButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDeleteMember();
            }
        });

        buttonPanel.add(addMemberButton);
        buttonPanel.add(deleteMemberButton);
        return buttonPanel;
    }

    // Method mengosongkan tabel divisi dan anggota saat belum ada event.
    @Override
    protected void resetDisplay() {
        divisionTableModel.setRowCount(0);
        memberTableModel.setRowCount(0);
    }

    // Method mengisi ulang tabel divisi dan tabel anggota dari event aktif.
    @Override
    protected void refreshContent(Event event) {
        refreshDivisionTable(event);
        refreshMemberTable(event);
    }

    // Method memperbarui isi tabel divisi.
    private void refreshDivisionTable(Event event) {
        divisionTableModel.setRowCount(0);
        for (int i = 0; i < event.getDivisionCount(); i++) {
            Division division = event.getDivision(i);
            Object[] row = new Object[] {
                (i + 1),
                division.getName(),
                division.getHeadName().isEmpty() ? "-" : division.getHeadName(),
                division.getTaskCount(),
                division.getProgress() + "%"
            };
            divisionTableModel.addRow(row);
        }
    }

    // Method memperbarui isi tabel anggota.
    private void refreshMemberTable(Event event) {
        memberTableModel.setRowCount(0);
        for (int i = 0; i < event.getMemberCount(); i++) {
            Member member = event.getMember(i);
            Object[] row = new Object[] {
                (i + 1),
                member.getName(),
                member.getPosition().getLabel(),
                member.getDivisionName().isEmpty() ? "-" : member.getDivisionName()
            };
            memberTableModel.addRow(row);
        }
    }

    // Method mengatur status tombol sesuai hak akses pengguna aktif.
    @Override
    protected void updateButtonStates() {
        boolean canManage = frame.getEvent() != null && frame.canManage();
        addDivisionButton.setEnabled(canManage);
        editDivisionButton.setEnabled(canManage);
        deleteDivisionButton.setEnabled(canManage);
        addMemberButton.setEnabled(canManage);
        deleteMemberButton.setEnabled(canManage);
    }

    // Method membangun form dialog tambah/ubah divisi.
    private JPanel createDivisionFormPanel(JTextField nameTextField, JTextField headTextField, String headLabel) {
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        formPanel.add(new JLabel("Nama Divisi:"));
        formPanel.add(nameTextField);
        formPanel.add(new JLabel(headLabel));
        formPanel.add(headTextField);
        return formPanel;
    }

    // Method menangani aksi tambah divisi baru.
    private void onAddDivision() {
        Event event = frame.getEvent();
        if (event == null || !frame.canManage()) {
            frame.showError("Anda tidak memiliki hak akses untuk mengelola divisi.");
            return;
        }

        JTextField nameTextField = new JTextField(15);
        JTextField headTextField = new JTextField(15);
        JPanel formPanel = createDivisionFormPanel(nameTextField, headTextField, "Ketua Divisi (opsional):");

        int result = JOptionPane.showConfirmDialog(
                frame, formPanel, "Tambah Divisi Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Division newDivision = new Division(nameTextField.getText().trim(), headTextField.getText().trim());
                event.addDivision(newDivision);
                frame.dataChanged();
            } catch (InvalidDataException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }

    // Method menangani aksi ubah data divisi terpilih.
    private void onEditDivision() {
        Event event = frame.getEvent();
        if (event == null || !frame.canManage()) {
            frame.showError("Anda tidak memiliki hak akses untuk mengelola divisi.");
            return;
        }

        int selectedRow = divisionTable.getSelectedRow();
        if (selectedRow < 0) {
            frame.showError("Pilih baris dulu.");
            return;
        }

        Division division = event.getDivision(selectedRow);
        String oldName = division.getName();

        JTextField nameTextField = new JTextField(division.getName(), 15);
        JTextField headTextField = new JTextField(division.getHeadName(), 15);
        JPanel formPanel = createDivisionFormPanel(nameTextField, headTextField, "Ketua Divisi:");

        int result = JOptionPane.showConfirmDialog(
                frame, formPanel, "Ubah Divisi",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameTextField.getText().trim();
            String newHead = headTextField.getText().trim();

            if (newName.isEmpty()) {
                frame.showError("Nama divisi tidak boleh kosong.");
                return;
            }
            if (!newName.equalsIgnoreCase(oldName) && isDuplicateDivisionName(event, newName)) {
                frame.showError("Divisi dengan nama \"" + newName + "\" sudah ada.");
                return;
            }

            try {
                division.setName(newName);
                division.setHeadName(newHead);
                updateMemberDivisionNames(event, oldName, newName);
                frame.dataChanged();
            } catch (InvalidDataException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }

    // Method mengecek apakah nama divisi baru sudah digunakan divisi lain.
    private boolean isDuplicateDivisionName(Event event, String candidateName) {
        for (int i = 0; i < event.getDivisionCount(); i++) {
            if (event.getDivision(i).getName().equalsIgnoreCase(candidateName)) {
                return true;
            }
        }
        return false;
    }

    // Method menyinkronkan nama divisi pada anggota saat nama divisi diubah.
    private void updateMemberDivisionNames(Event event, String oldName, String newName) {
        for (int i = 0; i < event.getMemberCount(); i++) {
            Member member = event.getMember(i);
            if (member.getDivisionName().equalsIgnoreCase(oldName)) {
                member.setDivisionName(newName);
            }
        }
    }

    // Method menangani aksi hapus divisi terpilih.
    private void onDeleteDivision() {
        Event event = frame.getEvent();
        if (event == null || !frame.canManage()) {
            frame.showError("Anda tidak memiliki hak akses untuk mengelola divisi.");
            return;
        }

        int selectedRow = divisionTable.getSelectedRow();
        if (selectedRow < 0) {
            frame.showError("Pilih baris dulu.");
            return;
        }

        Division division = event.getDivision(selectedRow);
        int choice = JOptionPane.showConfirmDialog(frame,
                "Menghapus divisi \"" + division.getName() + "\" akan menghapus seluruh tugas di dalamnya ("
                + division.getTaskCount() + " tugas).\nAnggota pada divisi ini akan dikosongkan divisinya.\nApakah Anda yakin ingin melanjutkan?",
                "Konfirmasi Hapus Divisi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                event.removeDivision(division);
                frame.dataChanged();
            } catch (DataNotFoundException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }

    // Method menangani aksi tambah anggota baru.
    private void onAddMember() {
        Event event = frame.getEvent();
        if (event == null || !frame.canManage()) {
            frame.showError("Anda tidak memiliki hak akses untuk mengelola anggota.");
            return;
        }

        Position[] positions = Position.values();
        JTextField nameTextField = new JTextField(15);
        final JComboBox<String> positionComboBox = new JComboBox<>(buildPositionLabels(positions));
        final JComboBox<String> divisionComboBox = new JComboBox<>(buildDivisionChoices(event));
        Theme.styleComboBox(positionComboBox);
        Theme.styleComboBox(divisionComboBox);

        // Jika jabatan koordinator dipilih, divisi dikunci ke "-".
        positionComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int idx = positionComboBox.getSelectedIndex();
                if (idx >= 0 && idx <= 3) {
                    divisionComboBox.setSelectedIndex(0);
                    divisionComboBox.setEnabled(false);
                } else {
                    divisionComboBox.setEnabled(true);
                }
            }
        });
        positionComboBox.setSelectedIndex(5); // Default ANGGOTA

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 6, 6));
        formPanel.add(new JLabel("Nama Anggota:"));
        formPanel.add(nameTextField);
        formPanel.add(new JLabel("Jabatan:"));
        formPanel.add(positionComboBox);
        formPanel.add(new JLabel("Divisi:"));
        formPanel.add(divisionComboBox);

        int result = JOptionPane.showConfirmDialog(
                frame, formPanel, "Tambah Anggota",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameTextField.getText().trim();
            Position selectedPosition = positions[positionComboBox.getSelectedIndex()];
            String selectedDivision = (String) divisionComboBox.getSelectedItem();
            if ("-".equals(selectedDivision)) {
                selectedDivision = "";
            }

            try {
                Member member = Member.create(name, selectedPosition, selectedDivision);
                event.addMember(member);
                frame.dataChanged();
            } catch (InvalidDataException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }

    // Method menyusun array label jabatan dari enum Position.
    private String[] buildPositionLabels(Position[] positions) {
        String[] labels = new String[positions.length];
        for (int i = 0; i < positions.length; i++) {
            labels[i] = positions[i].getLabel();
        }
        return labels;
    }

    // Method menyusun pilihan divisi untuk dialog tambah anggota.
    private String[] buildDivisionChoices(Event event) {
        String[] choices = new String[event.getDivisionCount() + 1];
        choices[0] = "-";
        for (int i = 0; i < event.getDivisionCount(); i++) {
            choices[i + 1] = event.getDivision(i).getName();
        }
        return choices;
    }

    // Method menangani aksi hapus anggota terpilih.
    private void onDeleteMember() {
        Event event = frame.getEvent();
        if (event == null || !frame.canManage()) {
            frame.showError("Anda tidak memiliki hak akses untuk mengelola anggota.");
            return;
        }

        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow < 0) {
            frame.showError("Pilih baris dulu.");
            return;
        }

        Member member = event.getMember(selectedRow);
        int choice = JOptionPane.showConfirmDialog(frame,
                "Apakah Anda yakin ingin menghapus anggota \"" + member.getName() + "\"?",
                "Konfirmasi Hapus Anggota",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                event.removeMember(member);
                frame.dataChanged();
            } catch (DataNotFoundException ex) {
                frame.showError(ex.getMessage());
            }
        }
    }
}