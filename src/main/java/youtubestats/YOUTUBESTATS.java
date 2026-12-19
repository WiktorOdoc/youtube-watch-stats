package youtubestats;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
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

    private static final boolean EXPORT_JSON = false;

    private static final Path INPUT = Paths.get("watch-history.json");

    private static final Path OUTPUT = Paths.get(EXPORT_JSON ? "youtube_stats.json" : "youtube_stats.csv");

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
            Subtitle channel = (e.getSubtitles() == null || e.getSubtitles().isEmpty()) ? null : e.getSubtitles().get(0);
            String channelName = (channel == null || channel.getName() == null) ? "" : channel.getName();
            String channelUrl = (channel == null || channel.getUrl() == null) ? "" : channel.getUrl();
            String url = e.getTitleUrl() != null ? e.getTitleUrl() : "";

            // Group by video URL, so a renamed video / channel is still counted as one.
            // The history is newest-first, so the first entry seen holds the latest names.
            // Entries without a URL fall back to the title.
            String key = url.isEmpty() ? title : url;

            stats.computeIfAbsent(key, k -> new VideoStat(title, url, channelName, channelUrl)).addView();
        }

        List<VideoStat> sorted = new ArrayList<>(stats.values());
        sorted.sort(Comparator.comparingInt(VideoStat::getViews).reversed());

        if (EXPORT_JSON)
        {
            writeJson(sorted);
        }
        else
        {
            writeCsv(sorted);
        }

        System.out.println("Exported " + OUTPUT + " (UTF-8), " + sorted.size()
                + " videos from " + START_DATE + " to " + END_DATE);
    }

    private static void writeJson(List<VideoStat> stats) throws IOException
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try (Writer json = Files.newBufferedWriter(OUTPUT, StandardCharsets.UTF_8))
        {
            gson.toJson(stats, json);
        }
    }

    private static void writeCsv(List<VideoStat> stats) throws IOException
    {
        try (BufferedWriter csv = Files.newBufferedWriter(OUTPUT, StandardCharsets.UTF_8))
        {
            csv.write("Title,Url,Channel,ChannelUrl,Views");
            csv.newLine();
            for (VideoStat v : stats)
            {
                csv.write(quote(v.getTitle()) + "," + quote(v.getUrl()) + ","
                        + quote(v.getChannel()) + "," + quote(v.getChannelUrl()) + "," + v.getViews());
                csv.newLine();
            }
        }
    }

    private static String quote(String s)
    {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
