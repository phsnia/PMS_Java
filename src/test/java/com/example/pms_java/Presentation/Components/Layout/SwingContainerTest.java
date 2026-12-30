package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Rectangle;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.junit.jupiter.api.Test;

import static com.example.pms_java.Presentation.Components.Layout.Layouts.block;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOut;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.longAlert;
import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SwingContainerTest {

    @Test
    void centersTheContentUpToTheLargestWidth() throws Exception {
        invokeAndWait(() -> {
            JPanel content = block(100, 40);
            SwingContainer container = new SwingContainer(content);
            assertThat(container.maxWidth()).isEqualTo(ContainerWidth.LG);
            assertThatNullPointerException().isThrownBy(() -> container.maxWidth(null));

            container.maxWidth(ContainerWidth.MD);
            layOut(container.peer(), 1500, 700);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(324, 0, 852, 700));
            layOut(container.gutters(false).peer(), 1500, 700);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(300, 0, 900, 700));
            layOut(container.peer(), 700, 700);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(0, 0, 700, 700));
            layOut(container.maxWidth(ContainerWidth.NONE).peer(), 3000, 700);
            assertThat(content.getWidth()).isEqualTo(3000);
        });
    }

    @Test
    void sidePaddingIsSmallerBelow600Pixels() throws Exception {
        invokeAndWait(() -> {
            JPanel content = block(100, 40);
            SwingContainer container = new SwingContainer(content);
            layOut(container.peer(), 599, 100);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(16, 0, 567, 100));
            layOut(container.peer(), 600, 100);
            assertThat(content.getBounds()).isEqualTo(new Rectangle(24, 0, 552, 100));
        });
    }

    @Test
    void longPagesScrollOnlyVertically() throws Exception {
        invokeAndWait(() -> {
            JComponent alert = longAlert();
            JPanel page = SwingStack.column().add(alert, block(2000, 600)).peer();
            JPanel container = new SwingContainer(page).peer();
            JScrollPane scroll = new JScrollPane(container);
            for (int width : new int[]{1500, 500}) {
                for (int pass = 0; pass < 3; pass++) {
                    layOut(scroll, width, 300);
                }
                assertThat(scroll.getHorizontalScrollBar().isVisible()).isFalse();
                assertThat(scroll.getVerticalScrollBar().isVisible()).isTrue();
                assertThat(container.getHeight()).isEqualTo(alert.getPreferredSize().height + 600);
            }
        });
    }
}
