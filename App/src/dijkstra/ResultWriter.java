package dijkstra;

// imports
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

/*
Class to write the benchmark results to a CSV file. 
Writes one row at a time rather than at the end in case of a crash. Since the full experiment does take a long time, this helps us get 
some data and recognize some form of ideal max to prevent crashes. 

Implements AutoClosable so that the writer will close the file automatically. 
*/
public class ResultWriter implements AutoCloseable {


    private final PrintWriter writer;

    // Open or Overwrite the CSV File: 
    // 
    public ResultWriter (String filePath) throws IOException {
        File file = new File(filePath);
        File parentDir = file.getParentFile();

        if (parentDir != null) {
            parentDir.mkdirs();     // Create result if it doesn't yet exist. 
        }

        writer = new PrintWriter(new FileWriter(filePath));
    }

    // Columns. Written first and once at the top
    public void writeColumnHeader() {
        writer.println("graphType,V,E,seed,fringe,trial,elaspedTime,decreaseKeyCount");
        writer.flush(); // save to the disk. 
    }

    // One result gets saved to a single row
    public void writeRow (String graphType, int V, int E, long seed, String fringeName, int trial, long elaspedTime, long decreaseKeyCount) {
        writer.println(graphType + "," + V + "," + E + "," + seed + "," + fringeName + "," + trial + "," + elaspedTime + "," + decreaseKeyCount);
        writer.flush ();
    }


    @Override
    // Called automatically at the end along with try-with-resources
    public void close() {
        writer.close();
    }
    
}
