package com.example.pms_java.Presentation.Components.Feedback.Skeleton;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.ThemePalette;
import com.example.pms_java.Presentation.Components.Core.ThemeRegistry;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JButton;
import javax.swing.JPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SwingSkeletonTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void isAPulsingLineOfTextByDefault() throws Exception {
        invokeAndWait(() -> {
            SwingSkeleton skeleton = new SwingSkeleton();
            assertThat(skeleton.variant()).isEqualTo(SkeletonVariant.TEXT);
            assertThat(skeleton.animation()).isEqualTo(SkeletonAnimation.PULSE);
            assertThat(skeleton.peer().getMaximumSize().width).as("fills the width").isGreaterThan(5000);

            skeleton.font(Theme.TITLE_FONT);
            assertThat(skeleton.peer().getPreferredSize().height)
                    .isEqualTo(skeleton.peer().getFontMetrics(Theme.TITLE_FONT).getHeight());
            assertThat(skeleton.peer().getMouseListeners()).isEmpty();
            assertThat(skeleton.peer().getInputMap().size()).as("nothing to focus").isZero();
        });
    }

    @Test
    void takesItsSizeFromNumbersOrAComponent() throws Exception {
        invokeAndWait(() -> {
            JPanel page = new JPanel();
            JButton button = new JButton("Save order");
            page.add(button);
            SwingSkeleton skeleton = new SwingSkeleton().sizeOf(button);
            assertThat(skeleton.peer().getPreferredSize()).isEqualTo(button.getPreferredSize());
            assertThat(button.getParent()).isSameAs(page);

            skeleton.width(33);
            assertThat(skeleton.peer().getPreferredSize())
                    .isEqualTo(new Dimension(33, button.getPreferredSize().height));
            assertThat(skeleton.peer().getMaximumSize().width).isEqualTo(33);

            assertThatIllegalArgumentException().isThrownBy(() -> skeleton.width(-1));
            assertThatIllegalArgumentException().isThrownBy(() -> skeleton.height(-1));
            assertThat(skeleton.peer().getPreferredSize().width).isEqualTo(33);
        });
    }

    @Test
    void circleHasTransparentCorners() throws Exception {
        invokeAndWait(() -> {
            BufferedImage image = paint(new SwingSkeleton(SkeletonVariant.CIRCULAR).width(40).height(40));
            assertThat(image.getRGB(0, 0) >>> 24).isZero();
            assertThat(image.getRGB(39, 39) >>> 24).isZero();
            assertThat(image.getRGB(20, 1) >>> 24).isEqualTo(255);
            assertThat(image.getRGB(20, 20) >>> 24).isEqualTo(255);

            BufferedImage square = paint(new SwingSkeleton(SkeletonVariant.RECTANGULAR).width(40).height(40));
            assertThat(square.getRGB(0, 0) >>> 24).isEqualTo(255);
        });
    }

    @Test
    void staysVisibleInEveryThemeAndPhase() throws Exception {
        invokeAndWait(() -> {
            for (ThemePalette theme : ThemeRegistry.all()) {
                ThemeManager.setTheme(theme.id());
                SwingSkeleton skeleton = new SwingSkeleton();
                for (double phase = 0; phase < 1; phase += 0.05) {
                    assertThat(skeleton.color(phase)).isNotEqualTo(Theme.surface()).isNotEqualTo(Theme.background());
                }
            }
        });
    }

    @Test
    void pulseReturnsToItsStartAndEverySkeletonHasTheSameColor() throws Exception {
        invokeAndWait(() -> {
            SwingSkeleton first = new SwingSkeleton();
            SwingSkeleton second = new SwingSkeleton(SkeletonVariant.ROUNDED);
            assertThat(first.color(0)).isEqualTo(first.color(1)).isNotEqualTo(first.color(0.5));
            assertThat(first.color(0.3)).isEqualTo(second.color(0.3));

            first.animation(SkeletonAnimation.NONE);
            assertThat(first.color(0.5)).isEqualTo(first.color(0));
        });
    }

    private static BufferedImage paint(SwingSkeleton skeleton) {
        skeleton.peer().setSize(skeleton.peer().getPreferredSize());
        BufferedImage image = new BufferedImage(skeleton.peer().getWidth(), skeleton.peer().getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        skeleton.peer().paint(g);
        g.dispose();
        return image;
    }
}
