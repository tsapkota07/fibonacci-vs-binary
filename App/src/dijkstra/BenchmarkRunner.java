package dijkstra;
import java.util.function.Supplier;
/*
Run the warmup/measured loop for one pairing of (graph, fringe-type). 
Design decision: a fresh fringe is made for each trial, but inside the timing region though. The reason is cause fringe
    construction is also counted as a part of the cost we're comparing between between teh three implementations, not 
    something we need to hide. Also, reusing the same fringe would not reset the fringe's own internal structure even though 
    we do get vertices reset on every solve() call. 

NOTE: FringeFactory is a Supplier<Fringe> and not a fringe instance itself because of this reason. Each of the call using 
    get() should hadn back a new fringe object. 
*/

public class BenchmarkRunner {
    // Always start from 0 vertex. All of our graphs construction ensures every other vertex is reachable for zero so this is consistent. 
    private static final int SOURCE_VERTEX = 0;

    // REturns the time in nanoseconds for each measured run. 
    public static long[] run (Graph graph, Supplier<Fringe> fringeFactory, int warmup, int measured) {

        // Just Warmup first: do run but don't record. 
        for (int i = 0; i < warmup; i++) {
            Fringe fringe = fringeFactory.get();
            DijkstraSolver.solve (graph, fringe, SOURCE_VERTEX);
        }

        // Now the measured one. Measures time fringe creation plus solve time. 
        long[] elaspedTime = new long [measured];   // elasped time is in nanoseconds
        for (int i =0; i < measured; i++) {
            long start = System.nanoTime();
            Fringe fringe = fringeFactory.get();
            DijkstraSolver.solve(graph, fringe, SOURCE_VERTEX);
            long end = System.nanoTime();

            elaspedTime[i] = end - start;
        }

        return elaspedTime;
    }
}
