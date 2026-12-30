package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JScrollPane;
import org.junit.jupiter.api.Test;

import static com.example.pms_java.Presentation.Components.Layout.Layouts.block;
import static com.example.pms_java.Presentation.Components.Layout.Layouts.layOut;
import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class LayoutPanelTest {

    @Test
    void onlyAChangedWidthRequestsOneMoreLayout() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        LayoutPanel[] panel = new LayoutPanel[1];
        invokeAndWait(() -> panel[0] = new LayoutPanel() {
            @Override
            Dimension measure(int width) {
                return new Dimension(10, 10);
            }

            @Override
            Dimension minimum(int width) {
                return new Dimension();
            }

            @Override
            void arrange(Rectangle area) {
            }

            @Override
            public void revalidate() {
                requests.incrementAndGet();
            }
        });
        invokeAndWait(() -> requests.set(0));

        invokeAndWait(() -> panel[0].setSize(200, 100));
        assertRequests(requests, 1);
        invokeAndWait(() -> panel[0].setBounds(5, 5, 200, 300));
        assertRequests(requests, 1);
        invokeAndWait(() -> panel[0].setSize(150, 300));
        assertRequests(requests, 2);
    }

    private static void assertRequests(AtomicInteger requests, int expected) throws Exception {
        invokeAndWait(() -> { }); // the request is queued
        assertThat(requests).hasValue(expected);
    }

    @Test
    void followsTheWidthOfAScrollAreaButKeepsItsHeight() throws Exception {
        invokeAndWait(() -> {
            SwingStack stack = SwingStack.column().add(block(900, 100));
            JScrollPane scroll = new JScrollPane(stack.peer());
            scroll.setBorder(null);
            layOut(scroll, 400, 300);
            layOut(scroll, 400, 300);
            assertThat(stack.peer().getSize()).isEqualTo(new Dimension(400, 100));
            assertThat(scroll.getHorizontalScrollBar().isVisible()).isFalse();
        });
    }
}
