package youtubestats.gui;

import java.awt.Component;
import java.awt.Font;

import javax.swing.JTable;

/** Shows a clickable name in bold (the clicking itself is handled by the table). */
public class NameLinkCellRenderer extends PaddedCellRenderer
{
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column)
    {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setFont(getFont().deriveFont(Font.BOLD));
        return this;
    }
}
