package com.example.pms_java.Presentation.Components.Feedback.Progress;

/**
 * @brief Shows work in progress as a circle, modelled on the MUI `CircularProgress`.
 * Setters return this component for chaining.
 */
public interface CircularProgress extends Progress<CircularProgress> {

    /**
     * @brief Sets the kind, default `INDETERMINATE`.
     * @raise NullPointerException when `variant` is `null`
     */
    CircularProgress variant(CircularProgressVariant variant);

    /**
     * @brief Returns the kind.
     */
    CircularProgressVariant variant();

    /**
     * @brief Sets the diameter in pixels, default `40`.
     * @raise IllegalArgumentException when not positive
     */
    CircularProgress size(int size);

    /**
     * @brief Sets the width of the line in pixels, default `3.6`.
     * @raise IllegalArgumentException when not positive
     */
    CircularProgress thickness(double thickness);

    /**
     * @brief Shows the full circle behind the progress, default hidden.
     */
    CircularProgress showTrack(boolean show);
}
