package youtubestats.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import youtubestats.model.ChannelStat;

/** A window with the statistics of one channel and a list of its videos. It doesn't block the main window. */
public class ChannelDialog extends JDialog
{
    public ChannelDialog(Window owner, ChannelStat channel, Consumer<String> urlOpener)
    {
        super(owner, "Channel: " + channel.getName(), ModalityType.MODELESS);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel nameLabel = new JLabel(channel.getName());
        Font base = nameLabel.getFont();
        nameLabel.setFont(CjkFonts.adapt(base, channel.getName()).deriveFont(Font.BOLD, base.getSize2D() * 1.5f));

        JLabel summaryLabel = new JLabel(channel.getViews() + " views, " + channel.getVideoCount() + " "
                + (channel.getVideoCount() == 1 ? "video" : "videos"));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        header.add(left(nameLabel));
        header.add(left(summaryLabel));
        if (!channel.getUrl().isEmpty())
        {
            header.add(left(linkLabel(channel.getUrl(), urlOpener)));
        }

        StatsTable table = new StatsTable(new ChannelVideosTableModel(channel.getVideos()),
                ChannelVideosTableModel.COLUMN_WIDTHS);
        table.addLinkColumn(ChannelVideosTableModel.VIDEO_URL_COLUMN, (row, url) -> urlOpener.accept(url));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        setSize(1100, 650);
        setLocationRelativeTo(owner);
    }

    private static JLabel left(JLabel label)
    {
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private static JLabel linkLabel(String url, Consumer<String> urlOpener)
    {
        JLabel label = new JLabel(url);
        label.setForeground(new Color(0, 90, 200));
        label.setFont(label.getFont().deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {
                urlOpener.accept(url);
            }
        });
        return label;
    }
}
