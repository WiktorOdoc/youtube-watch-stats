package youtubestats.gui;

import java.util.List;

import javax.swing.table.AbstractTableModel;

import youtubestats.model.VideoStat;

/** The videos of one channel: video, views, video url. */
public class ChannelVideosTableModel extends AbstractTableModel
{
    public static final int VIDEO_URL_COLUMN = 2;
    public static final int[] COLUMN_WIDTHS = {620, 90, 400};

    private static final String[] COLUMNS = {"Video", "Views", "Video URL"};

    private final List<VideoStat> videos;

    public ChannelVideosTableModel(List<VideoStat> videos)
    {
        this.videos = videos;
    }

    @Override
    public int getRowCount()
    {
        return videos.size();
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
        return column == 1 ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column)
    {
        VideoStat v = videos.get(row);
        switch (column)
        {
            case 0:
                return v.getTitle();
            case 1:
                return v.getViews();
            default:
                return v.getUrl();
        }
    }
}
