package io.github.samirovsky.career.adapter.file;

import io.github.samirovsky.career.application.ProfileFiles;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/// Stores the profile in a directory on disk.
public final class DiskProfileFiles implements ProfileFiles {

    private final Path root;

    public DiskProfileFiles(Path root) {
        this.root = root;
    }

    @Override
    public String read(String path) {
        try {
            return Files.readString(root.resolve(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
    }

    @Override
    public void write(String path, String content) {
        Path file = root.resolve(path);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, content);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + path, e);
        }
    }
}
