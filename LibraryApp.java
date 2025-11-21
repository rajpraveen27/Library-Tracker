import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

public class LibraryApp extends JFrame {
    private final Library library;
    private JTable table;
    private DefaultTableModel tableModel;

    // Admin controls
    private JTextField nameField, authorField;

    // Student controls
    private JTextField bookIdField;

    public LibraryApp() {
        library = new Library();
        showRoleChoice(); // Show login options
    }

    // Entry point for Admin/Student
    private void showRoleChoice() {
        JFrame loginFrame = new JFrame("Library Role Selection");
        loginFrame.setSize(400, 150);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setLayout(new FlowLayout());

        JButton adminBtn = new JButton("Login as Admin");
        JButton studentBtn = new JButton("Login as Student");

        loginFrame.add(new JLabel("Choose your role:"));
        loginFrame.add(adminBtn);
        loginFrame.add(studentBtn);

        adminBtn.addActionListener(e -> {
            loginFrame.dispose();
            showAdminUI();
        });

        studentBtn.addActionListener(e -> {
            loginFrame.dispose();
            showStudentUI();
        });

        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setVisible(true);
    }

    private void showAdminUI() {
        setTitle("📚 Admin Panel - Java Library Tracker");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane adminTabs = new JTabbedPane();
        adminTabs.add("➕ Add Book", buildAdminAddPanel());
        adminTabs.add("📘 All Books", buildBookTablePanel("all"));
        adminTabs.add("✅ Available Books", buildBookTablePanel("available"));
        adminTabs.add("📕 Borrowed Books", buildBookTablePanel("borrowed"));

        add(adminTabs);
        setVisible(true);
    }

    private void showStudentUI() {
        setTitle("🎓 Student Panel");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel studentPanel = new JPanel(new BorderLayout());

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bookIdField = new JTextField(5);
        JButton borrowBtn = new JButton("📥 Borrow Book");
        JButton returnBtn = new JButton("📤 Return Book");
        JButton refreshBtn = new JButton("🔄 Refresh");

        controlPanel.add(new JLabel("Book ID:"));
        controlPanel.add(bookIdField);
        controlPanel.add(borrowBtn);
        controlPanel.add(returnBtn);
        controlPanel.add(refreshBtn);

        borrowBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(bookIdField.getText());
                if (library.borrowBook(id)) {
                    showMessage("✅ Book borrowed.");
                } else {
                    showMessage("❌ Book is not available.");
                }
                refreshTable("all");
            } catch (NumberFormatException ex) {
                showMessage("❗ Enter valid Book ID.");
            }
        });

        returnBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(bookIdField.getText());
                if (library.returnBook(id)) {
                    showMessage("✅ Book returned.");
                } else {
                    showMessage("❌ Cannot return.");
                }
                refreshTable("all");
            } catch (NumberFormatException ex) {
                showMessage("❗ Enter valid Book ID.");
            }
        });

        refreshBtn.addActionListener(e -> refreshTable("all"));

        studentPanel.add(controlPanel, BorderLayout.NORTH);
        studentPanel.add(buildBookTablePanel("all"), BorderLayout.CENTER);
        add(studentPanel);
        setVisible(true);
    }

    private JPanel buildAdminAddPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        nameField = new JTextField();
        authorField = new JTextField();
        JButton addButton = new JButton("Add Book");

        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Book"));
        formPanel.add(new JLabel("Book Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel());
        formPanel.add(addButton);

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String author = authorField.getText().trim();
            if (!name.isEmpty() && !author.isEmpty()) {
                library.addBook(name, author);
                showMessage("✅ Book added!");
                nameField.setText("");
                authorField.setText("");
                refreshTable("all");
            } else {
                showMessage("❗ Book name and author are required.");
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(buildBookTablePanel("all"), BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane buildBookTablePanel(String mode) {
        String[] cols = {"ID", "Name", "Author", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        refreshTable(mode);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Book List"));
        return scrollPane;
    }

    private void refreshTable(String mode) {
        tableModel.setRowCount(0);
        for (Book b : library.getAllBooks()) {
            boolean show = mode.equals("all") ||
                    (mode.equals("available") && !b.isBorrowed()) ||
                    (mode.equals("borrowed") && b.isBorrowed());

            if (show) {
                String status = b.isBorrowed() ? "❌ Borrowed" : "✅ Available";
                tableModel.addRow(new Object[]{
                        b.getId(), b.getBookName(), b.getAuthorName(), status
                });
            }
        }
    }

    private void showMessage(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryApp::new);
    }
}
