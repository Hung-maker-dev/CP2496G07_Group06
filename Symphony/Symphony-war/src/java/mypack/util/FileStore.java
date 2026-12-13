//-------------------------- MAIN ----------------------------//
//  Filename	:	FileStore.java
//  Purpose		:	Stores files uploaded from the user's computer under one folder (system property symphony.upload.dir) after validating type and size.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

/** Stores files uploaded from the user's computer under one folder (system property symphony.upload.dir) after validating type and size. */
public final class FileStore {
    public static final long MAX_BYTES = 10L * 1024 * 1024;
    public static final String ACCEPT = ".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx,.txt,.zip,.png,.jpg,.jpeg,.java,.sql";
    private static final Set<String> EXT = Set.of("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt", "zip", "png", "jpg", "jpeg", "java", "sql");
    private FileStore() { }

    public static Path dir() throws IOException {
        return Files.createDirectories(Paths.get(System.getProperty("symphony.upload.dir", System.getProperty("java.io.tmpdir") + "/symphony-uploads")));
    }

    /** Validates and saves the part; returns the stored name. Throws IllegalArgumentException with a user-friendly message. */
    public static String save(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null || part.getSubmittedFileName().isBlank()) throw new IllegalArgumentException("Vui lòng chọn tệp từ máy tính của bạn");
        if (part.getSize() > MAX_BYTES) throw new IllegalArgumentException("Tệp vượt quá dung lượng tối đa 10 MB");
        String name = Paths.get(part.getSubmittedFileName()).getFileName().toString().replaceAll("[^\\w.\\- ]", "_");
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
        if (!EXT.contains(ext)) throw new IllegalArgumentException("Định dạng tệp không được hỗ trợ (cho phép: " + ACCEPT + ")");
        String stored = UUID.randomUUID().toString().substring(0, 8) + "_" + name;
        try (InputStream in = part.getInputStream()) { Files.copy(in, dir().resolve(stored)); }
        return stored;
    }
    public static Path path(String stored) throws IOException {
        Path p = dir().resolve(stored).normalize();
        if (!p.startsWith(dir().normalize()) || !Files.isRegularFile(p)) return null;
        return p;
    }
    public static void delete(String stored) { try { Path p = path(stored); if (p != null) Files.deleteIfExists(p); } catch (IOException e) { /* ignore */ } }
    public static String displayName(String stored) { return stored == null ? "" : stored.substring(stored.indexOf('_') + 1); }
}
