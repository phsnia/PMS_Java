package com.example.pms_java.Presentation.Components.FileImportExport;

import java.io.IOException;

/**
 * @brief User-facing failure while reading, validating, or writing a tabular file.
 * Messages are safe to display; they never include dropped file contents.
 */
public class TabularException extends IOException {

    /**
     * @brief Creates an exception with a user-displayable message.
     */
    public TabularException(String message) {
        super(message);
    }

    /**
     * @brief Creates an exception with a user-displayable message and its cause.
     */
    public TabularException(String message, Throwable cause) {
        super(message, cause);
    }
}
