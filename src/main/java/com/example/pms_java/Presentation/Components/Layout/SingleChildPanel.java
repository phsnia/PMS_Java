package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JComponent;

/**
 * Panel around at most one component, as large as that component plus the insets.
 */
abstract class SingleChildPanel extends LayoutPanel {

    final void replaceContent(JComponent content) {
        removeAll();
        if (content != null) {
            add(content);
        }
        changed();
    }

    /**
     * Returns the visible component inside, or `null`.
     */
    final Component child() {
        List<Component> children = visibleChildren();
        return children.isEmpty() ? null : children.get(0);
    }

    @Override
    Dimension measure(int width) {
        Component child = child();
        if (child == null) {
            return new Dimension();
        }
        int natural = child.getPreferredSize().width;
        return new Dimension(natural, width > 0 ? heightAt(child, width) : child.getPreferredSize().height);
    }

    @Override
    Dimension minimum(int width) {
        return child() == null ? new Dimension() : child().getMinimumSize();
    }
}
