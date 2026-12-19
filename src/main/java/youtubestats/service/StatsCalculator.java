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
     * Counts every video watched in the range. Community posts, ads and deleted videos
     * (which the history only knows by their URL) are skipped.
     *
     * @param start first day to count (inclusive)
     * @param end last day to count (inclusive)
     * @return the videos watched in the range, most viewed first
     */
    public List<VideoStat> calculate(List<HistoryEntry> history, LocalDate start, LocalDate end)
    {
        List<Watch> watches = new ArrayList<>();
        for (HistoryEntry e : history)
        {
            if (isVideoView(e))
            {
                watches.add(new Watch(e, Instant.parse(e.getTime())));
            }
        }

        // Newest first, so the first entry seen for a video holds its latest title and channel name.
        // (The sort is stable, so entries with the same time keep their order from the file.)
        watches.sort(Comparator.comparing(Watch::time).reversed());

        Map<String, VideoStat> stats = new HashMap<>();
        for (Watch w : watches)
        {
            LocalDate date = w.time().atZone(zone).toLocalDate();
            if (date.isBefore(start) || date.isAfter(end))
            {
                continue;
            }

            HistoryEntry e = w.entry();
            String title = e.getTitle().substring(WATCHED_PREFIX.length());
            Subtitle channel = (e.getSubtitles() == null || e.getSubtitles().isEmpty())
                    ? null : e.getSubtitles().get(0);
            String channelName = (channel == null || channel.getName() == null) ? "" : channel.getName();
            String channelUrl = (channel == null || channel.getUrl() == null) ? "" : channel.getUrl();
            String url = e.getTitleUrl() != null ? e.getTitleUrl() : "";

            // Group by video URL, so a renamed video / channel is still counted as one.
            // Entries without a URL fall back to the title.
            String key = url.isEmpty() ? title : url;

            stats.computeIfAbsent(key, k -> new VideoStat(title, url, channelName, channelUrl, w.time())).addView();
        }

        List<VideoStat> sorted = new ArrayList<>(stats.values());
        sorted.sort(Comparator.comparingInt(VideoStat::getViews).reversed());
        return sorted;
    }

    /** A watched video: not a community post ("Viewed ..."), not an ad, and not a deleted video. */
    private static boolean isVideoView(HistoryEntry e)
    {
        if (e.getTitle() == null || !e.getTitle().startsWith(WATCHED_PREFIX) || e.getTime() == null
                || e.getDetails() != null)
        {
            return false;
        }

        // For deleted / unavailable videos the history has no title, so the URL is used as the title.
        String title = e.getTitle().substring(WATCHED_PREFIX.length());
        boolean titleIsUrl = title.equals(e.getTitleUrl())
                || title.startsWith("https://") || title.startsWith("http://");
        return !titleIsUrl;
    }

    private record Watch(HistoryEntry entry, Instant time)
    {
    }
}
