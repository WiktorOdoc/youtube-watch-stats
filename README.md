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
2. **Dates:** Type the start and end date (`yyyy-MM-dd`) or use the **...** button next to a field to pick them in a calendar. **Current year** fills in 1 January to 31 December of this year, and **Whole history** fills in 1 January 2005 (before the first YouTube video) to today. A notice appears under the fields if a date is invalid.
3. **Show:** Fills two tabs. **Videos** lists the videos (video, channel, views, video URL). **Channels** groups them by channel (views, number of videos, most viewed video, channel URL). Click a column header to sort by it, and click a cell to select it (Ctrl+C copies it). URLs are links that open in your browser.
4. **Channel details:** Click a channel name (shown in bold) in either tab to open a window with that channel's totals and all its videos, most viewed first.
5. **Export...:** Saves the tab you are looking at as CSV or JSON, in the order it is currently sorted. Choose the format with the file type in the save dialog or by typing the extension. In the JSON export of channels, each channel contains its videos.

## Limitations

The numbers are based on YouTube's watch history, so they are an approximation:

- Watching the same video again within roughly a day updates the existing entry instead of adding a new one, so it counts as one view.
- The same song uploaded in several places (e.g. the artist's channel and the auto-generated "Topic" channel) is counted as separate videos.
- Watch time isn't recorded, so a 1 second view counts the same as watching the whole video.
