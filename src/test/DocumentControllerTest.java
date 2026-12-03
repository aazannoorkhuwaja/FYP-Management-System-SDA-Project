package test;

import controller.DocumentController;
import model.Database;
import model.Document;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * FR-13: document upload with stored copies and version history.
 */
public class DocumentControllerTest {
    private static final String GROUP = "G01";

    public static void main(String[] args) throws IOException {
        Database.getInstance().seedDemoData();
        testRejectsMissingFile();
        testRejectsUnsupportedType();
        testUploadStoresCopyAndVersions();
        System.out.println("--- All DocumentController Tests Finished ---");
    }

    static void testRejectsMissingFile() {
        System.out.println("Running testRejectsMissingFile...");
        String result = new DocumentController().uploadDocument(GROUP, "Ghost", "Missing", "does/not/exist.pdf");
        check(result.startsWith("Error: File not found"), "Missing file rejected.", result);
    }

    static void testRejectsUnsupportedType() {
        System.out.println("Running testRejectsUnsupportedType...");
        String result = new DocumentController().uploadDocument(GROUP, "Script", "Bad type", "run.exe");
        check(result.startsWith("Error: Unsupported file type"), "Unsupported type rejected.", result);
    }

    static void testUploadStoresCopyAndVersions() throws IOException {
        System.out.println("Running testUploadStoresCopyAndVersions...");
        File src = File.createTempFile("srs", ".txt");
        src.deleteOnExit();
        write(src, "first draft");

        DocumentController dc = new DocumentController();
        String name = "SRS Test " + System.currentTimeMillis();
        check("Success".equals(dc.uploadDocument(GROUP, name, "Draft", src.getPath())), "First upload accepted.", "");

        write(src, "second draft");
        check("Success".equals(dc.uploadDocument(GROUP, name, "Revised", src.getPath())), "Second upload accepted.", "");

        Document latest = null;
        for (Document d : dc.getLatestDocumentsForGroup(GROUP)) {
            if (d.getFileName().equals(name)) latest = d;
        }
        check(latest != null && latest.getVersion() == 2, "Listing shows only the newest version (v2).",
                latest == null ? "not listed" : "v" + latest.getVersion());

        List<Document> history = dc.getVersionHistory(latest.getDocumentId());
        check(history.size() == 2, "History keeps both versions.", history.size() + " versions");

        File v1 = new File(history.get(0).getFilePath());
        File v2 = new File(history.get(1).getFilePath());
        check(v1.isFile() && v2.isFile() && !v1.equals(v2), "Each version is stored as its own copy.",
                v1 + " / " + v2);
        check(v1.getPath().startsWith(new File(DocumentController.STORAGE_DIR).getPath()),
                "Copies live in the data/documents folder.", v1.getPath());
        check(v1.length() == "first draft".length() && v2.length() == "second draft".length(),
                "Stored copies keep the content of each version.", v1.length() + "/" + v2.length());
        check(history.get(0).getUploadDate() != null, "Upload date recorded.", "null date");
    }

    private static void write(File f, String text) throws IOException {
        try (FileWriter w = new FileWriter(f)) {
            w.write(text);
        }
    }

    private static void check(boolean ok, String pass, String detail) {
        if (ok) {
            System.out.println("PASS: " + pass);
        } else {
            System.out.println("FAIL: " + pass + " (" + detail + ")");
            System.exit(1);
        }
    }
}
