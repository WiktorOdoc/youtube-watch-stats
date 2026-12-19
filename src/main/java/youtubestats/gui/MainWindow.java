package youtubestats.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

import youtubestats.export.CsvExporter;
import youtubestats.export.JsonExporter;
import youtubestats.export.StatsExporter;
import youtubestats.model.HistoryEntry;
import youtubestats.model.VideoStat;
import youtubestats.service.AppLocation;
import youtubestats.service.HistoryReader;
import youtubestats.service.StatsCalculator;

/** The main window. Only deals with the UI; reading, counting and exporting is done by the service / export classes. */
public class MainWindow extends JFrame
{
    // Default date range shown when the app starts.
    private static final LocalDate DEFAULT_START = LocalDate.parse("2026-01-01");
    private static final LocalDate DEFAULT_END = LocalDate.parse("2026-12-31");

    private static final Color ERROR_COLOR = new Color(190, 0, 0);

    private final HistoryReader reader = new HistoryReader();
    private final StatsCalculator calculator = new StatsCalculator();
    private final List<StatsExporter> exporters = List.of(new CsvExporter(), new JsonExporter());

    private final JTextField fileField = new JTextField(AppLocation.defaultHistoryFile().toString(), 40);
    private final DatePickerField startField = new DatePickerField();
    private final DatePickerField endField = new DatePickerField();
    private final JLabel dateNoticeLabel = new JLabel(" ");
    private final JButton showButton = new JButton("Show");
    private final JButton exportButton = new JButton("Export...");
    private final JLabel statusLabel = new JLabel(" ");
    private final StatsTableModel tableModel = new StatsTableModel();
    private final JTable table = new JTable(tableModel);

    public MainWindow()
    {
        super("YouTube watch statistics");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        startField.setDate(DEFAULT_START);
        endField.setDate(DEFAULT_END);
        startField.addChangeListener(this::refreshDateNotice);
        endField.addChangeListener(this::refreshDateNotice);
        refreshDateNotice();

        exportButton.setEnabled(false);

        setSize(1100, 600);
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- layout

    private JPanel buildInputPanel()
    {
        JButton browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> browseForHistory());

        JButton currentYearButton = new JButton("Current year");
        currentYearButton.addActionListener(e -> setCurrentYear());

        showButton.addActionListener(e -> showStats());

        dateNoticeLabel.setForeground(ERROR_COLOR);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;

        // Row 0: file
        c.gridy = 0;
        c.gridx = 0;
        panel.add(new JLabel("Watch history file:"), c);
        c.gridx = 1;
        c.gridwidth = 6;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(fileField, c);
        c.gridx = 7;
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        panel.add(browseButton, c);

        // Row 1: dates
        c.gridy = 1;
        c.gridx = 0;
        panel.add(new JLabel("From:"), c);
        c.gridx = 1;
        panel.add(startField, c);
        c.gridx = 2;
        panel.add(new JLabel("To:"), c);
        c.gridx = 3;
        panel.add(endField, c);
        c.gridx = 4;
        panel.add(currentYearButton, c);
        c.gridx = 5;
        panel.add(showButton, c);

        // Row 2: date notice
        c.gridy = 2;
        c.gridx = 0;
        c.gridwidth = 8;
        panel.add(dateNoticeLabel, c);

        return panel;
    }

