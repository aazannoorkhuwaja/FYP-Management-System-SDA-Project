package controller;

import model.Database;
import model.Document;
import model.Notification;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DocumentController {
    /** Uploaded files are copied here so they survive the original being moved or deleted. */
    public static final String STORAGE_DIR = "data/documents";
    public static final long MAX_FILE_BYTES = 50L * 1024 * 1024;

    private Database db;

    public DocumentController() {
        this.db = Database.getInstance();
    }

    public String uploadDocument(String groupId, String fileName, String description, String filePath) {
        if (groupId == null || groupId.trim().isEmpty()) {
            return "Error: Group ID is required.";
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            return "Error: File name is required.";
        }
        if (description == null || description.trim().isEmpty()) {
            return "Error: Description is required.";
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            return "Error: File path is required.";
        }

        String lower = filePath.toLowerCase();
        if (!(lower.endsWith(".pdf") || lower.endsWith(".docx") || lower.endsWith(".pptx") || lower.endsWith(".zip") || lower.endsWith(".txt"))) {
            return "Error: Unsupported file type. Accepted types: pdf, docx, pptx, zip, txt.";
        }

        model.ProjectGroup group = db.findGroupById(groupId);
        if (group == null) {
            return "Error: Group not found.";
        }

        File source = new File(filePath.trim());
        if (!source.isFile()) {
            return "Error: File not found: " + filePath.trim();
        }
        if (source.length() > MAX_FILE_BYTES) {
            return "Error: File is larger than 50 MB.";
        }

        String normalizedId = groupId + "-" + fileName.trim().replaceAll("\\s+", "_");
        int version = 1;
        for (Document existing : db.getDocuments()) {
            if (normalizedId.equals(existing.getDocumentId())) {
                version = Math.max(version, existing.getVersion() + 1);
            }
        }

        // FR-13: keep an immutable copy of every version inside the application's data folder.
        String ext = lower.substring(lower.lastIndexOf('.'));
        File groupDir = new File(STORAGE_DIR, groupId.replaceAll("[^A-Za-z0-9_-]", "_"));
        File stored = new File(groupDir, normalizedId.replaceAll("[^A-Za-z0-9_.-]", "_") + "_v" + version + ext);
        try {
            Files.createDirectories(groupDir.toPath());
            Files.copy(source.toPath(), stored.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return "Error: Could not store the file (" + e.getMessage() + ").";
        }
        filePath = stored.getPath();

        Document doc = new Document(normalizedId, groupId, fileName.trim(), description.trim(), filePath.trim());
        doc.setVersion(version);
        doc.upload();

        db.getDocuments().add(doc);

        if (group.getSupervisor() != null) {
            String notifId = "NOTIF-DOC-" + System.currentTimeMillis();
            Notification notif = new Notification(notifId, group.getSupervisor().getUserId(), "Document Upload", "New document uploaded for group " + groupId + ": " + fileName.trim());
            db.getNotifications().add(notif);
        }

        db.saveToFile();
        return "Success";
    }

    public List<Document> getDocumentsForGroup(String groupId) {
        return db.getDocumentsForGroup(groupId);
    }

    /**
     * FR-13: Returns ALL document versions for a group (no deduplication).
     * Use this for version history display.
     */
    public List<Document> getAllDocumentsForGroup(String groupId) {
        List<Document> result = new ArrayList<>();
        for (Document d : db.getDocuments()) {
            if (groupId != null && groupId.equals(d.getGroupId())) {
                result.add(d);
            }
        }
        return result;
    }

    /**
     * FR-13: One entry per document, showing only its newest version.
     */
    public List<Document> getLatestDocumentsForGroup(String groupId) {
        Map<String, Document> latest = new LinkedHashMap<>();
        for (Document d : getAllDocumentsForGroup(groupId)) {
            Document current = latest.get(d.getDocumentId());
            if (current == null || d.getVersion() > current.getVersion()) {
                latest.put(d.getDocumentId(), d);
            }
        }
        return new ArrayList<>(latest.values());
    }

    public List<Document> getVersionHistory(String documentId) {
        return db.getDocumentVersions(documentId);
    }
}
