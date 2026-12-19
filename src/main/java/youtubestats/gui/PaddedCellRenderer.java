package youtubestats.gui;

import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/** Default table cell look, with some space between the text and the cell edges. */
public class PaddedCellRenderer extends DefaultTableCellRenderer
{
    public static final int HORIZONTAL_PADDING = 8;
    public static final int VERTICAL_PADDING = 2;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column)
    {
        // Focus is not drawn as a border: a selected cell is already highlighted.
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        setBorder(BorderFactory.createEmptyBorder(VERTICAL_PADDING, HORIZONTAL_PADDING,
                VERTICAL_PADDING, HORIZONTAL_PADDING));
        setFont(CjkFonts.adapt(table.getFont(), value == null ? null : value.toString()));
        setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
        return this;
    }
}
