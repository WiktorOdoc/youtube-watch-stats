package youtubestats.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** One channel: its total views and the videos of it that were watched, most viewed first. */
public class ChannelStat
{
    // Field order is also the order of the fields in the JSON export.
    private final String name;
    private final int views;
    private final int videoCount;
    private final String url;
    private final List<VideoStat> videos;

    public ChannelStat(String name, String url, List<VideoStat> videos)
    {
        List<VideoStat> sorted = new ArrayList<>(videos);
        sorted.sort(Comparator.comparingInt(VideoStat::getViews).reversed());

        this.name = name;
        this.url = url;
        this.videos = List.copyOf(sorted);
        this.videoCount = sorted.size();
        this.views = sorted.stream().mapToInt(VideoStat::getViews).sum();
    }

    public String getName()
    {
        return name;
    }

    public int getViews()
    {
        return views;
    }

    public int getVideoCount()
    {
        return videoCount;
    }

    public String getUrl()
    {
        return url;
    }

    /** All videos of the channel, most viewed first. */
    public List<VideoStat> getVideos()
    {
        return videos;
    }

    public VideoStat getMostViewedVideo()
    {
        return videos.get(0);
    }
}
