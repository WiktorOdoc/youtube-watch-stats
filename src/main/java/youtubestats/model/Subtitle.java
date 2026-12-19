package youtubestats.model;

// --- JSON model (only the fields we need; Gson ignores the rest) ---
public class Subtitle
{
    private String name;
    private String url;

    public String getName()
    {
        return name;
    }

    public String getUrl()
    {
        return url;
    }
}
