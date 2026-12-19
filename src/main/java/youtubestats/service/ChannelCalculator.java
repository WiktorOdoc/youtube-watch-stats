package youtubestats.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import youtubestats.model.ChannelStat;
import youtubestats.model.VideoStat;

/** Groups videos by channel. */
public class ChannelCalculator
{
    public static final String UNKNOWN_CHANNEL = "(unknown)";

    /** Identifies the channel of a video: its URL, else its name. */
    public static String channelKey(VideoStat video)
    {
        return !video.getChannelUrl().isEmpty() ? video.getChannelUrl() : "name:" + video.getChannel();
    }

    /** @return the channels, most viewed first */
    public List<ChannelStat> calculate(List<VideoStat> videos)
    {
        // Newest first, so the first name / URL found for a channel is its latest.
        List<VideoStat> newestFirst = new ArrayList<>(videos);
        newestFirst.sort(Comparator.comparing(VideoStat::getLastWatched).reversed());

        // Group by channel URL (so a renamed channel stays one), else by name.
        Map<String, List<VideoStat>> groups = new LinkedHashMap<>();
        for (VideoStat v : newestFirst)
        {
            String key = channelKey(v);
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(v);
        }

        List<ChannelStat> channels = new ArrayList<>();
        for (List<VideoStat> group : groups.values())
        {
            String name = group.stream().map(VideoStat::getChannel).filter(n -> !n.isEmpty())
                    .findFirst().orElse(UNKNOWN_CHANNEL);
            String url = group.stream().map(VideoStat::getChannelUrl).filter(u -> !u.isEmpty())
                    .findFirst().orElse("");
            channels.add(new ChannelStat(name, url, group));
        }

        channels.sort(Comparator.comparingInt(ChannelStat::getViews).reversed());
        return channels;
    }
}
