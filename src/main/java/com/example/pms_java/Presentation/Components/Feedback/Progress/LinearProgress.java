package com.example.pms_java.Presentation.Components.Feedback.Progress;

/**
 * @brief Shows work in progress as a bar that fills the available width, modelled on the MUI `LinearProgress`.
 * Setters return this component for chaining.
 */
public interface LinearProgress extends Progress<LinearProgress> {

    /**
     * @brief Sets the kind, default `INDETERMINATE`.
     * @raise NullPointerException when `variant` is `null`
     */
    LinearProgress variant(LinearProgressVariant variant);

    /**
     * @brief Returns the kind.
     */
    LinearProgressVariant variant();

    /**
     * @brief Sets the second value of the `BUFFER` variant, for example the part already downloaded.
     * It is moved to the nearest bound when outside.
     * @raise IllegalArgumentException when the value is not finite
     */
    LinearProgress valueBuffer(double value);

    /**
     * @brief Returns the second value.
     */
    double valueBuffer();
}
