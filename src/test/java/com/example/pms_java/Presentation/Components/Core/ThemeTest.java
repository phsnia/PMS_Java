package com.example.pms_java.Presentation.Components.Core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ThemeTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void registryListsAntAndTokyoNightWithDistinctPalettes() {
        assertThat(ThemeRegistry.all())
                .extracting(ThemePalette::displayName)
                .containsExactly("Ant", "Tokyo Night", "Monokai");
        ThemePalette ant = ThemeRegistry.require("ant");
        ThemePalette night = ThemeRegistry.require("tokyo-night");
        ThemePalette monokai = ThemeRegistry.require("monokai");
        assertThat(ant.colors()).allMatch(java.util.Objects::nonNull);
        assertThat(night.colors()).allMatch(java.util.Objects::nonNull);
        assertThat(monokai.colors()).allMatch(java.util.Objects::nonNull);
        assertThat(ant.background()).isNotEqualTo(night.background());
        assertThat(ant.accent()).isNotEqualTo(night.accent());
        assertThat(monokai.background()).isNotEqualTo(night.background());
    }

    @Test
    void statusColorsDifferAndAreMappedToTheNewTheme() throws Exception {
        for (ThemePalette theme : ThemeRegistry.all()) {
            assertThat(new Color[]{theme.accent(), theme.danger(), theme.success(), theme.info(), theme.warning()})
                    .as(theme.id()).doesNotHaveDuplicates();
        }
        ThemePalette night = TokyoNightTheme.PALETTE;
        assertThatThrownBy(() -> new ThemePalette("x", "X", Color.RED, Color.RED, Color.RED, Color.RED, Color.RED,
                Color.RED, Color.RED, null, Color.RED, Color.RED, Color.RED, Color.RED))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("success");
        invokeAndWait(() -> {
            Color[] before = {Theme.success(), Theme.info(), Theme.warning()};
            Color[] after = {night.success(), night.info(), night.warning()};
            ThemeManager.setTheme("tokyo-night");
            for (int i = 0; i < before.length; i++) {
                JLabel label = new JLabel("x");
                label.setForeground(before[i]);
                Theme.refresh(label);
                assertThat(label.getForeground()).isEqualTo(after[i]);
            }
        });
    }

    @Test
    void defaultsToAntAndRejectsUnknownTheme() {
        assertThat(ThemeManager.current().id()).isEqualTo("ant");
        assertThatThrownBy(() -> ThemeManager.setTheme("missing"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void switchingThemeUpdatesUiManagerAndRefreshesVisibleComponents() throws Exception {
        ThemeManager.reset();
        JLabel label = new JLabel("Hello");
        label.setOpaque(true);
        label.setBackground(Theme.background());
        label.setForeground(Theme.text());

        invokeAndWait(() -> {
            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(label);
        });

        assertThat(ThemeManager.current().id()).isEqualTo("tokyo-night");
        assertThat(UIManager.getColor("Panel.background")).isEqualTo(TokyoNightTheme.PALETTE.background());
        assertThat(label.getBackground()).isEqualTo(TokyoNightTheme.PALETTE.background());
        assertThat(label.getForeground()).isEqualTo(TokyoNightTheme.PALETTE.text());
    }

    @Test
    void selectorShowsActiveThemeAndAppliesSelection() throws Exception {
        invokeAndWait(() -> {
            ThemeSelector selector = new ThemeSelector();
            assertThat(selector.optionCount()).isEqualTo(3);
            assertThat(selector.selected()).isEqualTo("Ant");

            selector.select("tokyo-night");

            assertThat(ThemeManager.current().id()).isEqualTo("tokyo-night");
            assertThat(selector.selected()).isEqualTo("Tokyo Night");

            selector.select("monokai");

            assertThat(ThemeManager.current().id()).isEqualTo("monokai");
            assertThat(selector.selected()).isEqualTo("Monokai");

            selector.select("ant");
            assertThat(ThemeManager.current().id()).isEqualTo("ant");
            assertThat(selector.selected()).isEqualTo("Ant");

            ThemeManager.setTheme("monokai");
            assertThat(selector.peer().getAccessibleContext().getAccessibleDescription())
                    .isEqualTo("Monokai");
        });
    }

    @Test
    void componentsCreatedAfterSwitchUseActivePalette() throws Exception {
        invokeOnEdt(() -> ThemeManager.setTheme("tokyo-night"));
        assertThat(Theme.accent()).isEqualTo(TokyoNightTheme.PALETTE.accent());
        assertThat(Theme.danger().equals(TokyoNightTheme.PALETTE.danger())).isTrue();
        assertThat(Theme.accent()).isNotEqualTo(AntTheme.PALETTE.accent());
        assertThat(Theme.background()).isNotEqualTo(Color.WHITE);
    }

    private static void invokeOnEdt(Runnable action) throws Exception {
        invokeAndWait(action);
    }
}
