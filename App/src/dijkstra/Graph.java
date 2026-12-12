package dijkstra;

import java.util.ArrayList;
import java.util.List;
/*
This is the graph object that owns the graph's structure for a particular graph. 
This is where we know which vertex has which edges going out of it. 

Design desicion: there are two parallel structures both indexed by vertex id:
1. vertices -> the Vertex objects themselves
2. adj -> each vertex's adjacency list
*/

public class Graph {
    
    // vertices[i] is the Vertex with the id of 1. simple. 
    // We use an array instead of array list, as the size of the graph remains the same after it is built.
    final Vertex[] vertices;

    // adj.get(i) is list of all the edges coming out of vertex i. 
    // adj itself contains a list of all edges in graph, grouped by which vertex they come out of.
    final List< List<Edge> > adj;

    Graph (int numVertices) {
        vertices = new Vertex[numVertices];
        adj = new ArrayList<> (numVertices);

        for (int i = 0; i< numVertices; i++) {
            // creates a vertex object for each vertex and then stores references to that object in the vertices array. 
            vertices[i] = new Vertex(i);
            adj.add (new ArrayList<>());    
        }
    }

    // Adds a single directed edge from a certain vertex to another vertex, while also taking weight. 
    void addEdge (int fromVertex, int toVertex, int weight) {
        adj.get(fromVertex).add(new Edge ( vertices[toVertex], weight ));
    }

    // return the size of the graph itself. 
    int size() {
        return vertices.length;
    }


}