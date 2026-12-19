package youtubestats;

import com.google.gson.Gson;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import youtubestats.model.*;

/**
 * Counts views per video from a YouTube Takeout watch-history.json.
 *
 * @author Użytkownik
 */
public class YOUTUBESTATS
{

    // Inclusive date range, interpreted in the system's time zone.
    private static final LocalDate START_DATE = LocalDate.parse("2026-01-01");
    private static final LocalDate END_DATE = LocalDate.parse("2026-12-31");

    private static final Path INPUT = Paths.get(
            ".temp", "Takeout", "YouTube and YouTube Music", "history", "watch-history.json");
            
    private static final Path OUTPUT = Paths.get("youtube_stats.csv");

    public static void main(String[] args) throws IOException
    {
        List<HistoryEntry> history;
        try (Reader reader = Files.newBufferedReader(INPUT, StandardCharsets.UTF_8))
        {
            history = List.of(new Gson().fromJson(reader, HistoryEntry[].class));
        }

        ZoneId zone = ZoneId.systemDefault();
        Map<String, VideoStat> stats = new HashMap<>();

        for (HistoryEntry e : history)
        {
            // Skip community posts ("Viewed ...") and ad impressions.
            if (e.getTitle() == null || !e.getTitle().startsWith("Watched ") || e.getTime() == null
                    || e.getDetails() != null)
            {
                continue;
            }

            LocalDate date = Instant.parse(e.getTime()).atZone(zone).toLocalDate();
            if (date.isBefore(START_DATE) || date.isAfter(END_DATE))
            {
                continue;
            }

            String title = e.getTitle().substring("Watched ".length());
            String channel = (e.getSubtitles() == null || e.getSubtitles().isEmpty())
                    ? "" : e.getSubtitles().get(0).getName();
            // Key on the video URL when there is one, so same-titled videos stay separate.
            String key = e.getTitleUrl() != null ? e.getTitleUrl() : title;

            stats.computeIfAbsent(key, k -> new VideoStat(title, channel)).addView();
        }

        List<VideoStat> sorted = new ArrayList<>(stats.values());
        sorted.sort(Comparator.comparingInt(VideoStat::getViews).reversed());

        try (BufferedWriter csv = Files.newBufferedWriter(OUTPUT, StandardCharsets.UTF_8))
        {
            csv.write("Title,Channel,Views");
            csv.newLine();
            for (VideoStat v : sorted)
            {
                csv.write(quote(v.getTitle()) + "," + quote(v.getChannel()) + "," + v.getViews());
                csv.newLine();
            }
        }

        System.out.println("Exported " + OUTPUT + " (UTF-8), " + sorted.size()
                + " videos from " + START_DATE + " to " + END_DATE);
    }

    private static String quote(String s)
    {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
