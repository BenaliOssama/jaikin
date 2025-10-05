
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ChaikinAlgorithm extends JPanel implements MouseListener, MouseMotionListener, KeyListener {

    private List<Point> controlPoints;
    private List<Point> currentPoints;
    private int currentStep;
    private boolean isAnimating;
    private Timer animationTimer;
    private Point draggedPoint;

    // Colors
    private static final Color CONTROL_POINT_COLOR = Color.RED;
    // private static final Color LINE_COLOR = Color.BLUE;
    private static final int POINT_RADIUS = 4;

    public ChaikinAlgorithm() {
        controlPoints = new ArrayList<>();
        currentPoints = new ArrayList<>();
        currentStep = 0;
        isAnimating = false;

        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);

        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        setFocusable(true);

        // Animation timer - one step every 500ms
        animationTimer = new Timer(500, e -> {
            if (isAnimating) {
                nextStep();
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw control points and lines
        if (!controlPoints.isEmpty()) {
            // Draw lines between control points
            // g2d.setColor(LINE_COLOR);
            // for (int i = 0; i < controlPoints.size() - 1; i++) {
            //     Point p1 = controlPoints.get(i);
            //     Point p2 = controlPoints.get(i + 1);
            //     g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            // }
            // Draw lines between control points
            // g2d.setColor(LINE_COLOR);
            // for (int i = 0; i < controlPoints.size() - 1; i++) {
            //     Point p1 = controlPoints.get(i);
            //     Point p2 = controlPoints.get(i + 1);
            //     // g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            // }

            if (!isAnimating) {
                // g2d.setColor(LINE_COLOR);
                for (int i = 0; i < controlPoints.size() - 1; i++) {
                    Point p1 = controlPoints.get(i);
                    Point p2 = controlPoints.get(i + 1);
                    // g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }

            // Draw control points
            // g2d.setColor(Color.BLACK);
            for (Point p : controlPoints) {
                g2d.drawOval(p.x - POINT_RADIUS, p.y - POINT_RADIUS,
                        POINT_RADIUS * 2, POINT_RADIUS * 2);
            }

        }

        // Draw current step points and lines (if animating)
        if (isAnimating && !currentPoints.isEmpty() && currentStep > 0) {
            // g2d.setColor(Color.BLACK);

            // Draw lines for current step
            for (int i = 0; i < currentPoints.size() - 1; i++) {
                Point p1 = currentPoints.get(i);
                Point p2 = currentPoints.get(i + 1);
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            }

            // Draw current step points
            // g2d.setColor(Color.BLUE);
            // for (Point p : currentPoints) {
            //     g2d.fillOval(p.x - POINT_RADIUS / 2, p.y - POINT_RADIUS / 2,
            //             POINT_RADIUS, POINT_RADIUS);
            // }
            // Display current step number
            // g2d.setColor(Color.BLACK);
            g2d.drawString("Step: " + currentStep, 10, 20);
        }

        // Display instructions
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawString("Left click: Add control point | Enter: Start animation | Escape: Exit | C: Clear", 10, getHeight() - 10);
    }

    private void startAnimation() {
        if (controlPoints.size() < 2) {
            return;
        }

        currentPoints = new ArrayList<>(controlPoints);
        currentStep = 0;
        isAnimating = true;
        animationTimer.start();
    }

    private void nextStep() {
        if (currentPoints.size() < 2) {
            return;
        }

        List<Point> newPoints = new ArrayList<>();

        // Add first point
        newPoints.add(currentPoints.get(0));

        // Apply Chaikin's algorithm
        for (int i = 0; i < currentPoints.size() - 1; i++) {
            Point p0 = currentPoints.get(i);
            Point p1 = currentPoints.get(i + 1);

            // Calculate new points: Q = 3/4 P0 + 1/4 P1, R = 1/4 P0 + 3/4 P1
            Point q = new Point(
                    (3 * p0.x + p1.x) / 4,
                    (3 * p0.y + p1.y) / 4
            );

            Point r = new Point(
                    (p0.x + 3 * p1.x) / 4,
                    (p0.y + 3 * p1.y) / 4
            );

            newPoints.add(q);
            newPoints.add(r);
        }

        // Add last point
        newPoints.add(currentPoints.get(currentPoints.size() - 1));

        currentPoints = newPoints;
        currentStep++;

        // Reset after 7 steps
        if (currentStep >= 7) {
            currentStep = 0;
            currentPoints = new ArrayList<>(controlPoints);
        }
    }

    // MouseListener implementations
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1 && !isAnimating) {
            controlPoints.add(e.getPoint());
            repaint();
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1 && !isAnimating) {
            // Check if clicking on existing point for dragging
            for (Point p : controlPoints) {
                if (e.getPoint().distance(p) <= POINT_RADIUS * 2) {
                    draggedPoint = p;
                    break;
                }
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        draggedPoint = null;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    // MouseMotionListener implementations
    @Override
    public void mouseDragged(MouseEvent e) {
        if (draggedPoint != null && !isAnimating) {
            draggedPoint.setLocation(e.getPoint());
            repaint();
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }

    // KeyListener implementations
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_ENTER:
                if (!isAnimating) {
                    startAnimation();
                }
                break;
            case KeyEvent.VK_ESCAPE:
                System.exit(0);
                break;
            case KeyEvent.VK_C:
                // if (!isAnimating) {
                    controlPoints.clear();
                    currentPoints.clear();
                    currentStep = 0;
                    // animationTimer.start();
                    isAnimating=false;
                    repaint();
                    // }
                break;
                // }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Chaikin's Algorithm Animation");
            ChaikinAlgorithm panel = new ChaikinAlgorithm();

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.getContentPane().add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
