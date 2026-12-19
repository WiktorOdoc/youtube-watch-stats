package youtubestats.export;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import youtubestats.model.ChannelStat;
import youtubestats.model.VideoStat;

public class CsvExporter implements StatsExporter
{
    @Override
    public String getExtension()
    {
        return "csv";
    }

    @Override
    public String getDescription()
    {
        return "CSV files (*.csv)";
    }

    @Override
    public void exportVideos(List<VideoStat> stats, Path target) throws IOException
    {
        try (BufferedWriter csv = Files.newBufferedWriter(target, StandardCharsets.UTF_8))
        {
            csv.write("Title,Channel,Views,Url,ChannelUrl");
            csv.newLine();
            for (VideoStat v : stats)
            {
                csv.write(quote(v.getTitle()) + "," + quote(v.getChannel()) + "," + v.getViews() + ","
                        + quote(v.getUrl()) + "," + quote(v.getChannelUrl()));
                csv.newLine();
            }
        }
    }

    @Override
    public void exportChannels(List<ChannelStat> stats, Path target) throws IOException
    {
        try (BufferedWriter csv = Files.newBufferedWriter(target, StandardCharsets.UTF_8))
        {
            csv.write("Channel,Views,Videos,MostViewedVideo,MostViewedVideoViews,ChannelUrl");
            csv.newLine();
            for (ChannelStat c : stats)
            {
                csv.write(quote(c.getName()) + "," + c.getViews() + "," + c.getVideoCount() + ","
                        + quote(c.getMostViewedVideo().getTitle()) + "," + c.getMostViewedVideo().getViews() + ","
                        + quote(c.getUrl()));
                csv.newLine();
            }
        }
    }

    private static String quote(String s)
    {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
