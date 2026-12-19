package youtubestats.gui;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Set;

/**
 * Picks a good font for Japanese / Korean text.
 *
 * The normal UI font has no such characters, so Java falls back to whatever font the OS
 * lists first for them, which on Windows is often a thin, widely spaced one (MS Gothic).
 */
final class CjkFonts
{
    private static final String[] JAPANESE = {"Yu Gothic UI", "Meiryo UI", "Microsoft YaHei UI", "MS UI Gothic"};
    private static final String[] KOREAN = {"Malgun Gothic"};

    private static final Set<String> INSTALLED = Set.of(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());

    private CjkFonts()
    {
    }

    /** The base font, or a similar one in a nicer CJK font family if the text needs it and one is installed. */
    static Font adapt(Font base, String text)
    {
        String[] candidates = candidatesFor(text);
        for (String family : candidates)
        {
            if (INSTALLED.contains(family))
            {
                return new Font(family, base.getStyle(), base.getSize());
            }
        }
        return base;
    }

    private static String[] candidatesFor(String text)
    {
        if (text == null)
        {
            return new String[0];
        }

        boolean japanese = false;
        for (int i = 0; i < text.length(); )
        {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            switch (Character.UnicodeScript.of(cp))
            {
                case HIRAGANA:
                case KATAKANA:
                case HAN:
                    japanese = true;
                    break;
                case HANGUL:
                    return KOREAN;
                default:
                    break;
            }
        }
        return japanese ? JAPANESE : new String[0];
    }
}
