import java.io.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class DijkstraTester {
    public static void main(String args[]) {
        try {
            // 1. Setup UI Components
            JComboBox<String> start = new JComboBox<>();
            JComboBox<String> end = new JComboBox<>();
            JTextArea distance = new JTextArea("0.00 Miles");
            distance.setEditable(false);
            distance.setBackground(null);
            distance.setBorder(null);

            // 2. Define Files
            File cityPairs = new File("city_pairs.txt");
            File cityxy = new File("city_codes.txt");
            
            // 3. Initialize Dijkstra Logic
            Dijkstra d = new Dijkstra(cityPairs);

            // 4. CRITICAL FIX: Pre-load cities from city_codes.txt 
            // This ensures cities exist even if they aren't in the pairs file yet
            loadAllCities(cityxy, d);

            // 5. Populate and Sort Dropdown Menus
            // We get names from the Map keyset which now contains all cities
            ArrayList<String> cityNames = new ArrayList<>(d.getMap().keySet());
            Collections.sort(cityNames); 
            
            if (cityNames.isEmpty()) {
                System.out.println("Warning: No cities found in city_codes.txt");
            }

            for (String name : cityNames) {
                start.addItem(name);
                end.addItem(name);
            }

            int width = 800;
            int height = 600;
            
            // 6. Initialize Map Component
            mapComponent map = new mapComponent(cityxy, d, width, height);
            map.setPreferredSize(new Dimension(width, height));
            JScrollPane mapPane = new JScrollPane(map);

            // 7. Setup Button
            JButton find = new JButton("Get path");
            find.addActionListener(new DijkstraListener(start, end, map, d, distance));

            // 8. Build UI Layout
            JPanel panel = new JPanel();
            panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
            panel.add(new JLabel("Start:"));
            panel.add(start);
            panel.add(new JLabel("End:"));
            panel.add(end);
            panel.add(find);
            panel.add(new JLabel("Distance:"));
            panel.add(distance);

            // 9. Frame Setup
            JFrame frame = new JFrame("Flight Router - Dijkstra's Algorithm");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(mapPane, BorderLayout.CENTER);
            frame.add(panel, BorderLayout.SOUTH);
            
            frame.pack();
            frame.setLocationRelativeTo(null); 
            frame.setVisible(true);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error initializing: " + e.getMessage());
        }
    }

    /**
     * Reads city_codes.txt, creates Vertex objects for every city,
     * and sets their X/Y coordinates.
     */
    private static void loadAllCities(File file, Dijkstra d) throws FileNotFoundException {
        Scanner sc = new Scanner(file);
        HashMap<String, Vertex> cityMap = d.getMap();
        ArrayList<Vertex> cityList = d.getList(); // The list used by mapComponent
        
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                String name = parts[0];
                try {
                    int x = Integer.parseInt(parts[1]);
                    int y = Integer.parseInt(parts[2]);
                    
                    // Create vertex if it doesn't exist
                    if (!cityMap.containsKey(name)) {
                        Vertex v = new Vertex(name);
                        v.setX(x);
                        v.setY(y);
                        cityMap.put(name, v);
                        cityList.add(v); // Add to Dijkstra's internal list
                    } else {
                        // Just update coordinates if it already exists
                        Vertex v = cityMap.get(name);
                        v.setX(x);
                        v.setY(y);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid line: " + line);
                }
            }
        }
        sc.close();
    }

    public static class DijkstraListener implements ActionListener {
        private JComboBox<String> start;
        private JComboBox<String> end;
        private mapComponent map;
        private Dijkstra d;
        private JTextArea distance;

        public DijkstraListener(JComboBox<String> s, JComboBox<String> e, mapComponent m, Dijkstra d, JTextArea dist) {
            this.start = s;
            this.end = e;
            this.map = m;
            this.d = d;
            this.distance = dist;
        }

        public void actionPerformed(ActionEvent ae) {
            String startCity = (String) start.getSelectedItem();
            String endCity = (String) end.getSelectedItem();

            if (startCity != null && endCity != null && !startCity.equals(endCity)) {
                d.findPath(startCity);
                d.setPath(endCity);
                
                ArrayList<Vertex> path = d.getPath();
                map.addPath(path);
                map.repaint();

                double distValue = d.getDistance(endCity);
                distance.setText(String.format("%.2f km", distValue));
            } else {
                distance.setText("0.00 km");
                map.addPath(null);
                map.repaint();
            }
        }
    }
}