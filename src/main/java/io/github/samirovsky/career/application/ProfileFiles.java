package io.github.samirovsky.career.application;

/// Reads and writes the files of the profile repository.
public interface ProfileFiles {

    String read(String path);

    void write(String path, String content);
}
