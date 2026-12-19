package youtubestats.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import youtubestats.model.HistoryEntry;
import youtubestats.model.Subtitle;
import youtubestats.model.VideoStat;

/** Counts views per video within a date range. */
public class StatsCalculator
{
    private static final String WATCHED_PREFIX = "Watched ";

    private final ZoneId zone;

    public StatsCalculator()
    {
        this(ZoneId.systemDefault());
    }

    public StatsCalculator(ZoneId zone)
    {
        this.zone = zone;
    }

    /**
     * @param start first day to count (inclusive)
     * @param end last day to count (inclusive)
     * @return the videos watched in the range, most viewed first
     */
    public List<VideoStat> calculate(List<HistoryEntry> history, LocalDate start, LocalDate end)
    {
        Map<String, VideoStat> stats = new HashMap<>();

        for (HistoryEntry e : history)
        {
            // Skip community posts ("Viewed ...") and ad impressions.
            if (e.getTitle() == null || !e.getTitle().startsWith(WATCHED_PREFIX) || e.getTime() == null
                    || e.getDetails() != null)
            {
                continue;
            }

            LocalDate date = Instant.parse(e.getTime()).atZone(zone).toLocalDate();
            if (date.isBefore(start) || date.isAfter(end))
            {
                continue;
            }

            String title = e.getTitle().substring(WATCHED_PREFIX.length());
            Subtitle channel = (e.getSubtitles() == null || e.getSubtitles().isEmpty())
                    ? null : e.getSubtitles().get(0);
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
        return sorted;
    }
}
