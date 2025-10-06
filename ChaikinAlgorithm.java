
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
    private boolean warning;

    private static final int POINT_RADIUS = 4;

    public ChaikinAlgorithm() {
        controlPoints = new ArrayList<>();
        currentPoints = new ArrayList<>();
        currentStep = 0;
        isAnimating = false;
        warning = false;

        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.WHITE);

        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        setFocusable(true);

        animationTimer = new Timer(500, e -> {
            if (isAnimating) {
                nextStep();
                repaint();
            }
        });
    }

    // https://stackoverflow.com/questions/15544549/how-does-paintcomponent-work
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        if (!controlPoints.isEmpty()) {

            for (Point p : controlPoints) {
                g2d.drawOval(p.x - POINT_RADIUS, p.y - POINT_RADIUS,
                        POINT_RADIUS * 2, POINT_RADIUS * 2);
            }
        }
        if (warning) {
            g2d.drawString("WARNING: Left click: add point | Enter: start animation (3+ points)", 10, getHeight() - 30);

        }

        // Draw current step points and lines (if animating)
        if (isAnimating && !currentPoints.isEmpty()) {
            // Draw lines for current step
            for (int i = 0; i < currentPoints.size() - 1; i++) {
                Point p1 = currentPoints.get(i);
                Point p2 = currentPoints.get(i + 1);
                g2d.drawLine(p1.x, p1.y, p2.x, p2.y);
            }

            g2d.drawString("Step: " + currentStep, 10, 20);
        }

        // Display instructions
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawString("Left click: Add control point | Enter: Start animation | Escape: Exit | C: Clear", 10,
                getHeight() - 10);
    }

    private void nextStep() {
        if (currentPoints.size() < 2) {
            return;
        }

        List<Point> newPoints = new ArrayList<>();

        // Add first point
        newPoints.add(currentPoints.get(0));
        if (currentStep != 0 && controlPoints.size() > 2) {
            // Apply Chaikin's algorithm
            for (int i = 0; i < currentPoints.size() - 1; i++) {
                Point p0 = currentPoints.get(i);
                Point p1 = currentPoints.get(i + 1);

                // Calculate new points: Q = 3/4 P0 + 1/4 P1, R = 1/4 P0 + 3/4 P1
                Point q = new Point(
                        (3 * p0.x + p1.x) / 4,
                        (3 * p0.y + p1.y) / 4);

                Point r = new Point(
                        (p0.x + 3 * p1.x) / 4,
                        (p0.y + 3 * p1.y) / 4);

                newPoints.add(q);
                newPoints.add(r);
            }

            // Add last point
            newPoints.add(currentPoints.get(currentPoints.size() - 1));

            currentPoints = newPoints;
        }
        currentStep++;

        // Reset after 7 steps
        if (currentStep >= 8) {
            currentStep = 1;
            currentPoints = new ArrayList<>(controlPoints);
        }
    }

    private void startAnimation() {

        if (controlPoints.size() < 2) {
            if (controlPoints.isEmpty())
                warning = true;
            repaint();
            return;
        }

        currentPoints = new ArrayList<>(controlPoints);
        currentStep = 0;
        isAnimating = true;
        animationTimer.start();
    }

    // MouseListener implementations
    @Override
    public void mouseClicked(MouseEvent e) {
        // if (e.getButton() == MouseEvent.BUTTON1 && !isAnimating) {
        // controlPoints.add(e.getPoint());
        // repaint();
        // }
    }

    // @Override
    // public void mousePressed(MouseEvent e) {
    // if (e.getButton() == MouseEvent.BUTTON1 && !isAnimating) {
    // // Check if clicking on existing point for dragging
    // for (Point p : controlPoints) {
    // if (e.getPoint().distance(p) <= POINT_RADIUS * 2) {
    // draggedPoint = p;
    // break;
    // }
    // }
    // }
    // }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            // Check if clicking on an existing point for dragging
            for (Point p : controlPoints) {
                if (e.getPoint().distance(p) <= POINT_RADIUS * 2) {
                    draggedPoint = p;
                    return; // we're dragging, not adding
                }
            }
            if (!isAnimating) {

                warning = false;
                // If not dragging, add a new point immediately
                controlPoints.add(e.getPoint());
                repaint();
            }
        }
    }

    // MouseMotionListener implementations
    @Override
    public void mouseDragged(MouseEvent e) {
        if (draggedPoint != null) {
            draggedPoint.setLocation(e.getPoint());
            repaint();
            if (isAnimating) {
                currentPoints.clear();
                currentStep = 0;
                isAnimating = false;
                startAnimation();
            }
        }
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
                controlPoints.clear();
                currentPoints.clear();
                currentStep = 0;
                isAnimating = false;
                repaint();
                break;
        }
    }

    // ChaikinAlgorithm.java:8: error: ChaikinAlgorithm is not abstract and does not
    // override abstract method keyTyped(KeyEvent) in KeyListener
    // public class ChaikinAlgorithm extends JPanel implements MouseListener,
    // MouseMotionListener, KeyListener {
    // ^
    // 1 error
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

    @Override
    public void mouseMoved(MouseEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}
