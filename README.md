# Fibonacci vs Binary Heap

This project benchmarks the three different implementations of Dijkstra's Algorithm, namely Fibonacci Heap, Binary Heap and Unordered List Fringe implementations. It does so across sparse, moderate, dense, complete, and an engineered worstCase graphs with up to 10,000 vertices. Binary Heap wins almost everywhere as Fibonacci's theoretical edge doesn't survive its constant-factor overhead in practice. 

## Hwow to Run

From the root, type the following command so that the class files and the .java files are separate and looks better overall
```
javac -d out App/src/dijkstra/*.java
```

After its compiled, run the dijkstra.Main file, which uses the other class files. 
```
java -cp out dijkstra.Main
```

