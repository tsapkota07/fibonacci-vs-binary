/*
Runs dijkstra with any fringe 
It only uses the fringe interface, so swapping out fringes we can stilluse the same dijkstra solver. 
*/
package dijkstra;

public class DijkstraSolver {
    /*
    Finds the shortest distance from the sourceId to every vertex.
    Results are stored on each Vertex (dist, predecessor). So, doesn't return anything. 
    Since the class is static, no fields and no objects is required. 
    */
   static void solve (Graph graph, Fringe fringe, int sourceId) {

    // Reset all the vertices so the same graph can be used across many timing runs. 
    for (Vertex vertex : graph.vertices) {
        vertex.dist = Integer.MAX_VALUE;
        vertex.finalized = false;
        vertex.predecessor = null;
    }
    graph.vertices[sourceId].dist = 0;

    // put every vertex in the fringe up fromt. 
    for (Vertex vertex : graph.vertices) {
        fringe.insert(vertex);
    }

    // Take the closest vertex, take it's distance, and then update its neighbors
    while (!fringe.isEmpty()) {
        Vertex u = fringe.extractMin();
        u.finalized = true;

        for (Edge edge : graph.adj.get(u.id)) {

            // Skip the neighbors that are already done. 
            if (edge.to.finalized) {
                continue;
            }

            // Skip if u is unreachable as integer.max_value + the weight would overflow into a negative number. 
            if (u.dist == Integer.MAX_VALUE) {
                continue;
            }

            // If found a shorter path to edge.to, then update it
            int newDist = u.dist + edge.weight; 
            if (newDist < edge.to.dist) {
                edge.to.dist = newDist; // first update the distance. 
                edge.to.predecessor = u;
                fringe.decreaseKey(edge.to); // second, tell the fringe to reposition it. 
            }
        }
    }

   }

}
