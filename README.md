# Youtube watch statistics

Count video / music / channel views from your Youtube history export.

A small desktop app. Pick your `watch-history.json` file, choose a date range, and it lists every video you watched in that range with its channel and view count, most viewed first. The list can be exported to CSV or JSON.

Community posts, ad impressions and deleted videos that show up in the history are ignored.

## Getting your data

How to export your youtube history? See [docs/EXPORT.md](docs/EXPORT.md).

Note: if your export is in another language than English, you might have to replace all (using `CTRL+H`) instances of "{Watched in your language}: {Video title}" in your language to "Watched {Video title}"

## Requirements

- Java 22 or newer
- [Maven](https://maven.apache.org/) (only when building yourself)

## Build and run

```
mvn package
mvn exec:java
```

`mvn package` builds the jar into `target/`; `mvn exec:java` runs the app directly from the sources.

### Running the jar

`mvn package` produces a self-contained jar that you can run anywhere:

```
java -jar target/youtube-stats-1.0.jar
```

## Using the app

1. **File:** By default the app looks for `watch-history.json` in the same folder as the jar. Use **Browse...** to pick a different file.
2. **Dates:** Type the start and end date (`yyyy-MM-dd`) or use the **...** button next to a field to pick them in a calendar. You can also fill them with the **Current year** and **Whole history** preset buttons.
3. **Show:** Fills two tabs. **Videos** lists the videos (video name, channel, views). **Channels** groups them by channel (views, number of videos, most viewed video). Click a column header to sort by it.
4. **Channel details:** Click a channel name in either tab to open a window with that channel's totals and all its videos, most viewed first.
5. **Export...:** Saves the tab you are looking at as CSV or JSON, in the order it is currently sorted. Choose the format with the file type in the save dialog or by typing the extension. In the JSON export of channels, each channel contains its videos.

## Limitations

The numbers are based on YouTube's watch history, so they are an approximation:

- Watching the same video again within roughly a day updates the existing entry instead of adding a new one, so it still counts as one view.
- The same song uploaded in several places (e.g. the artist's channel and the auto-generated "Topic" channel) is counted as separate videos and separate channels.
- Watch time isn't recorded, so a 1 second view counts the same as watching the whole video.
