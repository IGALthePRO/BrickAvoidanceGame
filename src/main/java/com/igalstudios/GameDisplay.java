package com.igalstudios;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.text.StyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

public class GameDisplay extends JFrame {
    public JTextPane getTextPane() {
        return textPane;
    }
    public int getFontSize() {
        return screenSize.height;
    }

    private JTextPane textPane; // Changed from JTextArea to JTextPane
    private JScrollPane scrollPane;
    private JTextField inputField; // JTextField for user input
    private Timer inputTimer; // Timer for input handling delay
    static Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    public GameDisplay() {
        setTitle("BrickAvoidance");
        setUndecorated(true); // Remove window decorations

        // Fullscreen or fallback to windowed mode
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(this);
        } else {
            System.out.println("Full screen not supported");
            setSize(800, 600);
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeTextPane();
        initializeInputField();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                inputField.requestFocus(); // Focus input field on click
            }
        });

        inputField.requestFocus();
        setVisible(true);
    }

    private void initializeTextPane() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(new Font("Consolas", Font.PLAIN, calculateFontSize())); // Set a monospaced font
        textPane.setBackground(new Color(165, 190, 199));


        //MAKES TEXT ON THE CENTER INSTEAD ON THE LEFT SIDE
        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);


        scrollPane = new JScrollPane(textPane);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scrollPane, BorderLayout.CENTER);
    }

    private int calculateFontSize() {
        return screenSize.height / 48; // Font size is proportional to screen height
    }

    private void initializeInputField() {
        inputField = new JTextField();
        configureInputField();

        add(inputField, BorderLayout.SOUTH); // Add input field to the bottom

        // Initialize the input timer
        inputTimer = new Timer(10, e -> handleInput());
        inputTimer.setRepeats(false);

        // Listen for changes in the text field
        inputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                inputTimer.restart(); // Restart timer on text change
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                inputTimer.restart();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                inputTimer.restart();
            }
        });

        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                char keyChar = e.getKeyChar();
                Main.processKeyPress(keyChar); // Pass the key press to the Main class
            }
        });
    }

    private void configureInputField() {
        inputField.setPreferredSize(new Dimension(getWidth(), 30));
        inputField.setBackground(new Color(110, 123, 128)); // Semi-transparent background
//        inputField.setForeground(Color.WHITE);
//        inputField.setCaretColor(Color.BLACK);
//        inputField.setBorder(BorderFactory.createEmptyBorder()); // Remove borders
    }

    // Method to append text to the display
    public void appendText(String text) {
        if (!textPane.getText().isEmpty() && !textPane.getText().endsWith("\n")) {
            text += "\n"; // Add newline if necessary
        }
        textPane.setText(textPane.getText() + text);
        textPane.setCaretPosition(textPane.getDocument().getLength()); // Auto-scroll
    }

    public void displayWithDelay(String text, int delay) {
        // Append the new text
        appendText(text);

        // Create a timer to wait for the specified delay
        Timer timer = new Timer(delay, e -> {
            // This block will be executed after the delay
            System.out.println("Delay completed after " + delay + " milliseconds.");
            // You can add any further action you want to perform after the delay here
        });
        timer.setRepeats(false); // Ensure the timer only fires once
        timer.start(); // Start the timer
    }

    // Method to clear the screen
    public void clearScreen() {
        textPane.setText("");
    }

    public void replaceScreenWith(String text) {
        textPane.setText(text);
    }

    // Method to handle user input after a delay
    private void handleInput() {
        String input = inputField.getText();
        if (!input.isEmpty()) {
            Main.processInput(input);
            inputField.setText(""); // Clear the input field
            inputField.requestFocus(); // Ready for new input
        }
    }

    // Main method to demonstrate functionality
    public static void main(String[] args) {
        // Enable OpenGL for hardware acceleration
        System.setProperty("sun.java2d.opengl", "true");

        GameDisplay gameDisplay = new GameDisplay();
        System.setOut(new PrintStream(new CustomOutputStream(gameDisplay)));

        // Example game output
        printGameMessages(gameDisplay);
    }

    private static void printGameMessages(GameDisplay gameDisplay) {
        System.out.println("Welcome to the Game!");
        System.out.println("-----------------------");
        System.out.println("Type something to continue...");
        System.out.println("-----------------------");

        // Simulate additional messages with delays
        try {
            Thread.sleep(2000);
            System.out.println("Game is starting...");
            Thread.sleep(2000);
            System.out.println("Loading resources...");
            Thread.sleep(2000);
            gameDisplay.clearScreen(); // Clear screen command from main
            System.out.println("Screen cleared!");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Custom output stream to redirect System.out to GameDisplay
class CustomOutputStream extends java.io.OutputStream {
    private final GameDisplay gameDisplay;
    private final StringBuilder stringBuilder = new StringBuilder();
    private final List<Byte> byteList = new ArrayList<>(); // Accumulate bytes here

    public CustomOutputStream(GameDisplay gameDisplay) {
        this.gameDisplay = gameDisplay;
    }


    @Override
    public void write(int b) {
        byteList.add((byte) b); // Accumulate bytes
        if (b == '\n') {
            flushBytes(); // Process and flush the current content
        }
    }

    @Override
    public void write(byte[] b, int off, int len) {
        for (int i = off; i < off + len; i++) {
            write(b[i]); // Use the single-byte write method
        }
    }

    // Convert accumulated bytes to a UTF-8 string
    private void flushBytes() {
        if (!byteList.isEmpty()) {
            byte[] byteArray = new byte[byteList.size()];
            for (int i = 0; i < byteList.size(); i++) {
                byteArray[i] = byteList.get(i);
            }
            String utf8String = new String(byteArray, StandardCharsets.UTF_8); // Decode UTF-8
            stringBuilder.append(utf8String);
            gameDisplay.appendText(stringBuilder.toString()); // Output the accumulated string
            stringBuilder.setLength(0); // Clear the StringBuilder
            byteList.clear(); // Clear the byte accumulator
        }
    }
}
