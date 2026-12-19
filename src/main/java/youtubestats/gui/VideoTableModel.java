package youtubestats.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import youtubestats.model.VideoStat;

/** Shows a list of VideoStat in a JTable: video, channel, views, video url. */
public class VideoTableModel extends AbstractTableModel
{
    public static final int CHANNEL_COLUMN = 1;
    public static final int VIDEO_URL_COLUMN = 3;
    public static final int[] COLUMN_WIDTHS = {520, 240, 90, 360};

    private static final String[] COLUMNS = {"Video", "Channel", "Views", "Video URL"};

    private List<VideoStat> stats = new ArrayList<>();

    public void setStats(List<VideoStat> stats)
    {
        this.stats = new ArrayList<>(stats);
        fireTableDataChanged();
    }

    public VideoStat getStat(int row)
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
        return column == 2 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column)
    {
        VideoStat v = stats.get(row);
        switch (column)
        {
            case 0:
                return v.getTitle();
            case 1:
                return v.getChannel();
            case 2:
                return v.getViews();
            default:
                return v.getUrl();
        }
    }
}
