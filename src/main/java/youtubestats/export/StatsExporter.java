package youtubestats.export;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import youtubestats.model.VideoStat;

/** Writes video statistics to a file in one particular format. */
public interface StatsExporter
{
    /** File extension without the dot, e.g. "csv". */
    String getExtension();

    /** Human readable name, e.g. "CSV files". */
    String getDescription();

    void export(List<VideoStat> stats, Path target) throws IOException;
}
