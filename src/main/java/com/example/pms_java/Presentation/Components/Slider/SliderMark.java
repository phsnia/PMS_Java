package com.example.pms_java.Presentation.Components.Slider;

/**
 * @brief Marked value on a `Slider`.
 * @param value position of the mark
 * @param label text beside the mark; `null` becomes empty
 */
public record SliderMark(double value, String label) {
    public SliderMark {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be finite");
        }
        label = label == null ? "" : label;
    }

    /**
     * @brief Creates a mark without a label.
     */
    public SliderMark(double value) {
        this(value, "");
    }
}
