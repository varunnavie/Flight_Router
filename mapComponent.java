import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.io.*;

public class mapComponent extends JComponent {
    private Dijkstra d;
    private ArrayList<Vertex> path;
    private final int SCALE = 5; // Centralized scaling factor

    public mapComponent(File cityxy, Dijkstra d, int width, int height) {
        this.d = d;
        this.path = new ArrayList<>();
    }

    public void addPath(ArrayList<Vertex> p) {
        this.path = p;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        
        // Improve visual quality
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Safety check: Don't paint if Dijkstra or the list is null
        if (d == null || d.getList() == null) {
            g2.drawString("Loading graph data...", 20, 20);
            return;
        }

        // 1. Draw all Cities (The Background Map)
        ArrayList<Vertex> allVertices = d.getList(); 
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));

        for (Vertex v : allVertices) {
            int x = v.getX() / SCALE;
            int y = v.getY() / SCALE;
            
            // Draw a subtle shadow/outline for the city dot
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillOval(x - 4, y - 4, 8, 8);
            
            g2.setColor(Color.BLUE);
            g2.fillOval(x - 3, y - 3, 6, 6); 

            // Draw city name
            g2.setColor(Color.BLACK);
            g2.drawString(v.getName(), x + 7, y + 3); 
        }

        // 2. Draw the Shortest Path (The Highlighted Route)
        if (path != null && path.size() > 1) {
            g2.setColor(new Color(255, 0, 0, 180)); // Semi-transparent Red
            g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            for (int i = 0; i < path.size() - 1; i++) {
                Vertex v1 = path.get(i);
                Vertex v2 = path.get(i + 1);
                
                // Draw line between scaled coordinates
                g2.drawLine(v1.getX() / SCALE, v1.getY() / SCALE, 
                            v2.getX() / SCALE, v2.getY() / SCALE);
            }
            
            // Highlight start and end points of the path
            g2.setColor(Color.YELLOW);
            Vertex start = path.get(0);
            Vertex end = path.get(path.size() - 1);
            g2.fillOval((start.getX() / SCALE) - 4, (start.getY() / SCALE) - 4, 8, 8);
            g2.fillOval((end.getX() / SCALE) - 4, (end.getY() / SCALE) - 4, 8, 8);
        }
    }
}