import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Swing frontend: updates the strength meter as the user types. */
public final class PasswordCheckerApp extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 440;

    private final JPasswordField passwordField = new JPasswordField();
    private final Ui.Meter meter = new Ui.Meter(PasswordEvaluator.MAX_SCORE);
    private final JLabel strengthLabel = Ui.label(" ", Font.BOLD, 18, Ui.MUTED);
    private final JLabel scoreLabel = Ui.label(" ", Font.PLAIN, 13, Ui.MUTED);
    private final JLabel lengthRule = ruleLabel(
            "At least " + PasswordEvaluator.MIN_LENGTH + " characters ("
                    + PasswordEvaluator.LONG_LENGTH + "+ earns a bonus)");
    private final JLabel uppercaseRule = ruleLabel("Contains an uppercase letter");
    private final JLabel numberRule = ruleLabel("Contains a number");
    private final JLabel specialRule = ruleLabel("Contains a special character");

    public PasswordCheckerApp() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Ui.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        addRow(this, header(), 20);
        addRow(this, inputCard(), 16);
        addRow(this, resultCard(), 0);
        refresh();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(WIDTH, super.getPreferredSize().height);
    }

    private static JComponent header() {
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        addRow(text, Ui.label("PASSWORD STRENGTH CHECKER", Font.BOLD, 20, Ui.YELLOW), 2);
        addRow(text, Ui.label("// type a password to see how strong it is", Font.PLAIN, 13, Ui.CYAN), 0);

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.add(new JLabel(new Ui.LockIcon()), BorderLayout.WEST);
        header.add(text);
        return header;
    }

    private JComponent inputCard() {
        Ui.Card card = new Ui.Card(12, 16);
        card.setLayout(new BorderLayout(10, 0));

        passwordField.setFont(Ui.font(Font.PLAIN, 17));
        passwordField.setOpaque(false);
        passwordField.setForeground(Ui.TEXT);
        passwordField.setCaretColor(Ui.TEXT);
        passwordField.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        passwordField.getAccessibleContext().setAccessibleName("Password");
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                card.setOutline(Ui.YELLOW);
            }

            @Override
            public void focusLost(FocusEvent e) {
                card.setOutline(Ui.TRACK);
            }
        });
        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });

        card.add(passwordField);
        card.add(showButton(), BorderLayout.EAST);
        return card;
    }

    private JToggleButton showButton() {
        char echoChar = passwordField.getEchoChar();
        JToggleButton button = new JToggleButton("SHOW");
        button.setFont(Ui.font(Font.BOLD, 13));
        button.setForeground(Ui.CYAN);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 0));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            passwordField.setEchoChar(button.isSelected() ? (char) 0 : echoChar);
            button.setText(button.isSelected() ? "HIDE" : "SHOW");
        });
        return button;
    }

    private JComponent resultCard() {
        Ui.Card card = new Ui.Card(18, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel summary = new JPanel(new BorderLayout());
        summary.setOpaque(false);
        summary.add(strengthLabel, BorderLayout.WEST);
        summary.add(scoreLabel, BorderLayout.EAST);

        addRow(card, summary, 10);
        addRow(card, meter, 18);
        addRow(card, lengthRule, 10);
        addRow(card, uppercaseRule, 10);
        addRow(card, numberRule, 10);
        addRow(card, specialRule, 0);
        return card;
    }

    private static JLabel ruleLabel(String text) {
        JLabel label = Ui.label(text, Font.PLAIN, 14, Ui.MUTED);
        label.setIcon(new Ui.CheckIcon(false));
        label.setIconTextGap(10);
        return label;
    }

    private static void addRow(JPanel panel, JComponent component, int gapBelow) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        panel.add(component);
        panel.add(Box.createVerticalStrut(gapBelow));
    }

    private void refresh() {
        char[] password = passwordField.getPassword();
        PasswordEvaluator.Result result = PasswordEvaluator.evaluate(password);
        Arrays.fill(password, '\0');

        boolean empty = result.strength() == PasswordEvaluator.Strength.EMPTY;
        Color color = colorFor(result.strength());
        // any typed password lights at least one segment
        meter.show(empty ? 0 : Math.max(1, result.score()), color);
        strengthLabel.setText(result.strength().label().toUpperCase(Locale.ROOT));
        strengthLabel.setForeground(color);
        scoreLabel.setText("SCORE " + result.score() + " / " + PasswordEvaluator.MAX_SCORE);

        showRule(lengthRule, result.hasMinLength());
        showRule(uppercaseRule, result.hasUppercase());
        showRule(numberRule, result.hasNumber());
        showRule(specialRule, result.hasSpecial());
    }

    private static void showRule(JLabel label, boolean met) {
        label.setIcon(new Ui.CheckIcon(met));
        label.setForeground(met ? Ui.TEXT : Ui.MUTED);
    }

    private static Color colorFor(PasswordEvaluator.Strength strength) {
        return switch (strength) {
            case EMPTY -> Ui.MUTED;
            case WEAK -> Ui.RED;
            case MEDIUM -> Ui.ORANGE;
            case STRONG -> Ui.YELLOW;
            case VERY_STRONG -> Ui.CYAN;
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Password Strength Checker");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new PasswordCheckerApp());
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
