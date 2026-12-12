package dijkstra;

/*
Third implementation of dijkstra using the fibonacci heap
- insert and decreaseKey cost amortized O(1) 
- extractMin is O(log V)
- isEmpty costs O(1)

Compared to the binary heap's O(logV), the fibonacci heap costa amortized O(1) for decreaeKey
Comparing both, binary is O((V+E) logV) while fibonacci is O(VlogV + E)

Core idea: don't maintain a strict tree shape like for binary heap
Maintain a collection of trees, each individually heap ordered (parent.dist <= child.dist)
Clean up the unordering only during extractMin, so unlike binary doesn't have to strictly fix the ordering every single time. 
*/

public class FibonacciHeapFringe implements Fringe {
    /*
    A wrapper for a Vertex class specific to our FibonacciheapFringe and fibonacci heap implementatinon of dijkstra
    lives separately as compared to the Vertex rather than adding fields directly to the vertex
    Allows Vertex to be generic when done this way. And that's the whole idea behind making it generic. 
    */
    private static class FibNode{

        final Vertex vertex;

        // The node directly above this ndoe in the tree
        // null if node is a root node. 
        FibNode parent;

        // One cild of this node. just an entry point into this node's lsit of children
        // null if it has no children
        FibNode child;

        //  left and right make Every Sibling group in the fibonacci heap. 
        // Eventually, a doubly linked list is formed between siblings. 
        FibNode left;
        FibNode right;

        // the no of children for a particular fibNode
        int degree;

        // Whether this node has lost a child since the last time it was made a child or had a child cut from it
        // This makes the amortized O(1) argument actually work. 
        // - either had a child cut from it 
        // used in decreaseKey 
        boolean mark;

        FibNode (Vertex vertex) {
            this.vertex = vertex;
            // A brand new node is just it's own entire doubly linked circular list. 
            // So, it's left also points itself and so does it's right
            this.left = this;
            this.right = this; 
        }

    }

    // lookup[id] = the fibnode wrapping the vertex with the corresponding id. 
    // Same O(1) lookup role as heapIndex in the BinaryHeapFringe
    private final FibNode [] lookup; 

    // Pointer to whichever root currently has the smallest distance. 
    // not the proper minimum, just the one we most recently confirmed is one. 
    private FibNode min;

    // no of vertices in the fringe
    private int size;

    FibonacciHeapFringe (int numVertices) {
        lookup = new FibNode [numVertices];
    }

    private void removeFromList (FibNode node) {
        // it's left and right node, no longer piont to it. 
        node.left.right = node.right;
        node.right.left = node.left;

        // it no longer points to it's left and right nodes. 
        // after this, node.right == node will always be true, even if a node did have siblings 
        // if need to know whether soem node had any siblings before removal, need to do it before calling removeFromList. 
        node.left = node;
        node.right = node;
    }

    // places a node to the right of an anchor node. 
    // Assumes the node that we put to the right of an anchor is either a singleton node, or a freshly removed node using removeFromList. 
    private void spliceIntoList (FibNode anchor, FibNode node) {
        if (anchor == null) {
            return; // NOTE:: if anchor is null, meaning the list is empty, this just returns a null and needs to be handled. 
        }

        node.left = anchor;
        node.right = anchor.right;
        anchor.right.left = node;
        anchor.right = node;
    }

