# Exporting your YouTube watch history

The app reads the watch history that Google lets you download through [Google Takeout](https://takeout.google.com). You only need the YouTube **history**, in **JSON** format.

## 1. Select YouTube data

1. Open [takeout.google.com](https://takeout.google.com) and sign in.
2. Click **Deselect all**, then scroll down and tick **YouTube and YouTube Music**.

![Selecting YouTube and YouTube Music in Google Takeout](screenshots/Screenshot%202026-12-19%20095243.png)

## 2. Include only the history

Click **1 type selected** under YouTube and YouTube Music, untick everything except **history**, and click **OK**.

![Choosing only "history" as the content to export](screenshots/Screenshot%202026-12-19%20095312.png)

## 3. Set the format to JSON

Click **JSON format** (next to "1 type selected"). In the list, find **history** and make sure its format is **JSON**, then click **OK**.

![Setting the history format to JSON](screenshots/Screenshot%202026-12-19%20095302.png)

## 4. Create the export

Click **Next step**, then choose how you want to receive the data. The defaults are fine: send a download link via email, export once, `.zip`.

Click **Create export**.

![Choosing the destination, frequency and file type](screenshots/Screenshot%202026-12-19%20095352.png)

## 5. Download and extract

Google emails you a download link once the export is ready, which can take anywhere from a few minutes to a few hours depending on how much history you have. The link works for one week.

Extract the downloaded `.zip`. The file you need is:

```
Takeout/YouTube and YouTube Music/history/watch-history.json
```

(The folder names may be translated if your Google account uses another language.)

> **Note:** The export only contains history that YouTube was recording. If you had watch history paused or have deleted it, those views won't be there.
