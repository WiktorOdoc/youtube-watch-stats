package youtubestats.gui;

import java.util.Collections;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/** Look and feel of the app: the system look, with bigger fonts so e.g. CJK text is readable. */
public final class Appearance
{
    private static final float FONT_SCALE = 1.3f;

    private Appearance()
    {
    }

    /** Call once at startup, before any window is created. */
    public static void apply()
    {
        try
        {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception e)
        {
            // keep the default look and feel
        }
        scaleFonts(FONT_SCALE);
    }

    private static void scaleFonts(float factor)
    {
        for (Object key : Collections.list(UIManager.getDefaults().keys()))
        {
            if (UIManager.get(key) instanceof FontUIResource font)
            {
                UIManager.put(key, new FontUIResource(font.deriveFont(font.getSize2D() * factor)));
            }
        }
    }
}
