package dijkstra;

// Imports
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;


/*
Build the 5 graph types, all as directed graphs. 

Design decision: 
For Sparse, moderate, dense, and complete graphs:
- build a random spanning tree first from vertex 0 so that every vertex is reachable. 
- Add other random extra edges until we reach the target edge count for a specific type of graph
For Worst Case: 
- built by hand with fixed weights (no randomness)
*/
public class GraphGenerator {
    // Random weight between 1 and 10000
    private static int randomWeight (Random rand) {
        return rand.nextInt(1000) + 1;
    }

    // Turns the pair {i,j} into a single number so that we can store it in a HashSet
    // Here, order doesn't matter and (a,b) and (b,a) mean the same for any a,b in our range
    // Each pair only gets one edge, so this way duplicates are not eliminated. 
    private static long pairKey (int i, int j) {
        int low = Math.min (i,j);
        int high = Math.max(i,j);
        return ( ((long) low << 32) | high );
    }

    // Spanning tree: Connects each vertex, i, into some random vertex that comes before it in V
    // Here, edges always go from smaller id to bigger id. This guarantees following: 
    // - Every other vertex can be reached from id 0. 
    // - there are no cycles in the graph
    private static void addSpanningTreeEdges (Graph graph, int V, Random rand, Set<Long> alreadyUsed) {
        for (int i = 1; i < V; i++){
            int parent = rand.nextInt(i); // any vertex from 0 to i-1, set to 0 itself on the first iteration
            graph.addEdge(parent, i, randomWeight(rand));
            alreadyUsed.add (pairKey(parent, i));   // (technically, i,parent but doesn't matter either way)
        }
    }

    // For graphs with a few extra edges: sparse and moderate graphs that is. 
    // just pick random pairs, but skip over self-loops and pairs that are already used. 
    private static void addExtraEdgesByRejection (Graph graph, int V, int extraNeeded, Random rand, Set<Long> alreadyUsed) {
        int added = 0;
        while (added < extraNeeded) {
            int i = rand.nextInt(V);
            int j = rand.nextInt(V);

            if (i == j) continue;   // no self loops
            
            long key = pairKey(i,j);
            if (alreadyUsed.contains(key)) continue;    // preventing duplicates
            alreadyUsed.add (key);

            // in a random directino
            if (rand.nextBoolean()) {
                graph.addEdge(i,j, randomWeight(rand));
            }
            else {
                graph.addEdge(j,i, randomWeight(rand));
            }

            added ++;
        }
    }
    

    // For graphs with many extra edges (dense and complete): 
    // rather than picking random one, which leads to mostly duds, it's more efficient to list every unused pair, and just choose one from them. 
    private static void addExtraEdgesByShuffle (Graph graph, int V, int extraNeeded, Random rand, Set<Long> used) {
        
        List<long[]> candidatesToSelect = new ArrayList<>();    // <> ()
        for (int i = 0; i < V; i++) {
            for (int j = i + 1; j < V; j ++) {
                if (!used.contains(pairKey(i,j))) {
                    candidatesToSelect.add(new long[] {i,j});
                }
            }
        }

        Collections.shuffle(candidatesToSelect, rand);

        int limit  = Math.min (extraNeeded, candidatesToSelect.size());
        for (int k = 0; k < limit; k++) {
            int i = (int) candidatesToSelect.get(k)[0];
            int j = (int) candidatesToSelect.get(k)[1];

            // random direction
            if (rand.nextBoolean()) {
                graph.addEdge(i,j, randomWeight(rand));
            }
            else {
                graph.addEdge(j,i, randomWeight(rand));
            }
        }
    }
    

    // Used for sparse, moderate, dense and complete graphs: 
    private static Graph buildRandomGraph (int V, int targetEdge, long seed) {
        Random rand = new Random (seed);    // same seed = same graph every time. 
        Graph graph = new Graph (V);
        Set<Long> usedAlready = new HashSet<>();
        addSpanningTreeEdges(graph, V, rand, usedAlready);  // this gives us V-1 edges altogether

        int extraNeeded = targetEdge - (V-1);
        if (extraNeeded <= 0) { // graph already has what it needs for edges. 
            return graph; 
        }
        // ------------------------------------------------------------------------------------//
        // Here, if more than 25% of all the pairs needed, then shuffle. otherwise, randomly pick. 
        // NOTE: V*(V-1) is fine for now, but if we need numbers past abt 46k, (46k)^2 is almost close to the int overlfow range. 
        // So, for upto 10k and even 20k this is fine, but if we need numbers past 20k, would need another approach. 
        // Fix; just do long(V) * (V-1) so this gets multiplied as long and thus doesn't overlfow. 
        long maxPairs = (long) (V * (V-1)) / (2);
        if (extraNeeded > maxPairs/4) {
            addExtraEdgesByShuffle(graph, V, extraNeeded, rand, usedAlready);
        }
        else {
            addExtraEdgesByRejection(graph, V, extraNeeded, rand, usedAlready);
        }

        return graph;
    }


    // If E is almost the same as V
    public static Graph sparse (int V, long seed) {
        return buildRandomGraph (V, V, seed);
    }

    // If E is V log V
    public static Graph moderate (int V, long seed) {
        int targetEdge = (int)  (Math.round(V * Math.log(V))); 
        return buildRandomGraph(V, targetEdge, seed);
    }

    // If E is 50% of all possible pairs
    public static Graph dense (int V, long seed) {
        // ------------------------------------------------------------------------------------//
        long maxPairs = (long)  ( (V*(V - 1)) / 2 );
        int targetEdge = (int) (maxPairs / 2);
        return buildRandomGraph(V, targetEdge, seed);
    }

    // E = every possible pairs 
    public static Graph complete (int V, long seed) {
        // ------------------------------------------------------------------------------------//
        long maxPairs = (long)  ( (V*(V - 1)) / 2 );
        return buildRandomGraph(V, (int) (maxPairs), seed);
    }

    // Worse Case Scenario
    // forces a 'decreaseKey' almost every time that a vertex finishes. 
    // seed is unused in this case, only here so methods are identical. 
    // 
    public static Graph wrostCase(int V, long seed) {
        Graph graph = new Graph (V);
        
        for (int i = 0; i < V-1; i++) {
            graph.addEdge(i, i+1, 1);   // chain edge: the true shortest path

            for (int j = i+2; j < V; j++ ) {
                graph.addEdge (i, j, 2*V - 2*i);    // bait edge: gets a bit better each time. So forces a decraseKey
            }
        }

        return graph;
    }


}
