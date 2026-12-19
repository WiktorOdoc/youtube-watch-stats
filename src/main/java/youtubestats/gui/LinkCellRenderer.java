package youtubestats.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.Map;

import javax.swing.JTable;

/** Shows a URL as an underlined blue link (the clicking itself is handled by the table). */
public class LinkCellRenderer extends PaddedCellRenderer
{
    private static final Color LINK_COLOR = new Color(0, 90, 200);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column)
    {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected)
        {
            setForeground(LINK_COLOR);
        }
        Font font = table.getFont();
        setFont(font.deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        return this;
    }
}
