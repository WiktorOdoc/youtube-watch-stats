package youtubestats.model;

/** One unique video and how many times it was watched in the range. */
public class VideoStat
{
    private final String title;
    private final String url;
    private final String channel;
    private final String channelUrl;
    private int views;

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

    public String getUrl()
    {
        return url;
    }

    public String getChannel()
    {
        return channel;
    }

    public String getChannelUrl()
    {
        return channelUrl;
    }

    public int getViews()
    {
        return views;
    }

    public void addView()
    {
        views++;
    }
}
