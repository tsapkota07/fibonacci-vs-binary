/*
A single node in the graph. 
This just holds the states that Dijkstra needs for a particlular node. 
This doesn't care about what implementation of Dijkstra is being used. 
This lets us swap out three different fringe objects and also makes it less painful in the future to add new ones without doing much to this class. 
*/


package dijkstra;


public class Vertex {
    // Identity, decided upon initialization of the Graph and its vertices.
    // Used as the index to the array in heapIndex and lookups.
    final int id;

    // Best known distance from source. 
    int dist;

    // The vertex we arrived from on the current best path
    // This let's us reconstruct the actual shortest path at the end, and not just the length of it. 
    Vertex predecessor; 

    // True for a particular vertex once it is taken out of the fringe after finalizing its shortest distance. 
    boolean finalized;

    Vertex (int id) {
        this.id = id;
        this.dist = Integer.MAX_VALUE;
        this.predecessor = null;
        this.finalized = false;
    }
}
