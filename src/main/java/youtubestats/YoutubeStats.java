package youtubestats;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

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
            try
            {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
            catch (Exception e)
            {
                // keep the default look and feel
            }
            new MainWindow().setVisible(true);
        });
    }
}
