import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GuiProject {
    public static void main(String[] args) {
        JFrame frame = new JFrame("My GUI Project");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 900);

        JPanel panel = new JPanel();
        frame.add(panel);
        placeComponents(panel);

        frame.setVisible(true);
    }

    private static void placeComponents(JPanel panel) {
        panel.setLayout(null);

        // --- Calculator area ---
        addCalculator(panel);
        // --- Music player area ---
        addMusicPlayer(panel);
    }

    // Adds a simple Music Player panel (controls + track label + volume).
    private static void addMusicPlayer(JPanel parent) {
        JPanel musicPanel = new JPanel(new BorderLayout(5,5));
        musicPanel.setBorder(BorderFactory.createTitledBorder("Music Player"));
        // place under the login area
        musicPanel.setBounds(10, 120, 200, 140);

        final JLabel trackLabel = new JLabel("No track");
        trackLabel.setHorizontalAlignment(SwingConstants.CENTER);
        musicPanel.add(trackLabel, BorderLayout.NORTH);

        // simple track list and state
        final String[] tracks = new String[]{"Track 1 - Chill", "Track 2 - Upbeat", "Track 3 - Acoustic"};
        final int[] idx = new int[]{0};
        final boolean[] playing = new boolean[]{false};

        // control buttons
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        JButton prev = new JButton("<<");
        JButton play = new JButton("Play");
        JButton pause = new JButton("Pause");
        JButton stop = new JButton("Stop");
        JButton next = new JButton(">>");

        controls.add(prev);
        controls.add(play);
        controls.add(pause);
        controls.add(stop);
        controls.add(next);

        // volume slider
        JSlider volume = new JSlider(0, 100, 60);
        volume.setMajorTickSpacing(25);
        volume.setPaintTicks(true);
        volume.setPaintLabels(false);

        musicPanel.add(controls, BorderLayout.CENTER);
        musicPanel.add(volume, BorderLayout.SOUTH);

        // helper to refresh label
        Runnable refresh = () -> {
            String base = tracks[idx[0] % tracks.length];
            String state = playing[0] ? "Playing: " : "Stopped: ";
            trackLabel.setText(state + base + " (vol=" + volume.getValue() + "%)");
        };

        prev.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                idx[0] = (idx[0] - 1 + tracks.length) % tracks.length;
                playing[0] = false;
                refresh.run();
            }
        });
        next.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                idx[0] = (idx[0] + 1) % tracks.length;
                playing[0] = false;
                refresh.run();
            }
        });
        play.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playing[0] = true;
                refresh.run();
            }
        });
        pause.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playing[0] = false;
                trackLabel.setText("Paused: " + tracks[idx[0] % tracks.length] + " (vol=" + volume.getValue() + "%)");
            }
        });
        stop.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playing[0] = false;
                refresh.run();
            }
        });

        volume.addChangeListener(ev -> {
            // update label instantly
            if (playing[0]) refresh.run(); else trackLabel.setText("Stopped: " + tracks[idx[0] % tracks.length] + " (vol=" + volume.getValue() + "%)");
        });

        // initialize label
        trackLabel.setText("Stopped: " + tracks[idx[0]] + " (vol=" + volume.getValue() + "%)");

        parent.add(musicPanel);
    }

    private static void addCalculator(JPanel parent) {
        JPanel calcPanel = new JPanel(new BorderLayout(5,5));
    calcPanel.setBorder(BorderFactory.createTitledBorder("Calculator"));
    // increase width so button labels are visible
    calcPanel.setBounds(220, 10, 200, 240);

        JTextField display = new JTextField();
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setPreferredSize(new Dimension(100, 30));
        calcPanel.add(display, BorderLayout.NORTH);

        // Calculator state stored in single-element arrays so inner listeners can modify
        final double[] current = new double[1];
        final String[] operator = new String[1];
        final boolean[] startNew = new boolean[]{true};

        // buttons grid
        JPanel buttons = new JPanel(new GridLayout(4, 4, 4, 4));
        String[] btnLabels = new String[]{"7", "8", "9", "/",
                                          "4", "5", "6", "*",
                                          "1", "2", "3", "-",
                                          "0", "C", "=", "+"};

        for (String lbl : btnLabels) {
            JButton b = new JButton(lbl);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    String s = lbl;
                    if (s.matches("\\d")) { // digit
                        if (startNew[0]) {
                            display.setText(s);
                            startNew[0] = false;
                        } else {
                            display.setText(display.getText() + s);
                        }
                        return;
                    }
                    if (s.equals("C")) {
                        display.setText("");
                        current[0] = 0;
                        operator[0] = null;
                        startNew[0] = true;
                        return;
                    }
                    if (s.equals("=")) {
                        try {
                            double val = display.getText().isEmpty() ? 0 : Double.parseDouble(display.getText());
                            if (operator[0] != null) {
                                current[0] = compute(current[0], operator[0], val);
                                display.setText(trimDouble(current[0]));
                                operator[0] = null;
                                startNew[0] = true;
                            }
                        } catch (Exception ex) {
                            display.setText("Err");
                            startNew[0] = true;
                        }
                        return;
                    }
                    // operator + - * /
                    try {
                        double val = display.getText().isEmpty() ? 0 : Double.parseDouble(display.getText());
                        if (operator[0] == null) {
                            current[0] = val;
                        } else {
                            current[0] = compute(current[0], operator[0], val);
                            display.setText(trimDouble(current[0]));
                        }
                        operator[0] = s;
                        startNew[0] = true;
                    } catch (NumberFormatException ex) {
                        display.setText("Err");
                        startNew[0] = true;
                    }
                }
            });
            buttons.add(b);
        }

        calcPanel.add(buttons, BorderLayout.CENTER);
        parent.add(calcPanel);
    }

    private static double compute(double a, String op, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? 0 : a / b;
            default: return b;
        }
    }

    private static String trimDouble(double v) {
        if (v == (long) v) return String.format("%d", (long) v);
        return String.format("%s", v);
    }
}
