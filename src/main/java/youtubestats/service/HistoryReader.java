package youtubestats.service;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import youtubestats.model.HistoryEntry;

/** Reads a YouTube Takeout watch-history.json. */
public class HistoryReader
{
    public List<HistoryEntry> read(Path file) throws IOException
    {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8))
        {
            HistoryEntry[] entries = new Gson().fromJson(reader, HistoryEntry[].class);
            return entries == null ? List.of() : List.of(entries);
        }
        catch (JsonParseException e)
        {
            throw new IOException("Not a valid watch-history.json: " + e.getMessage(), e);
        }
    }
}