    @Override
    public void insert (Vertex v) {
        FibNode node = new FibNode(v);
        lookup[v.id] = node;

        // Drop the new node ito the root list. 
        // here we use min as an anchor to put our node into the root list. 
        // if min is null, spliceIntoList returns a null, and doesn't actually splice into the list. 
        spliceIntoList(min, node);

        // update min if this is the first node or if the node is smaller than what min references towards
        if ( (min == null) || (node.vertex.dist < min.vertex.dist) ) {
            min = node;
        }

        size ++;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // the only place where the heapcondition is stabilized in a way. 
    @Override 
    public Vertex extractMin() {
        FibNode z = min;

        // splicing the children of z into the list that z is currenlty in before removing z from the list. 
        if (z.child != null) {
            FibNode child = z.child;

            // insert the child into the right of min, until ther'es none left. 
            do {
                FibNode next = child.right;
                child.parent = null;
                removeFromList(child);
                spliceIntoList(min,child);
                child = next;
            }
            while (child != z.child);
        }

        // remove z itself from the list
        // figure out if z has any remaining neighbors beofre removing it. 
        FibNode replacement;
        if (z.right == z) {
            replacement = null;
        } 
        else {
            replacement = z.right;
        }
        removeFromList(z);

        // if z was the only root left, and has no more children
        if (replacement == null){
            min = null;
        }
        // Any root that remains is a valid temporary anchor
        // consolidate here will clear out the mess and find the True minimum. 
        else {
            min = replacement;
            consolidate();
        }

        size --;
        lookup[z.vertex.id] = null;
        return z.vertex;
    }

    /*
    Makes some 'child', the child of a 'parent'
    Doesn't compare the two or decide which ones which
    */
    private void link (FibNode child, FibNode parent) {
        removeFromList(child);

        child.parent = parent;
        child.mark = false; 

        // parent had no children 
        // child becomes the parent's one and only children 
        if (parent.child == null) {
            child.left = child;
            child.right = child;
            parent.child = child;
        }
        // parent already has at least one child. splice into that existing circular list. 
        else {
            spliceIntoList(parent.child, child);
        }

        parent.degree++;
    }


    /*
    Rebuild the root list so that no two roots share the same degree, merging same degree trees pairwise and scanning other to find he minimum. 
    Among V total vertices there can only be O(log V) distinct degrees
    Forcing to make it so no two root share the same degree makes this work 
    this is what makes extractMin O(logV) instead of O(V)
    */

    private void consolidate () {
        // first set a max degree. 
        int maxDegree = (int) (Math.log(size) / Math.log(1.618)) + 2;
        FibNode[] degreeTable = new FibNode [maxDegree + 1];

        // put all root into an array first without mergint them. 
        int rootCount = 0;
        FibNode current = min;
        do {
            rootCount++;
            current = current.right;
        }
        while (current != min);

        FibNode[] roots = new FibNode[rootCount];
        current = min;

        for (int i = 0; i < rootCount; i++) {
            roots[i] = current;
            current = current.right;
        }

        // now, go through the roots and the corresponding degree Table. if the table is already occupied, merge the two together (smaller dist being the larger one's root)
        // This keeps going until the current root, and the tree that it represents finds an empty spot. 
        for (FibNode root: roots) {
            FibNode x = root;
            int d = x.degree;
            while (degreeTable[d] != null) {
                FibNode y = degreeTable[d];

                // if y is smaller of the two, swap so x always refers to the smaller one as we use x to be the one that survives as the root. 
                if (y.vertex.dist < x.vertex.dist) {
                    FibNode tmp = x;
                    x = y;
                    y = tmp;
                }
                link (y,x) ; // link takes y as a child, x as the parent. 
                degreeTable[d] = null; // that degree slot becomes empty as the merged tree's degree increments by one. 
                d++;
            }
            degreeTable[d] = x;
        }

        // Finally, rebuild the root list form whatever ended up in the degree Table. 
        // find the real minimum in this step in the same time
        min = null;
        for (FibNode node : degreeTable) {
            if (node == null) {
                continue;
            }
            
            node.left = node;
            node.right = node;
            if (min == null) {
                min = node;
            }
            else {
                spliceIntoList (min, node);
                if (node.vertex.dist < min.vertex.dist) {
                    min = node;
                }
            }
        }
    }

    @Override 
    public void decreaseKey (Vertex v) {
        
        // Assumption here is that v.dist has already been lowered before calling decreaseKey. 
        // DecreaseKey doesn't check to see if it's been lowered explicitly. 
        FibNode node = lookup[v.id];
        FibNode parent = node.parent;

        // if a ndoe has a parent, but the node is smaller than it's parent, just rip the whole node along with it's children if any
        // and just add it alongside the node's parent. 
        if (parent != null && (node.vertex.dist < parent.vertex.dist)) {
            cut (node, parent);
            cascadingCut (parent);
        }

        // check for min
        if (node.vertex.dist < min.vertex.dist) {
            min = node;
        }

    }

    /*
    Detach node from its parents child and make it a root. 
    Called when: 
    - decreaseKey is called if the node got too small for it's parent
    - recursively from within cascadingCut 
    */
    private void cut (FibNode node, FibNode parent) {
        // see if node has siblings before running removeFromList on it so we don't lose the pointer to the sibling. 
        FibNode replacement;
        if (node.right == node) {   // if node is the parent's only child
            replacement = null;     // parent will have no children left. 
        }       
        else {
            replacement = node.right; // any remaining sibling
        } 
        removeFromList(node);

        parent.degree--;
        if (parent.child == node) {
            parent.child = replacement; // parent that previously pointed to node, points to either a sibling or null. 
        }

        node.parent = null; // node is now a root   
        node.mark = false;  // new roots start unmarked, so undo the flag. 
        spliceIntoList(min, node);      // add node to the root list. 

    }

    /*
    Called on a node that just lost a child. 
    NOTE: a non-root node can lose one child without consequence. losing a second one, it gets put into the root list instead. 
        Also, it's parent is also checked the same way unless its already in the root list
    
    Basically mark means ="I've already last one child" when it's true. 
    This is to help trees get too thin, helping keep extractMin at O(log V). 
    */
    private void cascadingCut(FibNode node) {
        FibNode parent = node.parent;

        if (parent == null) {
            return; // node is a root, and hence can lose any number of children. 
        }

        if (!node.mark) {
            node.mark = true;   // if node's mark is false, just make it true since its the first tiem. 
        }
        else {
            cut (node, parent);     // second loss, so cut the node loose. 
            cascadingCut(parent);   // also check the nodes parent all the way upto the root, implementing this very function itself. 
        }
    }


}