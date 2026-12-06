import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * FileService provides safe, read-only access to files inside the dedicated
 * "shared_files" directory. Path traversal and access outside shared_files are blocked.
 */
public class FileService {

    private final Path sharedDirRealPath;

    public FileService() {
        this.sharedDirRealPath = resolveSharedDirectory();
    }

    private Path resolveSharedDirectory() {
        Path[] candidates = {
                Paths.get("shared_files"),
                Paths.get("ATLAS", "shared_files"),
                Paths.get("..", "shared_files")
        };

        for (Path candidate : candidates) {
            if (Files.isDirectory(candidate)) {
                try {
                    return candidate.toRealPath();
                } catch (IOException e) {
                    return candidate.toAbsolutePath().normalize();
                }
            }
        }

        // Fallback: create shared_files in current working directory if absent
        Path fallback = Paths.get("shared_files").toAbsolutePath().normalize();
        try {
            Files.createDirectories(fallback);
            return fallback.toRealPath();
        } catch (IOException e) {
            return fallback;
        }
    }

    public Path getSharedDirPath() {
        return sharedDirRealPath;
    }

    /**
     * Reads a file safely from the shared_files directory.
     *
     * @param requestedName the filename requested by the client
     * @return the file contents or a safe error message
     */
    public String readSharedFile(String requestedName) {
        if (requestedName == null || requestedName.trim().isEmpty()) {
            return "Error: Please specify a filename. Usage: FILE <filename>\n"
                    + "Available files: " + listAvailableFiles();
        }

        String filename = requestedName.trim();

        // Block path separators, parent-directory references, drive letters, and null bytes
        if (filename.contains("..")
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains(":")
                || filename.indexOf('\0') >= 0) {
            return "Access Denied: Invalid filename. Only direct filenames inside 'shared_files' are allowed.";
        }

        Path target = sharedDirRealPath.resolve(filename).normalize();

        // Ensure resolved parent is still strictly the shared_files directory
        if (target.getParent() == null || !target.getParent().equals(sharedDirRealPath)) {
            return "Access Denied: Access outside the 'shared_files' directory is not permitted.";
        }

        if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return "Error: File '" + filename + "' does not exist in shared_files.\n"
                    + "Available files: " + listAvailableFiles();
        }

        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(target)) {
            return "Error: '" + filename + "' is not a readable regular file.";
        }

        try {
            Path realTarget = target.toRealPath();
            if (realTarget.getParent() == null || !realTarget.getParent().equals(sharedDirRealPath)) {
                return "Access Denied: Access outside the 'shared_files' directory is not permitted.";
            }

            String content = Files.readString(realTarget, StandardCharsets.UTF_8);
            return "--- FILE: " + filename + " ---\n"
                    + content.stripTrailing() + "\n"
                    + "--- END OF FILE ---";
        } catch (IOException e) {
            return "Error: Unable to read file '" + filename + "' (" + e.getMessage() + ").";
        }
    }

    /**
     * Lists files strictly inside the shared_files directory (used by LS / DIR commands).
     */
    public String listSharedFilesDetailed(String argument) {
        if (argument != null && !argument.trim().isEmpty()) {
            return "Access Denied: Listing paths outside 'shared_files' is not permitted. Use 'LS' without arguments.";
        }

        try (Stream<Path> stream = Files.list(sharedDirRealPath)) {
            List<Path> files = stream
                    .filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS))
                    .sorted((a, b) -> a.getFileName().toString().compareToIgnoreCase(b.getFileName().toString()))
                    .collect(Collectors.toList());

            if (files.isEmpty()) {
                return "Directory /shared_files is empty.";
            }

            StringBuilder sb = new StringBuilder("Files in /shared_files:\n");
            for (Path file : files) {
                long size = Files.size(file);
                sb.append(String.format("  %-22s (%d bytes)%n", file.getFileName().toString(), size));
            }
            return sb.toString().stripTrailing();
        } catch (IOException e) {
            return "Error: Unable to list shared_files (" + e.getMessage() + ").";
        }
    }

    private String listAvailableFiles() {
        try (Stream<Path> stream = Files.list(sharedDirRealPath)) {
            List<String> files = stream
                    .filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS))
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
            return files.isEmpty() ? "(none)" : String.join(", ", files);
        } catch (IOException e) {
            return "(unavailable)";
        }
    }
}
