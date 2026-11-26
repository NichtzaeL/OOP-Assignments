package ui;

import dao.StudentDAO;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final StudentDAO dao = new StudentDAO();
    private final JTextField txtNim = new JTextField(12);
    private final JTextField txtName = new JTextField(16);
    private final JButton btnSave = new JButton("Save");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "NIM", "Name"}, 0);
    private final JTable table = new JTable(model);

    public MainFrame() {
        setTitle("Student CRUD - Thread and Database");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("NIM"));
        form.add(txtNim);
        form.add(new JLabel("Name"));
        form.add(txtName);
        form.add(btnSave);
        form.add(btnUpdate);
        form.add(btnDelete);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtNim.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
            }
        });

        btnSave.addActionListener(e -> save());
        btnUpdate.addActionListener(e -> update());
        btnDelete.addActionListener(e -> delete());

        loadData();
    }

    private void setBusy(boolean busy, String text) {
        btnSave.setEnabled(!busy);
        btnUpdate.setEnabled(!busy);
        btnDelete.setEnabled(!busy);
        lblStatus.setText(text);
    }

    private void run(String busyText, DbTask task) {
        setBusy(true, busyText);
        new Thread(() -> {
            String result;
            try {
                task.run();
                result = "Done";
            } catch (Exception ex) {
                result = "Error " + ex.getMessage();
            }
            String msg = result;
            SwingUtilities.invokeLater(() -> {
                setBusy(false, msg);
                loadData();
            });
        }).start();
    }

    private void save() {
        Student s = new Student(0, txtNim.getText().trim(), txtName.getText().trim());
        run("Saving...", () -> dao.insert(s));
    }

    private void update() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        Student s = new Student(id, txtNim.getText().trim(), txtName.getText().trim());
        run("Updating...", () -> dao.update(s));
    }

    private void delete() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        run("Deleting...", () -> dao.delete(id));
    }

    private void loadData() {
        new Thread(() -> {
            try {
                List<Student> list = dao.findAll();
                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    for (Student s : list) {
                        model.addRow(new Object[]{s.getId(), s.getNim(), s.getName()});
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> lblStatus.setText("Error " + ex.getMessage()));
            }
        }).start();
    }

    @FunctionalInterface
    private interface DbTask {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}