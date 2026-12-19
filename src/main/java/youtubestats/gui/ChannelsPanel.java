package youtubestats.gui;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import youtubestats.model.ChannelStat;

/** The "Channels" tab: a table of channels. */
public class ChannelsPanel extends JPanel
{
    private final ChannelTableModel model = new ChannelTableModel();
    private final StatsTable table = new StatsTable(model, ChannelTableModel.COLUMN_WIDTHS);

    /**
     * @param onChannelClick called when a channel name is clicked
     * @param urlOpener opens a URL in the browser
     */
    public ChannelsPanel(Consumer<ChannelStat> onChannelClick, Consumer<String> urlOpener)
    {
        super(new BorderLayout());

        table.addNameLinkColumn(ChannelTableModel.CHANNEL_COLUMN, (row, name) -> onChannelClick.accept(model.getStat(row)));
        table.addLinkColumn(ChannelTableModel.CHANNEL_URL_COLUMN, (row, url) -> urlOpener.accept(url));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scroll, BorderLayout.CENTER);
    }

    public void setChannels(List<ChannelStat> channels)
    {
        model.setStats(channels);
    }

    public int getChannelCount()
    {
        return table.getRowCount();
    }

    /** The channels in the order they are currently sorted in the table. */
    public List<ChannelStat> getVisibleChannels()
    {
        List<ChannelStat> channels = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++)
        {
            channels.add(model.getStat(table.convertRowIndexToModel(row)));
        }
        return channels;
    }
}
