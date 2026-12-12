package dijkstra;

/*
This is the priority queue critical for dijkstra to run. 
This is an interface, meaning this is implemented by different implementations of dijkstra

*/

public interface Fringe {
    // Add a vertex to the fringe. 
    // Called once for each vertex at the start of Dijkstra
    void insert (Vertex v);

    // Remove and return the vertex with the smallest dist currently in the fringe. 
    Vertex extractMin();

    // a flag to see if the fringe is empty
    boolean isEmpty();

    // basically for a fringe to be notified that distance for some vertex just got decreased
    // does'nt automatically update the distance of v, just to feed into the frine object that distance has gotten smaller. 
    void decreaseKey(Vertex v);

}