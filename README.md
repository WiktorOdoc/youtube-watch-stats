# Youtube watch statistics

Count video / music views from your youtube history export.

A small desktop app. Pick your `watch-history.json`, choose a date range, and it lists every video you watched in that range with its channel and view count, most viewed first. The list can be exported to CSV or JSON.

Community posts and ad impressions that show up in the history are ignored.

## Getting your data

How to export your youtube history? See [docs/EXPORT.md](docs/EXPORT.md).

## Requirements

- JDK 22 or newer
- [Maven](https://maven.apache.org/)

## Build and run

```
mvn package
mvn exec:java
```

`mvn package` builds the jar into `target/`; `mvn exec:java` runs the app directly from the sources.

### Running the jar

`mvn package` produces a self-contained jar (Gson is bundled), so it only needs a Java runtime (JDK/JRE 22 or newer) to run. You can copy it anywhere:

```
java -jar target/youtube-stats-1.0.jar
```

## Using the app

1. **File:** By default the app looks for `watch-history.json` in the same folder as the jar. Use **Browse...** to pick a different file.
2. **Dates:** Type the start and end date (`yyyy-MM-dd`) or use the **...** button next to a field to pick them in a calendar. **Current year** fills in 1 January to 31 December of this year. A notice appears under the fields if a date is invalid.
3. **Show:** Lists the videos in the table (video, channel, views, video URL, channel URL). Click a column header to sort by it.
4. **Export...:** Saves the list as CSV or JSON, in the order it is currently sorted in the table. Choose the format with the file type in the save dialog or by typing the extension.

## Limitations

The numbers are based on YouTube's watch history, so they are an approximation:

- Watching the same video again within roughly a day updates the existing entry instead of adding a new one, so it counts as one view.
- The same song uploaded in several places (e.g. the artist's channel and the auto-generated "Topic" channel) is counted as separate videos.
- Watch time isn't recorded, so a 1 second view counts the same as watching the whole video.
