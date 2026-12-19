package youtubestats.model;

/** One unique video and how many times it was watched in the range. */
public class VideoStat
{
    // Field order is also the order of the fields in the JSON export.
    private final String title;
    private final String channel;
    private int views;
    private final String url;
    private final String channelUrl;

    public VideoStat(String title, String url, String channel, String channelUrl)
    {
        this.title = title;
        this.url = url;
        this.channel = channel;
        this.channelUrl = channelUrl;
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

    public void addView()
    {
        views++;
    }
}
