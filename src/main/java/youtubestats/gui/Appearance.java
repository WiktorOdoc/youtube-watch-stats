package youtubestats.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * Look and feel of the app: a flat light theme (FlatLaf) with a soft YouTube-red accent,
 * black text on light gray / white, bold buttons and headings, and a bigger UI so e.g. CJK text is readable.
 */
public final class Appearance
{
    /** Scales everything (fonts, buttons, scrollbars...). */
    private static final float UI_SCALE = 1.25f;

    /** Soft red, used for details: the main button, focus, selected tab, selected day... */
    public static final Color ACCENT = new Color(0xD9534F);

    /** A light tint of the accent, used for selected table cells. */
    private static final Color SELECTION = new Color(0xF6D4D2);

    private static final int CORNER_ARC = 12;

    private Appearance()
    {
    }

    /** Call once at startup, before any window is created. */
    public static void apply()
    {
        System.setProperty("flatlaf.uiScale", String.valueOf(UI_SCALE));
        // @background is the base of the gray window background; FlatLaf derives the (almost) white
        // backgrounds of tables, fields and buttons from it, so they get a bit darker with it.
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#D9534F", "@background", "#EEEEEE"));
        FlatLightLaf.setup();

        // Rounded corners
        UIManager.put("Button.arc", CORNER_ARC);
        UIManager.put("Component.arc", CORNER_ARC);
        UIManager.put("TextComponent.arc", CORNER_ARC - 4);

        // Slim, rounded scrollbars
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.trackArc", 999);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 14);

        // Bold buttons and headings (table headers, tabs)
        bold("Button.font");
        bold("ToggleButton.font");
        bold("TableHeader.font");
        bold("TabbedPane.font");

        // Selected table cells: a light red with black text
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", Color.BLACK);
        UIManager.put("Table.selectionInactiveBackground", SELECTION);
        UIManager.put("Table.selectionInactiveForeground", Color.BLACK);
        UIManager.put("Table.gridColor", new Color(0xE0E0E0));
        UIManager.put("TableHeader.background", new Color(0xEAEAEA));
    }

    private static void bold(String fontKey)
    {
        Font font = UIManager.getFont(fontKey);
        if (font != null)
        {
            UIManager.put(fontKey, new FontUIResource(font.deriveFont(Font.BOLD)));
        }
    }
}
