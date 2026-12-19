package main.java.youtubestats;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 *
 * @author Użytkownik
 */
public class YOUTUBESTATS {

    public static void main(String[] args) throws IOException {

        int howManyViewsToConsider = 11000; // 14200 for 2024, 11000 for 2025 - to be replaced for precise date interval

        // --- Read JSON as UTF-8 ---
        String json = new String(
                Files.readAllBytes(Paths.get(
                        ".temp\\Takeout\\YouTube and YouTube Music\\history\\watch-history.json")),
                StandardCharsets.UTF_8
        );

        // Replace some broken characters
        json = json.replace("\\\"", "");
        json = json.replace("\\u0027", "'");
        json = json.replace("\\u0026", "&");

        String[] jar = json.split("\"");

        String[] allvids = new String[jar.length / 8];
        int vidCount = 0;

        for (int i = 0; i < jar.length - 2; i++) {
            if (jar[i].equals("title")) {
                allvids[vidCount++] = jar[i + 2].replaceFirst("Watched ", "");
            }
        }

        String[] uniqVids = new String[vidCount];
        int[] viewCount = new int[vidCount];

        int uniqCount = 0;
        int j;

        for (int i = 0; i < vidCount && i < howManyViewsToConsider; i++) {
            j = 0;
            while (j < uniqCount && !allvids[i].equals(uniqVids[j])) {
                j++;
            }
            if (j == uniqCount) {
                uniqVids[j] = allvids[i];
                uniqCount++;
            }
            viewCount[j]++;
        }

        // --- Sort by view count (descending) ---
        int maxi, temp;
        String tempS;

        for (int i = 0; i < uniqCount - 1; i++) {
            maxi = i;
            for (int k = i + 1; k < uniqCount; k++) {
                if (viewCount[k] > viewCount[maxi]) {
                    maxi = k;
                }
            }

            tempS = uniqVids[i];
            temp = viewCount[i];
            uniqVids[i] = uniqVids[maxi];
            viewCount[i] = viewCount[maxi];
            uniqVids[maxi] = tempS;
            viewCount[maxi] = temp;
        }

        // --- Write UTF-8 CSV ---
        BufferedWriter csv = Files.newBufferedWriter(
                Paths.get("youtube_stats.csv"),
                StandardCharsets.UTF_8
        );

        csv.write("Title,Views");
        csv.newLine();

        for (int i = 0; i < uniqCount; i++) {
            String title = uniqVids[i].replace("\"", "\"\"");
            csv.write("\"" + title + "\"," + viewCount[i]);
            csv.newLine();
        }

        csv.close();

        System.out.println("Exported youtube_stats.csv (UTF-8)");
    }
}
