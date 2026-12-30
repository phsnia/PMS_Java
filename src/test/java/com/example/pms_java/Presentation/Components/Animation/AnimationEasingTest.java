package com.example.pms_java.Presentation.Components.Animation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

class AnimationEasingTest {

    @ParameterizedTest
    @EnumSource
    void mapsEndpointsAndClampsOutOfRangeInput(AnimationEasing easing) {
        assertThat(easing.apply(0)).isZero();
        assertThat(easing.apply(1)).isEqualTo(1);
        assertThat(easing.apply(-0.5)).isZero();
        assertThat(easing.apply(1.5)).isEqualTo(1);
        assertThatIllegalArgumentException().isThrownBy(() -> easing.apply(Double.NaN));
    }

    @ParameterizedTest
    @EnumSource
    void isMonotonic(AnimationEasing easing) {
        double previous = 0;
        for (int i = 1; i <= 200; i++) {
            double value = easing.apply(i / 200.0);
            assertThat(value).isBetween(previous, 1.0);
            previous = value;
        }
    }

    @Test
    void curvesHaveTheirNamedShape() {
        assertThat(AnimationEasing.LINEAR.apply(0.5)).isEqualTo(0.5);
        assertThat(AnimationEasing.EASE_IN.apply(0.5)).isLessThan(0.5);
        assertThat(AnimationEasing.EASE_OUT.apply(0.5)).isGreaterThan(0.5);
        // Reference value of CSS cubic-bezier(0.4, 0, 0.2, 1) at x = 0.5.
        assertThat(AnimationEasing.EASE_IN_OUT.apply(0.5)).isCloseTo(0.7756, within(0.001));
    }
}
