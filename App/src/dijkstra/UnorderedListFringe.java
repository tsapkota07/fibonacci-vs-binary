package dijkstra;

import java.util.ArrayList;
import java.util.List;

/*
The first of the three implementations of Dijkstra algorithm. 
- An unordered list of vertices with no ordering maintained at all. 
- has an big O notation of O(V^2)
- is treated like a baseline as compared to the many implementations of dijkstra, as it's the simplest. 
*/

public class UnorderedListFringe implements Fringe{
    // unordered storage for the lsit of vertices
    private final List<Vertex> list = new ArrayList<>();

    @Override 
    public void insert (Vertex v) {
        list.add(v);
    }

    @Override 
    public Vertex extractMin() {
        // LInear scan to find smallest distance, starting position assuming to be at 0. 
        int minIndex = 0;

        // extract the minimum weight vertex to choose as the next one. 
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i).dist < list.get(minIndex).dist) {
                minIndex = i;
            }

        }

        int lastIndex = list.size() - 1;
        Vertex min = list.get(minIndex);
        // no need for reference of minIndex as we already return it. copy the last index ref to min index one. then remoe the last index, so we 
        // truncate the list, making it more efficient for next time. 
        list.set(minIndex, list.get(lastIndex));
        list.remove(lastIndex);
        return min;
    }

    @Override 
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override public void decreaseKey (Vertex v) {
        // an empty method that jsut does nothing in this implementation of a fringe. 
    }





}
















/*
Reason for O(V^2)
- extractMin() has to scan the Entire list every time to find the minimum. This is O(V). 
- Dijkstra calls this extractMIn() once for every vertex. So O(V) * O(V) => O(V^2)
NOte: decreaes key isn't really useful in this, as theere's no orderting to maintain. 
*/