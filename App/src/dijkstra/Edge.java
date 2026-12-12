package dijkstra;

/*
A directed connection from one Vertex object to another Vertex object, with weight
 
As a design decision, a Edge is initialized as (Vertex to which it is directed, weight of the edge)
Teh reason for this is that the source vertex is what actually carries this edge so no need to include it. 
As for the destination vertex and the weight, that's just decided upon initialization. 
*/

public class Edge {
    // Where this edge leads. Stored as a reference to Vertex object. 
    final Vertex to;

    // Non negative weight. 
    // Dijkstra depends on this never being negative unlike Prim's 
    final int weight;

    Edge (Vertex to, int weight) {
        this.to = to;
        this.weight = weight;
    }

}   
