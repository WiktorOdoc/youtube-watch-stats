package youtubestats;

import javax.swing.SwingUtilities;

import youtubestats.gui.Appearance;
import youtubestats.gui.MainWindow;

/**
 * Counts views per video from a YouTube Takeout watch-history.json.
 *
 * @author Użytkownik
 */
public class YoutubeStats
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            Appearance.apply();
            new MainWindow().setVisible(true);
        });
    }
}
