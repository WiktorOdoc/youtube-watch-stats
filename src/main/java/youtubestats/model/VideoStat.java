package youtubestats.model;

import java.time.Instant;

/** One unique video and how many times it was watched in the range. */
public class VideoStat
{
    // Field order is also the order of the fields in the JSON export.
    private final String title;
    private final String channel;
    private int views;
    private final String url;
    private final String channelUrl;
    private final transient Instant lastWatched; // not exported

    public VideoStat(String title, String url, String channel, String channelUrl, Instant lastWatched)
    {
        this.title = title;
        this.url = url;
        this.channel = channel;
        this.channelUrl = channelUrl;
        this.lastWatched = lastWatched;
    }

    public String getTitle()
    {
        return title;
    }

    public String getChannel()
    {
        return channel;
    }

    public int getViews()
    {
        return views;
    }

    public String getUrl()
    {
        return url;
    }

    public String getChannelUrl()
    {
        return channelUrl;
    }

    /** When the video was last watched in the counted range. */
    public Instant getLastWatched()
    {
        return lastWatched;
    }

    public void addView()
    {
        views++;
    }
}
