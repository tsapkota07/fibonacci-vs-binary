package dijkstra;

import java.util.ArrayList;
import java.util.List;

/*
A fringe with min-heap structure.
- insert/extractMin/decreaseKey are all O(log V) here. 
- This implementation of fringe allows O((V+E) logV)). 

EAch nodes' dist is <= both of it's children's distance in here. 
- so, minimum is always at index 0
- this makes extractMin to just read the value at index 0. 

Desing decision: 
- heapIndex is also used as a id here. 
This helps decreaseKey to find where teh vertex is currently in the heap before it can fix the heap around it. 
Could use a linear search, but that defeats the whole purpose of using a binary heap. 
This gives us heapIndex[v.id] in constant time, with the added cost of keeping everything in sync at all times. 
*/

public class BinaryHeapFringe implements Fringe {
    // The heap itself
    // Stored as a list so it can grow if needed . 
    private final List<Vertex> heap = new ArrayList<>();

    private final int[] heapIndex;  // heapIndex[id] gives current position of the vertex with that id inside the heap. 

    BinaryHeapFringe(int numVertices) {
        heapIndex = new int[numVertices];
    }

    @Override 
    public void insert (Vertex v) {
        heap.add(v);
        heapIndex[v.id] = heap.size() - 1;
        // The new vertex starts at the bottom
        // can be smaller than it's parents or ancestors, so bubble up until the heap condition holds. 
        siftUp(heap.size() - 1);
    }

    @Override 
    public Vertex extractMin() {
        // always at the root 
        Vertex min = heap.get(0);

        // 1. move the last element nto the root, then drop the last slot as it's redundant
        int lastIndex = heap.size() - 1;
        swap(0, lastIndex);
        heap.remove (lastIndex);

        // 2. to make sure the heap condition holds, sift down the element currently at index 0, which might not be the smallest as we swapped it out from the last
        // also check to make sure the heap is not empty before doing this for error handling
        if (!heap.isEmpty()) {  // if it isn't the case that the heap is empty
            siftDown(0);
        }

        return min;
    }

    @Override 
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    @Override 
    public void decreaseKey (Vertex v) {
        // the dist of v got smaller and hence this method was called. 
        // call siftUp to satisfy the heap condition in case it's now violated
        siftUp(heapIndex[v.id]);
    }

    /*----------------------- Helper Functions to use throughout the code ------------------------*/

    // Moves the element up wards until it's distance is <= it's parent's distance
    // restore the heap invariant from some vertex dv and upward. 
    private void siftUp (int dv) {
        while (dv > 0) {
            int parent = (dv - 1) / 2;
            if (heap.get(dv).dist < heap.get(parent).dist) {
                swap(dv, parent);
                dv = parent;
            }
            else {
                break;
                // if we get to this, then it means the heap condition holds true. 
            }
        }
    }

    // Moves the element at some index downward until it's both children's dist >= it's own. 
    // opposie of siftUp
    // helps restore the heap variant from some vertex uv and downward. 
    private void siftDown (int uv) {
        int size = heap.size();

        while (true) {
            int left = 2*uv + 1;
            int right = 2*uv +2;
            int smallest = uv;

            // if dist of left vertex in heap is less than dist of smallest in heap. 
            if ( (left<size)  && (heap.get(left).dist < heap.get(smallest).dist) ){
                smallest = left;
            }
            
            // if dist of right vertex in heap is less than dist of smallest in the heap
            if ( (right<size)  &&  (heap.get(right).dist < heap.get(smallest).dist) ) {
                smallest = right;
            }

            if (smallest == uv) {
                // if the heap condition already holds, nothing more to do. 
                // break;
                break;
            }

            swap (uv, smallest) ;
            uv = smallest ;

        }
    }

    // Swap the elements at indices i and j in the heap array 
    // Also keeps the heapIndex in sync for both
    // siftUp, siftDown, extractMin use this to make sure the heap is in sync and also to swap. 
    private void swap (int i, int j) {
        Vertex tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);

        // make sure its a true swap, also changing the heapIndex for their ids. 
        heapIndex[heap.get(i).id] = i;
        heapIndex[heap.get(j).id] = j;
    }



}