/*
* Id: FileTransferrer.java 30-Nov-2021 2:28:10 am SubhajoyLaskar
* Copyright (©) 2021 Subhajoy Laskar
* https://www.linkedin.com/in/subhajoylaskar
*/
package com.japps.adventofcode.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * The file transferrer.
 *
 * @author Subhajoy Laskar
 * @version 1.0
 */
public final class FileTransferrer implements Loggable {

    private static final String SOURCE_PATH_2025 = "data/2025";
    private static final String DESTINATION_PATH_2025 = "src/main/resources/com/japps/adventofcode/probs2025";
    private static final String SOURCE_PATH_2026 = "data/2026";
    private static final String DESTINATION_PATH_2026 = "src/main/resources/com/japps/adventofcode/probs2026";
    private static final Map<String, String> SRC_DEST_MAP = new HashMap<>();

    static {
        //SRC_DEST_MAP.put(SOURCE_PATH_2025, DESTINATION_PATH_2025);
        SRC_DEST_MAP.put(SOURCE_PATH_2026, DESTINATION_PATH_2026);
    }

    private static int count;

    private FileTransferrer() {

    }

    /**
     * The main method.
     *
     * @param args the arguments
     * @throws IOException Signals that an I/O exception has occurred.
     */
    public static void main(final String ...args) {
        SRC_DEST_MAP.forEach((src, dest) -> {
            final Path sourcePath = Paths.get(src);
            final Path destinationPath = Paths.get(dest);
            listAndCopy(sourcePath, destinationPath);
            Loggable.INFO(FileTransferrer.class, "Number of files copied from: " + src + " is: " + count);
            count = 0;
        });
    }

    private static void listAndCopy(final Path sourcePath, final Path destinationPath) {

        try {
            Files.list(sourcePath).forEach(sourceFile -> copy(sourceFile, destinationPath));
        } catch (final IOException exception) {
            Loggable.ERROR(FileTransferrer.class, exception.getLocalizedMessage());
            throw new RuntimeException(exception);
        }
    }

    /**
     * Copy.
     *
     * @param sourceFile the source file
     * @param destinationPath the destination path
	 */
    private static synchronized void copy(final Path sourceFile, final Path destinationPath) {

        try {
            final Path resolveDestinationFilePath = resolve(sourceFile, destinationPath);
            if (Files.notExists(resolveDestinationFilePath)) {
                Files.copy(sourceFile,
                    resolveDestinationFilePath,
                    StandardCopyOption.REPLACE_EXISTING);
                Loggable.INFO(FileTransferrer.class, "Copied file: " + sourceFile);
                ++count;
            }
        } catch (final IOException exception) {
            Loggable.ERROR(FileTransferrer.class, exception.getLocalizedMessage());
            throw new RuntimeException(exception);
        }
    }

    /**
     * Resolve.
     *
     * @param sourceFile the source file
     * @param destinationPath the destination path
     * @return the path
     */
    private static Path resolve(final Path sourceFile, final Path destinationPath) {

        return destinationPath.resolve(sourceFile.getFileName());
    }
}
