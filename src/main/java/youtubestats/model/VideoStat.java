package youtubestats.model;

/** One unique video and how many times it was watched in the range. */
public class VideoStat
{
    private final String title;
    private final String channel;
    private int views;

    public VideoStat(String title, String channel)
    {
        this.title = title;
        this.channel = channel;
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

    public void addView()
    {
        views++;
    }
}
