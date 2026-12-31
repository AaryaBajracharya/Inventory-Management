package model;

import java.io.*;
import java.nio.file.*;

/** Saves one serializable object to a file and loads it back. */
final class FileStorage {
    private final Path file;

    FileStorage(Path file) {
        this.file = file;
    }

    boolean exists() {
        return Files.exists(file);
    }

    <T> T load(Class<T> type) throws IOException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            return type.cast(input.readObject());
        } catch (ClassNotFoundException | ClassCastException exception) {
            throw new IOException("Could not read the saved inventory data.", exception);
        }
    }

    /** Writes to a temporary file first, so a failed save never damages the existing data. */
    void save(Serializable data) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            try (ObjectOutputStream output =
                    new ObjectOutputStream(Files.newOutputStream(temporary))) {
                output.writeObject(data);
            }
            replaceFile(temporary);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not save inventory data: " + exception.getMessage(), exception);
        }
    }

    private void replaceFile(Path temporary) throws IOException {
        try {
            Files.move(temporary, file,
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
