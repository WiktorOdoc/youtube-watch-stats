package youtubestats.gui;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * The statistics table: single cells can be selected and copied, rows have some padding,
 * and clicking a URL cell hands the URL to the given opener.
 */
public class StatsTable extends JTable
{
    private static final int[] COLUMN_WIDTHS = {520, 240, 90, 360, 360};
    private static final int VIDEO_URL_COLUMN = 3;
    private static final int CHANNEL_URL_COLUMN = 4;

    private static final String HEADER_BORDER = "originalHeaderBorder";
    private static final Border NO_BORDER = BorderFactory.createEmptyBorder();

    private final Consumer<String> urlOpener;

    public StatsTable(StatsTableModel model, Consumer<String> urlOpener)
    {
        super(model);
        this.urlOpener = urlOpener;

        setAutoCreateRowSorter(true);
        setFillsViewportHeight(true);

        // Select one cell at a time (Ctrl+C copies its text) instead of a whole row.
        setCellSelectionEnabled(true);
        setShowGrid(true);
        setGridColor(new java.awt.Color(225, 225, 225));

        setRowHeight(getFontMetrics(getFont()).getHeight() + 2 * PaddedCellRenderer.VERTICAL_PADDING + 4);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++)
        {
            getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }

        setDefaultRenderer(String.class, new PaddedCellRenderer());
        setDefaultRenderer(Integer.class, new PaddedCellRenderer());
        getColumnModel().getColumn(VIDEO_URL_COLUMN).setCellRenderer(new LinkCellRenderer());
        getColumnModel().getColumn(CHANNEL_URL_COLUMN).setCellRenderer(new LinkCellRenderer());

        padHeader();
        addLinkSupport();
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
                String url = linkAt(e);
                if (SwingUtilities.isLeftMouseButton(e) && url != null)
                {
                    urlOpener.accept(url);
                }
            }
        });

        addMouseMotionListener(new MouseAdapter()
        {
            @Override
            public void mouseMoved(MouseEvent e)
            {
                setCursor(linkAt(e) != null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    /** The URL in the cell under the mouse, or null if that cell is not a (non empty) URL cell. */
    private String linkAt(MouseEvent e)
    {
        int row = rowAtPoint(e.getPoint());
        int column = columnAtPoint(e.getPoint());
        if (row < 0 || column < 0)
        {
            return null;
        }

        int modelColumn = convertColumnIndexToModel(column);
        if (modelColumn != VIDEO_URL_COLUMN && modelColumn != CHANNEL_URL_COLUMN)
        {
            return null;
        }

        Object value = getValueAt(row, column);
        String url = value == null ? "" : value.toString();
        return url.startsWith("http://") || url.startsWith("https://") ? url : null;
    }
}
