package view;

import controller.DocumentController;
import model.Document;
import model.ProjectGroup;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * FR-13: Group documents with version history.
 * Lists the newest version of each document and lets students upload new documents,
 * upload a new version of an existing one, open the stored copy, and view history.
 */
public class DocumentListFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd MMM yyyy, HH:mm");

    private final Student student;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Document> rows;

    public DocumentListFrame(Student student) {
        this.student = student;
        setTitle("Document Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        Theme.applyTheme(panel);

        JLabel head = new JLabel("Project Documents");
        head.setFont(Theme.HEADING_FONT);
        head.setForeground(Theme.TEXT);
        panel.add(head, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[] { "Document", "Version", "Uploaded", "Description" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setMinWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(table);
        Theme.styleScrollPane(scroll);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.setPreferredSize(new Dimension(700, 280));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);

        JButton refreshBtn = Theme.createOutlineButton("Refresh");
        refreshBtn.addActionListener(e -> loadDocuments());
        bottom.add(refreshBtn);

        JButton historyBtn = Theme.createOutlineButton("Version History");
        historyBtn.addActionListener(e -> viewVersions());
        bottom.add(historyBtn);

        JButton openBtn = Theme.createOutlineButton("Open");
        openBtn.addActionListener(e -> openSelected());
        bottom.add(openBtn);

        JButton newVersionBtn = Theme.createOutlineButton("Upload New Version");
        newVersionBtn.addActionListener(e -> {
            Document selected = selectedDocument();
            if (selected != null) {
                showUpload(selected.getFileName());
            }
        });
        bottom.add(newVersionBtn);

        JButton uploadBtn = Theme.createPrimaryButton("Upload Document");
        uploadBtn.addActionListener(e -> showUpload(null));
        bottom.add(uploadBtn);

        panel.add(bottom, BorderLayout.SOUTH);

        add(panel);
        loadDocuments();
        pack();
        setMinimumSize(new Dimension(640, 420));
        setLocationRelativeTo(null);
    }

    private void loadDocuments() {
        tableModel.setRowCount(0);
        rows = null;
        ProjectGroup group = student.getGroup();
        if (group == null) {
            tableModel.addRow(new Object[] { "Join or create a group to upload documents.", "", "", "" });
            return;
        }
        rows = new DocumentController().getLatestDocumentsForGroup(group.getGroupId());
        if (rows.isEmpty()) {
            tableModel.addRow(new Object[] { "No documents uploaded yet.", "", "", "" });
            rows = null;
            return;
        }
        for (Document doc : rows) {
            tableModel.addRow(new Object[] { doc.getFileName(), "v" + doc.getVersion(),
                    formatDate(doc), doc.getDescription() });
        }
    }

    private static String formatDate(Document doc) {
        return doc.getUploadDate() == null ? "—" : DATE_FMT.format(doc.getUploadDate());
    }

    private Document selectedDocument() {
        int row = table.getSelectedRow();
        if (rows == null || row < 0 || row >= rows.size()) {
            JOptionPane.showMessageDialog(this, "Select a document first.", "No document selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return rows.get(row);
    }

    private void showUpload(String presetName) {
        if (student.getGroup() == null) {
            JOptionPane.showMessageDialog(this, "Join or create a group before uploading documents.",
                    "No group", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        DocumentUploadFrame upload = new DocumentUploadFrame(student, presetName);
        upload.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                loadDocuments();
            }
        });
        upload.setVisible(true);
    }

    private void openSelected() {
        Document doc = selectedDocument();
        if (doc != null) {
            openFile(this, doc);
        }
    }

    static void openFile(Component parent, Document doc) {
        File file = new File(doc.getFilePath());
        if (!file.isFile()) {
            JOptionPane.showMessageDialog(parent, "The stored file is not available:\n" + file.getPath(),
                    "File missing", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            } else {
                JOptionPane.showMessageDialog(parent, "Stored at:\n" + file.getAbsolutePath(), doc.getFileName(),
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Could not open the file: " + ex.getMessage(), "Open failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewVersions() {
        Document selected = selectedDocument();
        if (selected == null) {
            return;
        }
        List<Document> versions = new DocumentController().getVersionHistory(selected.getDocumentId());
        StringBuilder history = new StringBuilder("Version history for " + selected.getFileName() + "\n\n");
        for (Document d : versions) {
            history.append(String.format("v%d  —  %s%n  %s%n  %s%n%n", d.getVersion(), formatDate(d),
                    d.getDescription(), d.getFilePath()));
        }

        JTextArea area = new JTextArea(history.toString());
        Theme.styleTextArea(area);
        area.setFont(Theme.MONO_FONT);
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(520, 300));
        Theme.styleScrollPane(scroll);

        JOptionPane.showMessageDialog(this, scroll,
                selected.getFileName() + " (" + versions.size() + " version" + (versions.size() == 1 ? "" : "s") + ")",
                JOptionPane.PLAIN_MESSAGE);
    }
}
