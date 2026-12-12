package dijkstra;

import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.nio.file.Paths; // nio for other systems. 

/*
For each graph type, the main file does the following: 
For each V: 
    1. Build one graph on a fixed seed. All three fringes use the same graph, so the comparison is fair. 
    2. For each fringe: 
        - run the timed benchmark (this includes both the warmup and the measured)
        - do one extra untimed run to also count decreaseKey calls. 
        - write one CSV row per measured trial. 


*/
public class Main {

    // Fixed seed: same graph every time we run the program. 
    // L means java will treat this as a 64 bit long and wont' use int convention. 
    // private static final long SEED = 1L;    // Results 1
    // private static final long SEED = 2L;    // Results 2
    // private static final long SEED = 3L;    // Results 3
    // private static final long SEED = 4L;    // Results 4
    // private static final long SEED = 5L;    // Results 5
    // private static final long SEED = 6L;    // Results 6
    // private static final long SEED = 7L;    // Results 7
    // private static final long SEED = 8L;    // Results 8
    // private static final long SEED = 9L;    // Results 9
    // private static final long SEED = 10L;    // Results 10
    private static final long SEED = 120L;    // Random Tests



    // Fixed file name
    private static final String RESULTS_DIR = "Results";
    // private static final String CSV_FILENAME = "results01.csv"; 
    // private static final String CSV_FILENAME = "results02.csv"; 
    // private static final String CSV_FILENAME = "results03.csv"; 
    // private static final String CSV_FILENAME = "results04.csv"; 
    // private static final String CSV_FILENAME = "results05.csv"; 
    // private static final String CSV_FILENAME = "results06.csv"; 
    // private static final String CSV_FILENAME = "results07.csv"; 
    // private static final String CSV_FILENAME = "results08.csv"; 
    // private static final String CSV_FILENAME = "results09.csv"; 
    // private static final String CSV_FILENAME = "results10.csv"; 
    private static final String CSV_FILENAME = "tempRequests.csv"; 


    // V values to test
    // Since Dense, Complete and Sparse have abt v^2 edges, they stop at 1000 for now. Sparse stops at 5k. 
    // private static final int[] SPARSE_V = {100, 500, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000, 7500, 10000};
    // private static final int[] DENSE_V  = {100, 500, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000, 7500, 10000};
    private static final int[] SPARSE_V = {100, 500, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000};
    private static final int[] DENSE_V  = {100, 500, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500, 5000};



    public static void main (String[] args) throws IOException {
        // try with resources: lcoses the CSV file automatically at the end
        try (ResultWriter resultWriter = new ResultWriter(Paths.get(RESULTS_DIR, CSV_FILENAME).toString() ))  {
            resultWriter.writeColumnHeader();

            runGraphType (resultWriter, "sparse", SPARSE_V, GraphGenerator::sparse);
            runGraphType (resultWriter, "moderate", SPARSE_V, GraphGenerator::moderate);
            runGraphType (resultWriter, "dense", DENSE_V, GraphGenerator::dense);
            runGraphType (resultWriter, "complete", DENSE_V, GraphGenerator::complete);
            runGraphType (resultWriter, "worstCase", DENSE_V, GraphGenerator::wrostCase);
        }
    }

    // Runs every V for one graph type
    // generator means which Graphgenerator method to use (takes V and seed and then returns a graph)
    private static void runGraphType (ResultWriter writer, String graphType, int[] vertexCounts, BiFunction<Integer, Long, Graph> generator) {

        for (int V : vertexCounts) {
            Graph graph = generator.apply(V, SEED);
            int E = countEdges (graph);

            // The no of runs to run
            // Since v = 1500 is slow, do fewer runs. Everything else is just normal amount. 
            int warmup = 5;
            int measured = 10;
            // if (V == 1500) {
            //     measured = 5; 
            //     warmup = 3;
            // }
            // else {
            //     measured = 10;
            //     warmup = 5; 
            // }

            // Test all three of the fringes on the same graph. 
            runFringe(writer, graphType, V, E, "UnorderedList", () -> new UnorderedListFringe(), graph, warmup, measured);
            runFringe(writer, graphType, V, E, "BinaryHeap", () -> new BinaryHeapFringe(graph.size()), graph,warmup, measured);
            runFringe(writer, graphType, V, E, "FibonacciHeap", () -> new FibonacciHeapFringe(graph.size()), graph,warmup, measured);

            // just tracking progress and showing it in te terminal
            System.out.println("Finished " + graphType + " V=" + V + " E=" + E);
        }
    }

    // Runs one fringe on one graph and then writes the results. 
    private static void runFringe (ResultWriter writer, String graphType, int V, int E, String fringeName, Supplier<Fringe> fringeFactory, Graph graph, int warmup, int measured) {
        
        // timed runs
        long[] elaspedTimes = BenchmarkRunner.run(graph, fringeFactory, warmup, measured);

        // A single untimed run to count the decreaseKey calls
        // if the same graph and same fringe is there, then it gives us the same count every time, so one count works for all the rows. 
        CountingFringe countingFringe = new CountingFringe(fringeFactory.get());
        DijkstraSolver.solve(graph, countingFringe, 0);
        long decreaseKeyCount = countingFringe.getDecreaseKeyCount();

        // one csv row for every measured trial
        for (int trial = 0; trial < elaspedTimes.length ; trial++){
            writer.writeRow(graphType, V, E, SEED, fringeName, trial + 1, elaspedTimes[trial], decreaseKeyCount);
        }
    }

    // Total edges = sum of every vertex's outgoing edge list
    private static int countEdges (Graph graph) {
        int total = 0;
        for (int i = 0; i < graph.size() ; i++) {
            total += graph.adj.get(i).size();   
        }

        return total;
    }

    
}