package youtubestats.gui;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

/**
 * A table for statistics: single cells can be selected and copied, rows have some padding,
 * the columns are sortable and chosen columns can act as links.
 */
public class StatsTable extends JTable
{
    private static final String HEADER_BORDER = "originalHeaderBorder";
    private static final Border NO_BORDER = BorderFactory.createEmptyBorder();

    /** model column -> what to do on a click (gets the model row and the text of the cell) */
    private final Map<Integer, BiConsumer<Integer, String>> links = new HashMap<>();

    public StatsTable(TableModel model, int[] columnWidths)
    {
        super(model);

        setAutoCreateRowSorter(true);
        setFillsViewportHeight(true);

        // Select one cell at a time (Ctrl+C copies its text) instead of a whole row.
        setCellSelectionEnabled(true);
        setShowHorizontalLines(true);
        setShowVerticalLines(false);

        setRowHeight(getFontMetrics(getFont()).getHeight() + 2 * PaddedCellRenderer.VERTICAL_PADDING + 4);
        for (int i = 0; i < columnWidths.length; i++)
        {
            getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
        }

        setDefaultRenderer(String.class, new PaddedCellRenderer());
        setDefaultRenderer(Integer.class, new PaddedCellRenderer());

        padHeader();
        addLinkSupport();
    }

    /** Shows a column as blue underlined links; clicking a (non empty) cell calls onClick with the model row and the cell text. */
    public void addLinkColumn(int modelColumn, BiConsumer<Integer, String> onClick)
    {
        addClickableColumn(modelColumn, onClick, new LinkCellRenderer());
    }

    /** Like addLinkColumn, but the names are shown in bold in the normal text color. */
    public void addNameLinkColumn(int modelColumn, BiConsumer<Integer, String> onClick)
    {
        addClickableColumn(modelColumn, onClick, new NameLinkCellRenderer());
    }

    private void addClickableColumn(int modelColumn, BiConsumer<Integer, String> onClick, TableCellRenderer renderer)
    {
        links.put(modelColumn, onClick);
        getColumnModel().getColumn(convertColumnIndexToView(modelColumn)).setCellRenderer(renderer);
    }

    private void padHeader()
    {
        JTableHeader header = getTableHeader();
        TableCellRenderer original = header.getDefaultRenderer();
        header.setDefaultRenderer((table, value, isSelected, hasFocus, row, column) ->
        {
            Component c = original.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JComponent jc)
            {
                // Remember the look and feel's own border, and put the padding around it on every call.
                if (jc.getClientProperty(HEADER_BORDER) == null)
                {
                    jc.putClientProperty(HEADER_BORDER, jc.getBorder() == null ? NO_BORDER : jc.getBorder());
                }
                Border base = (Border) jc.getClientProperty(HEADER_BORDER);
                jc.setBorder(BorderFactory.createCompoundBorder(base, BorderFactory.createEmptyBorder(
                        PaddedCellRenderer.VERTICAL_PADDING, PaddedCellRenderer.HORIZONTAL_PADDING,
                        PaddedCellRenderer.VERTICAL_PADDING, PaddedCellRenderer.HORIZONTAL_PADDING)));
            }
            // Headers line up with their cells: numbers on the right, text on the left.
            if (c instanceof JLabel label)
            {
                boolean numeric = Number.class.isAssignableFrom(table.getModel().getColumnClass(
                        table.convertColumnIndexToModel(column)));
                label.setHorizontalAlignment(numeric ? SwingConstants.RIGHT : SwingConstants.LEFT);
            }
            return c;
        });
    }

    private void addLinkSupport()
    {
        addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                if (!SwingUtilities.isLeftMouseButton(e))
                {
                    return;
                }
                int row = rowAtPoint(e.getPoint());
                int column = columnAtPoint(e.getPoint());
                String text = linkTextAt(row, column);
                if (text != null)
                {
                    links.get(convertColumnIndexToModel(column)).accept(convertRowIndexToModel(row), text);
                }
            }
        });

        addMouseMotionListener(new MouseAdapter()
        {
            @Override
            public void mouseMoved(MouseEvent e)
            {
                String text = linkTextAt(rowAtPoint(e.getPoint()), columnAtPoint(e.getPoint()));
                setCursor(text != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    /** The text of a (view) cell if it is a non empty cell of a link column, otherwise null. */
    private String linkTextAt(int row, int column)
    {
        if (row < 0 || column < 0 || !links.containsKey(convertColumnIndexToModel(column)))
        {
            return null;
        }
        Object value = getValueAt(row, column);
        String text = value == null ? "" : value.toString();
        return text.isEmpty() ? null : text;
    }
}
