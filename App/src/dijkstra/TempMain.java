/*
Temp test: 
Run Dijkstra on a test graph to check if all the pieces work together before building the real experiment. 
*/
package dijkstra;

public class TempMain {
    public static void main(String[] args) {

        // // Example 1.
        // // A 5 vertex undirected graph (so, each edge is added in both directions)
        // // Expected distance from vertex 0 is as follows: 
        // // 1-> 4, 2-> 1, 3-> 3 (via 2), 4-> 6 (via 2, 3)
        // Graph graph = new Graph (5);
        // graph.addEdge(0,1,4);
        // graph.addEdge(1,0,4);
        // graph.addEdge(0, 2, 1);
        // graph.addEdge(2, 0, 1);
        // graph.addEdge(2, 3, 2);
        // graph.addEdge(3, 2, 2);
        // graph.addEdge(1, 3, 1);
        // graph.addEdge(3, 1, 1);
        // graph.addEdge(3, 4, 3);
        // graph.addEdge(4, 3, 3);

        // A 6 vertex directed graph (edges go one way only)
        // 1-> 7 (via 2), 2-> 3, 3-> 6 (via 2, 4), 4-> 5 (via 2), 5-> unreachable
        Graph graph = new Graph(6);
        graph.addEdge(0, 1, 10);
        graph.addEdge(0, 2, 3);
        graph.addEdge(2, 1, 4);  
        graph.addEdge(2, 3, 8);  
        graph.addEdge(2, 4, 2);
        graph.addEdge(4, 3, 1);
        graph.addEdge(1, 3, 2);
        graph.addEdge(3, 4, 7);


        System.out.println("Unordered list fringe");
        DijkstraSolver.solve(graph, new UnorderedListFringe(), 0);
        printDistances(graph);

        System.out.println("Binary heap fringe");
        DijkstraSolver.solve(graph, new BinaryHeapFringe(graph.size()), 0);
        printDistances(graph);

        System.out.println("Fibonacci heap fringe");
        DijkstraSolver.solve(graph, new FibonacciHeapFringe(graph.size()), 0);
        printDistances(graph);
    }

    // print each vertex's final distance
    private static void printDistances (Graph graph) {
        for (Vertex vertex : graph.vertices) {
            System.out.println(" vertex " + vertex.id + ": dist =" + vertex.dist);
        }
    }
}