    private JScrollPane buildTable()
    {
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(380);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);
        table.getColumnModel().getColumn(4).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        return scroll;
    }

    private JPanel buildBottomPanel()
    {
        exportButton.addActionListener(e -> exportStats());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(exportButton);

        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    // ---------------------------------------------------------------- dates

    private void setCurrentYear()
    {
        int year = LocalDate.now().getYear();
        startField.setDate(LocalDate.of(year, 1, 1));
        endField.setDate(LocalDate.of(year, 12, 31));
    }

    /** Shows a notice under the date fields if the dates are wrong, and disables Show until they are fine. */
    private void refreshDateNotice()
    {
        String notice = null;
        if (startField.getDate().isEmpty())
        {
            notice = "The start date is not a valid date. Use the format yyyy-MM-dd, e.g. 2026-01-31.";
        }
        else if (endField.getDate().isEmpty())
        {
            notice = "The end date is not a valid date. Use the format yyyy-MM-dd, e.g. 2026-12-31.";
        }
        else if (startField.getDate().get().isAfter(endField.getDate().get()))
        {
            notice = "The start date must not be after the end date.";
        }

        dateNoticeLabel.setText(notice == null ? " " : notice);
        showButton.setEnabled(notice == null);
    }

    // ---------------------------------------------------------------- actions

    private void browseForHistory()
    {
        JFileChooser chooser = new JFileChooser(startDirectory(fileField.getText()));
        chooser.setDialogTitle("Select watch-history.json");
        chooser.setFileFilter(new FileNameExtensionFilter("JSON files (*.json)", "json"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            fileField.setText(chooser.getSelectedFile().toString());
        }
    }

    private void showStats()
    {
        Path file = Paths.get(fileField.getText().trim());
        if (!Files.isRegularFile(file))
        {
            setStatus("File not found: " + file, true);
            return;
        }

        LocalDate start = startField.getDate().get();
        LocalDate end = endField.getDate().get();

        showButton.setEnabled(false);
        exportButton.setEnabled(false);
        setStatus("Loading...", false);
        new LoadTask(file, start, end).execute();
    }

    private void exportStats()
    {
        JFileChooser chooser = new JFileChooser(startDirectory(fileField.getText()));
        chooser.setDialogTitle("Export statistics");
        chooser.setAcceptAllFileFilterUsed(false);
        for (StatsExporter exporter : exporters)
        {
            chooser.addChoosableFileFilter(new FileNameExtensionFilter(exporter.getDescription(), exporter.getExtension()));
        }
        chooser.setSelectedFile(Paths.get("youtube_stats").toFile());

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        // The format follows the extension typed by the user, otherwise the chosen filter.
        Path target = chooser.getSelectedFile().toPath();
        StatsExporter exporter = exporterFor(target.getFileName().toString());
        if (exporter == null)
        {
            FileNameExtensionFilter filter = (FileNameExtensionFilter) chooser.getFileFilter();
            exporter = exporterFor("." + filter.getExtensions()[0]);
            target = target.resolveSibling(target.getFileName() + "." + exporter.getExtension());
        }

        if (Files.exists(target) && JOptionPane.showConfirmDialog(this,
                target.getFileName() + " already exists. Overwrite it?", "Export",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            exporter.export(visibleStats(), target);
            setStatus("Exported " + table.getRowCount() + " videos to " + target, false);
        }
        catch (IOException e)
        {
            setStatus("Export failed: " + e.getMessage(), true);
        }
    }

    // ---------------------------------------------------------------- helpers

    private StatsExporter exporterFor(String fileName)
    {
        for (StatsExporter exporter : exporters)
        {
            if (fileName.toLowerCase().endsWith("." + exporter.getExtension()))
            {
                return exporter;
            }
        }
        return null;
    }

    /** The videos in the order they are currently sorted in the table. */
    private List<VideoStat> visibleStats()
    {
        List<VideoStat> stats = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++)
        {
            stats.add(tableModel.getStat(table.convertRowIndexToModel(row)));
        }
        return stats;
    }

    private static java.io.File startDirectory(String filePath)
    {
        try
        {
            Path parent = Paths.get(filePath.trim()).toAbsolutePath().getParent();
            if (parent != null && Files.isDirectory(parent))
            {
                return parent.toFile();
            }
        }
        catch (RuntimeException e)
        {
            // invalid path typed in the field: use the default directory
        }
        return null;
    }

    private void setStatus(String text, boolean error)
    {
        statusLabel.setForeground(error ? ERROR_COLOR : Color.DARK_GRAY);
        statusLabel.setText(text.isEmpty() ? " " : text);
    }

    /** Reads and counts in the background so the window doesn't freeze on a big history. */
    private class LoadTask extends SwingWorker<List<VideoStat>, Void>
    {
        private final Path file;
        private final LocalDate start;
        private final LocalDate end;

        LoadTask(Path file, LocalDate start, LocalDate end)
        {
            this.file = file;
            this.start = start;
            this.end = end;
        }

        @Override
        protected List<VideoStat> doInBackground() throws IOException
        {
            List<HistoryEntry> history = reader.read(file);
            return calculator.calculate(history, start, end);
        }

        @Override
        protected void done()
        {
            refreshDateNotice();
            try
            {
                List<VideoStat> stats = get();
                tableModel.setStats(stats);
                exportButton.setEnabled(!stats.isEmpty());

                int views = stats.stream().mapToInt(VideoStat::getViews).sum();
                setStatus(stats.size() + " videos, " + views + " views from " + start + " to " + end, false);
            }
            catch (ExecutionException e)
            {
                tableModel.setStats(List.of());
                setStatus("Could not read the file: " + e.getCause().getMessage(), true);
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
            }
        }
    }
}
