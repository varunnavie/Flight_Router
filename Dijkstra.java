import java.io.*;
import java.util.*;

public class Dijkstra {
    private ArrayList<Vertex> theList;   // All vertices in the graph
    private ArrayList<Vertex> path;      // The current shortest path
    private HashMap<String, Vertex> cityList; // Quick lookup map

    public Dijkstra(File f) throws FileNotFoundException {
        this.cityList = new HashMap<>();
        this.theList = new ArrayList<>();
        this.path = new ArrayList<>();
        makeGraph(f);
    }

    private void makeGraph(File f) throws FileNotFoundException {
        Scanner sc = new Scanner(f);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            
            // Skip headers, empty lines, or descriptive text
            if (line.isEmpty() || line.contains(":") || line.startsWith("Pairs")) continue;

            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                try {
                    String startName = parts[0];
                    String endName = parts[1];
                    double distance = Double.parseDouble(parts[2]);

                    // Ensure both vertices exist in our map and list
                    Vertex v1 = getOrCreateVertex(startName);
                    Vertex v2 = getOrCreateVertex(endName);

                    // Link them bi-directionally
                    v1.addList(v2, distance);
                    v2.addList(v1, distance);
                } catch (NumberFormatException e) { /* Skip bad data */ }
            }
        }
        sc.close();
    }

    private Vertex getOrCreateVertex(String name) {
        if (!cityList.containsKey(name)) {
            Vertex v = new Vertex(name);
            cityList.put(name, v);
            theList.add(v);
            return v;
        }
        return cityList.get(name);
    }

    public void findPath(String startCity) {
        MyMinHeap<Vertex> heap = new MyMinHeap<>();

        // Reset graph state
        for (Vertex v : theList) {
            v.setKnown(false);
            v.setDist(Double.POSITIVE_INFINITY);
            v.setPath(null);
            heap.insert(v);
        }

        Vertex start = cityList.get(startCity);
        if (start == null) return;

        start.setDist(0.0);
        heap.decreaseKey(start, start);

        while (!heap.isEmpty()) {
            Vertex v = heap.deleteMin();
            if (v.getDist() == Double.POSITIVE_INFINITY) break;
            v.setKnown(true);

            ArrayList<Vertex> neighbors = v.getList();
            ArrayList<Double> weights = v.getDistances();

            for (int i = 0; i < neighbors.size(); i++) {
                Vertex w = neighbors.get(i);
                if (!w.getKnown()) {
                    double newDist = v.getDist() + weights.get(i);
                    if (newDist < w.getDist()) {
                        Vertex oldW = w;
                        w.setDist(newDist);
                        w.setPath(v);
                        heap.decreaseKey(oldW, w);
                    }
                }
            }
        }
    }

    public void setPath(String endCity) {
        path.clear();
        Vertex v = cityList.get(endCity);
        ArrayList<Vertex> temp = new ArrayList<>();
        while (v != null) {
            temp.add(v);
            v = v.getPath();
        }
        Collections.reverse(temp); // Path is now from start to end
        path.addAll(temp);
    }

    public ArrayList<Vertex> getPath() { return path; }
    public ArrayList<Vertex> getList() { return theList; }
    public HashMap<String, Vertex> getMap() { return cityList; }
    public double getDistance(String city) {
        Vertex v = cityList.get(city);
        return (v != null) ? v.getDist() : 0.0;
    }
}