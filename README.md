# Youtube watch statistics

Count video / music views from your youtube history export.

Given your `watch-history.json`, the app counts how many times you watched each video within a date range and writes the result to `youtube_stats.csv`, sorted by view count. For every video the CSV has the title, the channel name and the number of views.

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

`mvn package` builds the jar into `target/`; `mvn exec:java` runs the app directly from the sources and writes `youtube_stats.csv` to the current directory.

### Running the jar

`mvn package` produces a self-contained jar (Gson is bundled), so it only needs a Java runtime (JDK/JRE 22 or newer) to run. Put your `watch-history.json` in the folder you run it from, then:

```
java -jar target/YOUTUBESTATS-1.0-SNAPSHOT.jar
```

The result is written to `youtube_stats.csv` in the same folder. You can copy the jar anywhere and run it the same way.

## Limitations

The numbers are based on YouTube's watch history, so they are an approximation:

- Watching the same video again within roughly a day updates the existing entry instead of adding a new one, so it counts as one view.
- The same song uploaded in several places (e.g. the artist's channel and the auto-generated "Topic" channel) is counted as separate videos.
- Watch time isn't recorded, so a 1 second view counts the same as watching the whole video.
