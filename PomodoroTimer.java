import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Random;
import javax.sound.sampled.*;
import javax.swing.text.JTextComponent;

public class PomodoroTimer extends JFrame {
    private JLabel timeLabel, sessionLabel, quoteLabel;
    private JButton startButton, resetButton, toggleModeButton, applyButton;
    private JTextField focusInput, breakInput;
    private Timer timer;
    private int timeLeft;
    private boolean isFocusMode = true;
    private boolean isDarkMode = false;
    private int sessionCount = 0;

    private String[] quotes = {
        "Stay focused. You're doing great!",
        "One task at a time.",
        "Your future self will thank you.",
        "Keep pushing forward!",
        "Discipline beats motivation.",
        "Small steps lead to big results."
    };

    public PomodoroTimer() {
        setTitle("Ultimate Pomodoro Timer");
        setSize(400, 350);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        
        timeLabel = new JLabel("", SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.BOLD, 40));
        add(timeLabel, BorderLayout.NORTH);

        
        JPanel buttonPanel = new JPanel();
        startButton = new JButton("Start");
        resetButton = new JButton("Reset");
        toggleModeButton = new JButton("Toggle Dark Mode");

        buttonPanel.add(startButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(toggleModeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        sessionLabel = new JLabel("Sessions Completed: 0", SwingConstants.CENTER);
        sessionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Focus (min):"));
        focusInput = new JTextField("25", 3);
        inputPanel.add(focusInput);
        inputPanel.add(new JLabel("Break (min):"));
        breakInput = new JTextField("5", 3);
        inputPanel.add(breakInput);
        applyButton = new JButton("Apply Time");
        inputPanel.add(applyButton);

        
        quoteLabel = new JLabel(randomQuote(), SwingConstants.CENTER);
        quoteLabel.setFont(new Font("Serif", Font.ITALIC, 14));
        quoteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(sessionLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(inputPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(quoteLabel);

        add(centerPanel, BorderLayout.CENTER);

        
        setMode(true); 

        timer = new Timer(1000, e -> {
            if (timeLeft > 0) {
                timeLeft--;
                timeLabel.setText(formatTime(timeLeft));
            } else {
                timer.stop();
                playSound("alert.wav");

                if (isFocusMode) {
                    sessionCount++;
                    sessionLabel.setText("Sessions Completed: " + sessionCount);
                    JOptionPane.showMessageDialog(this, "Focus session over! Take a break.");
                    setMode(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Break over! Back to focus.");
                    setMode(true);
                }

                quoteLabel.setText(randomQuote());
                timer.start();
            }
        });

        
        startButton.addActionListener(e -> timer.start());

        resetButton.addActionListener(e -> {
            timer.stop();
            setMode(true);
            sessionCount = 0;
            sessionLabel.setText("Sessions Completed: 0");
        });

        toggleModeButton.addActionListener(e -> {
            isDarkMode = !isDarkMode;
            updateTheme();
        });

        applyButton.addActionListener(e -> {
            timer.stop();
            setMode(true); 
        });

        setVisible(true);
    }

    private void setMode(boolean focus) {
        isFocusMode = focus;

        int focusMin = parseInput(focusInput.getText(), 25);
        int breakMin = parseInput(breakInput.getText(), 5);

        timeLeft = focus ? focusMin * 60 : breakMin * 60;
        timeLabel.setText(formatTime(timeLeft));
        updateTheme();
    }

    private int parseInput(String text, int defaultVal) {
        try {
            int val = Integer.parseInt(text);
            return val > 0 ? val : defaultVal;
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private void updateTheme() {
        Color bg = isDarkMode ? Color.DARK_GRAY : (isFocusMode ? Color.decode("#DFFFD6") : Color.decode("#D6ECFF"));
        Color fg = isDarkMode ? Color.WHITE : Color.BLACK;

        applyTheme(getContentPane(), bg, fg);
    }

    private void applyTheme(Component component, Color bg, Color fg) {
        if (component instanceof JComponent jc) {
            if (jc instanceof JPanel) {
                jc.setOpaque(true);
            }
        }

        component.setBackground(bg);

        if (component instanceof JLabel label) {
            label.setForeground(fg);
        } else if (component instanceof AbstractButton button) {
            button.setForeground(fg);
            button.setBackground(bg);
        } else if (component instanceof JTextComponent textComponent) {
            textComponent.setForeground(fg);
            textComponent.setBackground(bg);
            textComponent.setCaretColor(fg);
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                applyTheme(child, bg, fg);
            }
        }
    }

    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    private String randomQuote() {
        Random rand = new Random();
        return quotes[rand.nextInt(quotes.length)];
    }

    private void playSound(String filename) {
        File soundFile = new File(filename);
        if (!soundFile.exists()) {
            Toolkit.getDefaultToolkit().beep();
            return;
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PomodoroTimer::new);
    }
}
  