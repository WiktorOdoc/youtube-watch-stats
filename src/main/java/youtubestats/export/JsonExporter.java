package youtubestats.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import youtubestats.model.VideoStat;

public class JsonExporter implements StatsExporter
{
    @Override
    public String getExtension()
    {
        return "json";
    }

    @Override
    public String getDescription()
    {
        return "JSON files (*.json)";
    }

    @Override
    public void export(List<VideoStat> stats, Path target) throws IOException
    {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try (Writer json = Files.newBufferedWriter(target, StandardCharsets.UTF_8))
        {
            gson.toJson(stats, json);
        }
    }
}
