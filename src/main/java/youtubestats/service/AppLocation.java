package youtubestats.service;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Knows where the app lives, to find the default watch history file. */
public final class AppLocation
{
    private static final String DEFAULT_FILE_NAME = "watch-history.json";

    private AppLocation()
    {
    }

    /** watch-history.json next to the jar (or in the working directory when not run from a jar). */
    public static Path defaultHistoryFile()
    {
        return directory().resolve(DEFAULT_FILE_NAME);
    }

    private static Path directory()
    {
        try
        {
            Path location = Paths.get(AppLocation.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(location))
            {
                return location.toAbsolutePath().getParent();
            }
        }
        catch (URISyntaxException | RuntimeException e)
        {
            // fall through to the working directory
        }
        return Paths.get("").toAbsolutePath();
    }
}
