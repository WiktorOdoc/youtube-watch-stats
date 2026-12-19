package youtubestats.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import youtubestats.model.ChannelStat;

/** Shows a list of ChannelStat in a JTable. */
public class ChannelTableModel extends AbstractTableModel
{
    public static final int CHANNEL_COLUMN = 0;
    public static final int CHANNEL_URL_COLUMN = 4;
    public static final int[] COLUMN_WIDTHS = {280, 90, 90, 480, 360};

    private static final String[] COLUMNS =
            {"Channel", "Views", "Videos", "Most viewed video", "Channel URL"};

    private List<ChannelStat> stats = new ArrayList<>();

    public void setStats(List<ChannelStat> stats)
    {
        this.stats = new ArrayList<>(stats);
        fireTableDataChanged();
    }

    public ChannelStat getStat(int row)
    {
        return stats.get(row);
    }

    @Override
    public int getRowCount()
    {
        return stats.size();
    }

    @Override
    public int getColumnCount()
    {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column)
    {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column)
    {
        return column == 1 || column == 2 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column)
    {
        ChannelStat c = stats.get(row);
        switch (column)
        {
            case 0:
                return c.getName();
            case 1:
                return c.getViews();
            case 2:
                return c.getVideoCount();
            case 3:
                return c.getMostViewedVideo().getTitle();
            default:
                return c.getUrl();
        }
    }
}
