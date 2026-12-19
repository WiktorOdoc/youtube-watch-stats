package youtubestats.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

/** A small month calendar in a popup; clicking a day reports it and closes the popup. */
public class CalendarPopup extends JPopupMenu
{
    private final Consumer<LocalDate> onSelect;
    private final Locale locale = Locale.getDefault();
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));

    private YearMonth month = YearMonth.now();
    private LocalDate selected;

    public CalendarPopup(Consumer<LocalDate> onSelect)
    {
        this.onSelect = onSelect;

        JPanel header = new JPanel(new BorderLayout());
        JPanel previous = new JPanel(new GridLayout(1, 2, 2, 0));
        previous.add(navButton("<<", -12));
        previous.add(navButton("<", -1));
        JPanel next = new JPanel(new GridLayout(1, 2, 2, 0));
        next.add(navButton(">", 1));
        next.add(navButton(">>", 12));
        header.add(previous, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        setLayout(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(header, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
    }

    /** Shows the popup below the invoker, on the month of the given date (today if null). */
    public void showBelow(java.awt.Component invoker, LocalDate current)
    {
        selected = current;
        month = YearMonth.from(current != null ? current : LocalDate.now());
        rebuild();
        show(invoker, 0, invoker.getHeight());
    }

    private JButton navButton(String text, int months)
    {
        JButton button = new JButton(text);
        button.setMargin(new Insets(2, 6, 2, 6));
        button.setFocusable(false);
        button.addActionListener(e ->
        {
            month = month.plusMonths(months);
            rebuild();
        });
        return button;
    }

    private void rebuild()
    {
        grid.removeAll();
        monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, locale) + " " + month.getYear());

        DayOfWeek first = WeekFields.of(locale).getFirstDayOfWeek();
        for (int i = 0; i < 7; i++)
        {
            grid.add(new JLabel(first.plus(i).getDisplayName(TextStyle.SHORT, locale), SwingConstants.CENTER));
        }

        int offset = (month.atDay(1).getDayOfWeek().getValue() - first.getValue() + 7) % 7;
        for (int i = 0; i < offset; i++)
        {
            grid.add(new JLabel());
        }

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= month.lengthOfMonth(); day++)
        {
            LocalDate date = month.atDay(day);
            JButton button = new JButton(String.valueOf(day));
            button.setMargin(new Insets(2, 2, 2, 2));
            button.setFocusable(false);
            if (date.equals(selected))
            {
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            }
            if (date.equals(today))
            {
                button.setBorder(BorderFactory.createLineBorder(java.awt.Color.GRAY));
            }
            button.addActionListener(e ->
            {
                setVisible(false);
                onSelect.accept(date);
            });
            grid.add(button);
        }

        revalidate();
        repaint();
        pack();
    }
}
