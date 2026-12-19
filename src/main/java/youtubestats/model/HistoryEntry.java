package youtubestats.model;

import java.util.List;

public class HistoryEntry
{
    private String title;
    private String titleUrl;
    private String time;
    private List<Subtitle> subtitles;
    private List<Subtitle> details; // e.g. "From Google Ads"

    public String getTitle()
    {
        return title;
    }

    public String getTitleUrl()
    {
        return titleUrl;
    }

    public String getTime()
    {
        return time;
    }

    public List<Subtitle> getSubtitles()
    {
        return subtitles;
    }

    public List<Subtitle> getDetails()
    {
        return details;
    }
}
