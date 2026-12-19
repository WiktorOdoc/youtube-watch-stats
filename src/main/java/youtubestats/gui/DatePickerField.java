package youtubestats.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** A date text field (yyyy-MM-dd) with a button that opens a calendar to fill it in. */
public class DatePickerField extends JPanel
{
    private static final Color INVALID_BACKGROUND = new Color(255, 215, 215);

    private final JTextField textField = new JTextField(9);
    private final JButton pickButton = new JButton("...");
    private final CalendarPopup popup = new CalendarPopup(this::setDate);
    private final Color validBackground = textField.getBackground();
    private final List<Runnable> listeners = new ArrayList<>();

    public DatePickerField()
    {
        super(new BorderLayout(2, 0));

        pickButton.setToolTipText("Pick a date");
        pickButton.setFocusable(false);
        pickButton.addActionListener(e -> popup.showBelow(pickButton, getDate().orElse(null)));

        textField.setToolTipText("yyyy-MM-dd");
        textField.getDocument().addDocumentListener(new DocumentListener()
        {
            @Override
            public void insertUpdate(DocumentEvent e)
            {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent e)
            {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent e)
            {
                changed();
            }
        });

        add(textField, BorderLayout.CENTER);
        add(pickButton, BorderLayout.EAST);
    }

    /** The entered date, or empty if the text is not a valid yyyy-MM-dd date. */
    public Optional<LocalDate> getDate()
    {
        try
        {
            return Optional.of(LocalDate.parse(textField.getText().trim()));
        }
        catch (DateTimeParseException e)
        {
            return Optional.empty();
        }
    }

    public void setDate(LocalDate date)
    {
        textField.setText(date.toString());
    }

    /** Called whenever the text changes (typed or picked). */
    public void addChangeListener(Runnable listener)
    {
        listeners.add(listener);
    }

    private void changed()
    {
        textField.setBackground(getDate().isPresent() ? validBackground : INVALID_BACKGROUND);
        for (Runnable listener : listeners)
        {
            listener.run();
        }
    }
}
