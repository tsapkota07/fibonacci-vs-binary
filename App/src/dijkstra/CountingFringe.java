package dijkstra;
/*
A wrapper that just counts the fringe counts. 
DEsign decision was to use a wrapper rather than a counter because thi sway one can implement this and wrap around any fringe 
and passes every call through changed except for decrease key where it adds one to the counter. 


*/

public class CountingFringe implements Fringe {

    private final Fringe delegate;  // The real fringe that does the actual work. 
    private int decreaseKeyCount;   // how many times the decrease key was called. 

    public CountingFringe (Fringe delegate) {
        this.delegate = delegate;
        this.decreaseKeyCount = 0;
    }

    // Just pass through 
    @Override 
    public void insert (Vertex vertex) {
        delegate.insert(vertex);
    }

    @Override 
    public Vertex extractMin () {
        return delegate.extractMin();
    }

    @Override 
    public boolean isEmpty () {
        return delegate.isEmpty();
    }

    @Override 
    public void decreaseKey (Vertex vertex) {
        decreaseKeyCount ++;
        delegate.decreaseKey(vertex);
    }

    public int getDecreaseKeyCount () {
        return decreaseKeyCount;
    }
    
}
