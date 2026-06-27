import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowFocusListener;
import java.awt.event.WindowEvent;
import javax.sound.sampled.*;
import java.util.Random;

public class MatrixFullScreenAFK extends JFrame {

    private volatile boolean isFocused = true;
    private Thread alarmThread;

    public MatrixFullScreenAFK() {
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        MatrixPanel matrixPanel = new MatrixPanel();
        add(matrixPanel);

        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                }
            }
        });

        addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                isFocused = true;
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
                isFocused = false;
                startAudioAlarmThread();
            }
        });


        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();

        if (gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(this);
        } else {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setVisible(true);
        }

        startAntiAFKThread();
    }

    private void startAudioAlarmThread() {
        if (alarmThread != null && alarmThread.isAlive()) {
            return; 
        }

        alarmThread = new Thread(() -> {
            try {
                // Set up audio format: 44100Hz, 8-bit, mono
                float sampleRate = 44100F;
                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                SourceDataLine sdl = AudioSystem.getSourceDataLine(af);
                sdl.open(af);
                sdl.start();

                byte[] buf = new byte[1];
                int currentSample = 0;

                while (!isFocused) {
                   
                    for (int i = 0; i < 11000 && !isFocused; i++) {
                        // 800Hz Tone Math: Sin(2 * PI * Frequency / SampleRate)
                        double angle = currentSample++ / (sampleRate / 800.0) * 2.0 * Math.PI;
                        buf[0] = (byte) (Math.sin(angle) * 127.0);
                        sdl.write(buf, 0, 1);
                    }
                    
                    sdl.flush(); // Clear remaining audio buffer
                    
                    for (int i = 0; i < 35 && !isFocused; i++) {
                        Thread.sleep(10);
                    }
                }

                sdl.stop();
                sdl.close();
            } catch (LineUnavailableException | InterruptedException e) {
                System.err.println("Audio line unavailable: " + e.getMessage());
            }
        });
        alarmThread.setDaemon(true);
        alarmThread.start();
    }

    private void startAntiAFKThread() {
        Thread afkThread = new Thread(() -> {
            try {
                Robot robot = new Robot();
                while (true) {
                    if (isFocused) {
                        PointerInfo pointer = MouseInfo.getPointerInfo();
                        if (pointer != null) {
                            Point pos = pointer.getLocation();
                            robot.mouseMove(pos.x + 1, pos.y);
                            Thread.sleep(100);
                            robot.mouseMove(pos.x, pos.y);
                        }
                    }
                    Thread.sleep(59000);
                }
            } catch (AWTException | InterruptedException e) {
                System.err.println("Anti-AFK thread interrupted: " + e.getMessage());
            }
        });
        
        afkThread.setDaemon(true);
        afkThread.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MatrixFullScreenAFK();
        });
    }
}

// Optimized Matrix Rain Panel with Center Overlay
class MatrixPanel extends JPanel {
    private final int fontSize = 16; 
    private int[] yPositions;
    private final Random random = new Random();

    public MatrixPanel() {
        setBackground(Color.BLACK);
        Timer timer = new Timer(33, e -> repaint()); 
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        if (yPositions == null) {
            int columns = getWidth() / fontSize + 1;
            yPositions = new int[columns];
            for (int i = 0; i < columns; i++) {
                yPositions[i] = random.nextInt(getHeight()); 
            }
        }

        g2d.setFont(new Font("Monospaced", Font.BOLD, fontSize));

        for (int i = 0; i < yPositions.length; i++) {
            char text = (char) (random.nextInt(95) + 33); 
            int x = i * fontSize;
            int y = yPositions[i];

            if (random.nextInt(10) > 8) {
                g2d.setColor(new Color(180, 255, 180)); 
            } else {
                g2d.setColor(new Color(0, 180, 0));
            }

            g2d.drawString(String.valueOf(text), x, y);
            yPositions[i] += fontSize;

            if (yPositions[i] > getHeight() && random.nextInt(20) > 18) {
                yPositions[i] = 0;
            }
        }

        g2d.setColor(new Color(0, 0, 0, 25));
        g2d.fillRect(0, 0, getWidth(), getHeight());

        drawCenterWarning(g2d);
    }

    private void drawCenterWarning(Graphics2D g2d) {
        String message = "DON'T TOUCH OR CLOSE";
        Font warningFont = new Font("SansSerif", Font.BOLD, 28);
        g2d.setFont(warningFont);

        FontMetrics fm = g2d.getFontMetrics(warningFont);
        int textWidth = fm.stringWidth(message);
        int textHeight = fm.getAscent();

        int paddingX = 40;
        int paddingY = 30;
        
        int boxWidth = textWidth + (paddingX * 2);
        int boxHeight = textHeight + (paddingY * 2);
        
        int boxX = (getWidth() - boxWidth) / 2;
        int boxY = (getHeight() - boxHeight) / 2;

        g2d.setColor(Color.BLACK);
        g2d.fillRect(boxX, boxY, boxWidth, boxHeight);

        g2d.setColor(new Color(255, 50, 50));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

        int textX = boxX + paddingX;
        int textY = boxY + paddingY + textHeight - 5; 
        g2d.drawString(message, textX, textY);
    }
}