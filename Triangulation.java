import acm.graphics.*;
import acm.util.*;
import java.awt.*;
import java.util.*;

/**
 * A triangulation is a collection of vertices (Nodes), edges (Edge), and triangles (Triangle).
 * 
 * @Ziyi Liu
 */
import java.awt.*;

public class Triangulation extends GCompound
{
    static final boolean PRINT_OUT = false; 
    // constants
    private static final int
    CIRC_SIZE = 400,
    DOT_SIZE = 7;
    // instance variables
    private int n = 11; // number of nodes
    private Node[] node; // nodes
    private Edge[] hull; // convex hull

    private Edge[] line; // inner edges
    private int lineN = 0; // number of inner edges

    private Edge[] flipped; // array of flipped edges
    private int flippedN = 0; // number of edges flipped
    private Edge[] created; // array of created edges
    private GLabel[] label; // array of labels on flipped edges

    private Triangle[] triangle; // triangles
    private int triaN = 0; // number of triangles
    private RandomGenerator rand;
    private String treeRep;
    private String rep; // bracket based rep of the triangulation
    private int repN; // rep in numerical value

    TriangulationFlip game;
    
    /**
     * calculate total degree of every node
     */
    public void calcDeg(Set[] deg) {
        for (Edge e: line) {
            //System.out.println(e);
            if (!deg[e.startIndex].contains(e.endIndex)) deg[e.startIndex].add(e.endIndex);
            else deg[e.startIndex].remove(e.endIndex);
            if (!deg[e.endIndex].contains(e.startIndex)) deg[e.endIndex].add(e.startIndex);
            else deg[e.endIndex].remove(e.startIndex);
        }
    }
    
    

    /**
     * Constructor for objects of class Triangulation
     */
    public Triangulation(int n, RandomGenerator rand, TriangulationFlip game)
    {
        this.n = n;
        this.rand = rand;
        this.game = game;
        refresh();
    }
    
    public void refresh() {

        node = new Node[n]; // nodes
        hull = new Edge[n]; // convex hull

        line = new Edge[n-3]; // inner edges
        lineN = 0;

        flipped = new Edge[n*n]; // flipped edges
        flippedN = 0;
        created = new Edge[n*n]; // created edges
        label = new GLabel[n*n]; // labels on flipped edges

        triangle = new Triangle[n-2]; // triangles
        triaN = 0;

        // add nodes
        for (int i = 0; i < n; i++) {
            double a = i*360.0/n+90;
            Color color = Color.BLACK;
            Node dot = new Node(i, DOT_SIZE, DOT_SIZE, color);
            add(dot, 
                CIRC_SIZE/2*GMath.cosDegrees(a),
                -CIRC_SIZE/2*GMath.sinDegrees(a));
            node[i] = dot;

            GLabel l = new GLabel(""+i);
            add(l, 
                (CIRC_SIZE/2+15)*GMath.cosDegrees(a)-l.getWidth()/2,
                (-CIRC_SIZE/2-15)*GMath.sinDegrees(a)+l.getHeight()/2);
        }

        // add edges on hull
        for (int i = 0; i < n; i++) {
            int j = i+1;
            if (j > n-1) j = j - n; // endpoint index
            Edge e = new Edge(i, j, node[i].getX(), node[i].getY(), 
                    node[j].getX(), node[j].getY(), this);
            add(e);
            hull[i] = e;
        }
        
        //if (line[0] != null) drawLabels();

    }
    
    public void drawLabels() {
        //game.calcDegree(this);
        
        for (int i = 0; i < n; i++) {
            double a = i*360.0/n+90;
            
            GLabel l = new GLabel(""+i);
            //System.out.println("----" + game.totalDeg[i] + " " + game.maxDeg);
            Color color = (game.totalDeg[i].size() == game.maxDeg)?Color.RED:Color.BLACK;
            l.setColor(color);
            add(l, 
                (CIRC_SIZE/2+15)*GMath.cosDegrees(a)-l.getWidth()/2,
                (-CIRC_SIZE/2-15)*GMath.sinDegrees(a)+l.getHeight()/2);
        }
    }

    // remove all flipped edges and color the newest edge black
    public void fix() {
        // remove all flipped edges
        for (int i = 0; i < flippedN; i++) {
            remove(flipped[i]); 
            //flipped[i].setColor(Color.WHITE);
            remove(label[i]);
        }
        flippedN = 0;

        // change color of the newest edge to black
        for (int i = 0; i < lineN; i++) {
            line[i].setColor(Color.black); 
        }

    }

    public Triangulation clone2() {
        Triangulation t = new Triangulation(n, rand, game);

        // copy lines
        for (int i = 0; i < lineN; i++) {
            t.addLine(line[i].getStartIndex(), line[i].getEndIndex(), line[i].getColor());
        }

        // copy flipped edges and their labels
        for (int i = 0; i < flippedN; i++) {
            int v1 = flipped[i].getStartIndex();
            int v2 = flipped[i].getEndIndex();

            t.addFlippedLabel(v1, v2, flipped[i].getColor());
        }

        // copy created edges
        for (int i = 0; i < flippedN; i++) {
            boolean isInLine; // created[i] is in array line or in flipped
            int eIndex; // index of created[i] in line or flipped
            int lineIndex = findLineIndex(created[i]);
            if ( lineIndex >= 0) {
                eIndex = lineIndex;
                isInLine = true;
            } else {
                eIndex = findFlippedIndex(created[i]);
                isInLine = false;
            }

            t.addCreated(i, isInLine, eIndex);
        }

        // copy triangles
        for (int i = 0; i < triaN; i++) {
            t.addTriangle(triangle[i].getV1(), triangle[i].getV2(), triangle[i].getV3());
        }

        t.computeRep();
        return t;
    }

    // add an edge
    private void addLine(int v1, int v2, Color color) {
        line[lineN] = new Edge(v1, v2, node[v1].getX(), node[v1].getY(), 
            node[v2].getX(), node[v2].getY(), this);
        add(line[lineN]);
        line[lineN].setColor(color);

        lineN++;
    }

    // add a flipped edge with given color and a numnerical label 
    private void addFlippedLabel(int v1, int v2, Color color) {

        boolean found = false;
        // if the flipped edge is also in array line, just use it
        for (int i = 0; i < lineN; i++) {
            if (line[i].match(v1, v2)) {
                flipped[flippedN] = line[i];
                found = true;
            }
        }

        // if not, create a new edge
        if (!found) { 
            flipped[flippedN] = new Edge(v1, v2, node[v1].getX(), node[v1].getY(), 
                node[v2].getX(), node[v2].getY(), this);
            add(flipped[flippedN]);
        }

        flipped[flippedN].setColor(color);

        //created[flippedN].setColor(createdE.getColor());
        label[flippedN] = createLabel(flipped[flippedN], flippedN);

        flippedN++;
    }

    // add a created edge to the array created
    private void addCreated(int index, boolean isInLine, int eIndex) {
        if (isInLine) {  // created[i] is in array line 
            created[index] = line[eIndex]; 
        } else { // created[i] is in array flipped
            created[index] = flipped[eIndex]; 
        }
    }

    // create a triangle
    private void addTriangle(int v1, int v2, int v3) {
        triangle[triaN] = new Triangle(v1, v2, v3);

        triaN++;
    }

    // find the given edge in the array line
    private int findLineIndex(Edge e) {
        for (int i = 0; i < lineN; i++) {
            if (line[i].match(e.getStartIndex(), e.getEndIndex())) return i;
        } 
        return -1;
    }

    // find the given edge in the array flipped
    private int findFlippedIndex(Edge e) {
        for (int i = 0; i < flippedN; i++) {
            if (flipped[i].match(e.getStartIndex(), e.getEndIndex())) return i;
        }
        return -1;
    }

    // create a random triangulation
    public void randTraingulate() {
        traingulate(node, hull, n);
        computeRep();
    }

    // compute a random triangulation
    public void readTraingulate(String str) {


        String[] ss = str.split("a", -2);
        int[][] edge = new int[n-3][2];
        int edgeN = 0;

        Stack<Integer> stack = new Stack<Integer>();

        for (int i = 0; i < ss.length; i++) {
            String s = ss[i];
            for (int j = 0; j < s.length(); j++) {
                if (s.charAt(j) == '(') stack.push(i);
                if (s.charAt(j) == ')') {
                    int k = stack.pop();

                    edge[edgeN][0] = k;
                    edge[edgeN][1] = i;
                    edgeN++;
                }

            }
        }

        traingulateFromLine(node, hull, n, edge);

        computeRep();
        if (PRINT_OUT) System.out.println(treeRep + " | " + rep + " | " + repN);
    }

    /**
     * flip the inner edge in the array line that contains the mouse point
     * 
     * @param  point   the mouse point
     */
    public int findEdge(GPoint point)
    {
        for (int i = 0; i < lineN; i++) {
            if (line[i].contains2(getLocalPoint(point))) {
                return i;
            }
        }
        return -1;
    }

    // flip the edge at lineIndex in the line array
    public Edge flip(int lineIndex) {
        // turn all previously flipped edges brighter
        for (int i =0; i < flippedN; i++) {
            flipped[i].setColor(flipped[i].getColor().brighter());
        }
        // turn the most recent previous created edge from green to blue
        if (flippedN > 0) created[flippedN-1].setColor(Color.BLUE);

        Edge edge = line[lineIndex]; // the edge to be flipped
        int[] tria = new int[2]; // index of triangles containing e
        int k = 0;

        // find indices of the two triangles containing edge
        for (int i = 0; i < triaN; i++) {
            if (triangle[i].contains(edge)) {
                tria[k] = i;
                k++;
            }
        }

        int oppoEdge0 = triangle[tria[0]].oppose(edge); // indedx of node opposing edge in tria[0]
        int oppoEdge1 = triangle[tria[1]].oppose(edge); // indedx of node opposing edge in tria[1]
        int start0 = triangle[tria[0]].start(edge); // indedx of start node of edge in tria[0]
        int end0 = triangle[tria[0]].end(edge); // indedx of end node of edge in tria[0]

        if (oppoEdge0 > oppoEdge1) { // swap so that v1 < v2
            int tmp = oppoEdge0;
            oppoEdge0 = oppoEdge1;
            oppoEdge1 = tmp;
        }

    
        // new edge created by flip, color it green
        Edge e = new Edge(oppoEdge0, oppoEdge1, 
                node[oppoEdge0].getX(), node[oppoEdge0].getY(),
                node[oppoEdge1].getX(), node[oppoEdge1].getY(), this);
        add(e);
        e.setColor(Color.RED);

        // replace edge
        delete(edge, e);
        line[lineIndex] = e;

        // replace triangle, must draw a pic to understand the geometry
        triangle[tria[0]] = new Triangle(oppoEdge0, oppoEdge1, end0); 
        triangle[tria[1]] = new Triangle(oppoEdge1, oppoEdge0, start0);

        // search the array line to find the neighboring edges of the flipped edge 
        // and swap then to the beginning of the array line
        // ignore if the neighor is on the convex hull
        int[] neighbor = new int[4];
        int neighborCnt = 0;
        for (int i = 0; i < lineN; i++) {
            if (line[i].match(oppoEdge0, edge.getStartIndex()) ||
            line[i].match(oppoEdge0, edge.getEndIndex()) ||
            line[i].match(oppoEdge1, edge.getStartIndex()) ||
            line[i].match(oppoEdge1, edge.getEndIndex())
            ) {
                neighbor[neighborCnt] = i;
                neighborCnt++;
            }
        }
        // do the swap
        for (int i = 0; i < neighborCnt; i++) {
            Edge tmp = line[i];
            line[i] = line[neighbor[i]];
            line[neighbor[i]] = tmp;
        }

        computeRep();
        //drawLabels();
        return e;
    }

    // remove edge and add newEdge
    private void delete(Edge edge, Edge newEdge) {
        edge.setColor(Color.orange);
        flipped[flippedN] = edge; // add flipped edge to array
        created[flippedN] = newEdge; // add created edge to array

        // create a label for the flipped edge
        label[flippedN] = createLabel(edge, flippedN);

        flippedN ++; // currentN is the same as counter
    }

    // add a numerical label to a flipped edge
    private GLabel createLabel(Edge edge, int flippedN) {
        double x = edge.getStartPoint().getX()/2 + edge.getEndPoint().getX()/2;
        double y = edge.getStartPoint().getY()/2 + edge.getEndPoint().getY()/2;
        GLabel aLabel = new GLabel(""+(flippedN+1));
        aLabel.setColor(Color.red);
        add(aLabel, x-aLabel.getWidth()/2, y+aLabel.getHeight()/2);
        return aLabel;
    }

    // triangulate the vertex set inside the convex hull
    private void traingulate(Node[] vertex, Edge[] edge, int m) {
        if (m < 3) {
            System.out.println("Error: traingulate polygon less than 3.");
            return;
        }
        if (m == 3) { // have a triangle, save it
            triangle[triaN] = new Triangle(vertex[0].getIndex(), vertex[1].getIndex(), vertex[2].getIndex());
            triaN++;
            return;
        }

        // create indices of the next edge
        int v1, v2;

        // randomly find a bisection
        v1 = rand.nextInt(m);
        do {
            v2 = rand.nextInt(m);
        } while (Math.abs(v1 - v2) <= 1 || Math.abs(v1 - v2) == m-1);

        if (v1 > v2) { // swap so that v1 < v2
            int tmp = v1;
            v1 = v2;
            v2 = tmp;
        }

        // add a new edge between v1 and v2
        Edge e = new Edge(vertex[v1].getIndex(), vertex[v2].getIndex(), 
                vertex[v1].getX(), vertex[v1].getY(),
                vertex[v2].getX(), vertex[v2].getY(), this);
        add(e);
        line[lineN] = e;
        lineN++;

        int m1 = v2-v1+1;
        Node[] vertex1 = new Node[m1];
        Edge[] edge1 = new Edge[m1];

        // copy vertex and edge to the first subarea fro, v1 to v2
        for (int i = 0; i < m1; i++) {
            vertex1[i] = vertex[i+v1];
            edge1[i] = edge[i+v1];
        }
        edge1[m1-1] = e; // the last edge is the new edge

        int m2 = m-(v2-v1)+1;
        Node[] vertex2 = new Node[m2];
        Edge[] edge2 = new Edge[m2];

        // copy vertex and edge to the second subarea from v2 wrap around to v1
        for (int i = 0; i < m2; i++) {
            int k = i+v2;
            if (k > m-1) k -= m;

            vertex2[i] = vertex[k];
            edge2[i] = edge[k];
        }
        edge2[m2-1] = e; // the last edge is the new edge    

        // recursively triangulate two subareas
        traingulate(vertex1, edge1, m1);
        traingulate(vertex2, edge2, m2);

    }
    
    
    // triangulate the vertex set inside the convex hull
    private void traingulateFromLine(Node[] vertex, Edge[] edge, int m, int[][] inputEdge) {
        if (m < 3) {
            System.out.println("Error: traingulate polygon less than 3.");
            return;
        }
        if (m == 3) { // have a triangle, save it
            triangle[triaN] = new Triangle(vertex[0].getIndex(), vertex[1].getIndex(), vertex[2].getIndex());
            triaN++;
            return;
        }

        // create indices of the next edge
        int v1 = -1, v2 = -1;
        
        for (int i = 0; i < inputEdge.length; i++) {
            v1 = -1;
            v2 = -1;
            int start = inputEdge[i][0];
            int end = inputEdge[i][1];
            
            for (int j = 0; j < m; j++) {
                if (vertex[j].getIndex() == start) v1 = j;
                if (vertex[j].getIndex() == end) v2 = j;
            }
            
            if (v1 >= 0 && v2 >= 0 && Math.abs(v1 - v2) > 1 && Math.abs(v1 - v2) != m-1) { // edge exists and not in hull
                break;
            }
        }

        if (v1 > v2) { // swap so that v1 < v2
            int tmp = v1;
            v1 = v2;
            v2 = tmp;
        }

        // add a new edge between v1 and v2
        Edge e = new Edge(vertex[v1].getIndex(), vertex[v2].getIndex(), 
                vertex[v1].getX(), vertex[v1].getY(),
                vertex[v2].getX(), vertex[v2].getY(), this);
        add(e);
        line[lineN] = e;
        lineN++;

        int m1 = v2-v1+1;
        Node[] vertex1 = new Node[m1];
        Edge[] edge1 = new Edge[m1];

        // copy vertex and edge to the first subarea fro, v1 to v2
        for (int i = 0; i < m1; i++) {
            vertex1[i] = vertex[i+v1];
            edge1[i] = edge[i+v1];
        }
        edge1[m1-1] = e; // the last edge is the new edge

        int m2 = m-(v2-v1)+1;
        Node[] vertex2 = new Node[m2];
        Edge[] edge2 = new Edge[m2];

        // copy vertex and edge to the second subarea from v2 wrap around to v1
        for (int i = 0; i < m2; i++) {
            int k = i+v2;
            if (k > m-1) k -= m;

            vertex2[i] = vertex[k];
            edge2[i] = edge[k];
        }
        edge2[m2-1] = e; // the last edge is the new edge    

        // recursively triangulate two subareas
        traingulateFromLine(vertex1, edge1, m1, inputEdge);
        traingulateFromLine(vertex2, edge2, m2, inputEdge);

    }

    // compute the representation of the triangulation as a sequence of open and closing brackets 
    private void computeRep() {
        // first compute the tree representation, as an exmaple: 
        // in a hexigon, when all diagonal are from 0, the tree representation is
        // (((aa)a)a)a = (((()))). See notes for details
        String[] treeRepArray = new String[n];
        for (int i = 0; i < n; i++) {
            treeRepArray[i] = "";      
        }

        for (int i = 0; i < lineN; i++) {
            int s = line[i].getStartIndex();
            int e = line[i].getEndIndex();

            if (s > e) { // swap so that s < e
                int tmp = s;
                s = e;
                e = tmp;
            }

            treeRepArray[s] = treeRepArray[s] + "(";
            treeRepArray[e] = ")" + treeRepArray[e];
        }

        treeRep = treeRepArray[0];
        for (int i = 1; i < n; i++) {
            treeRep += ("a" + treeRepArray[i]);      
        }

        //System.out.println(treeRep);

        rep = TreeRepToRep(treeRep);

        //System.out.println(rep);

        repN = Integer.parseInt(rep, 2);

        //System.out.println(repN);

    }

    // convert tree rep str to bracket rep
    private String TreeRepToRep(String str) {
        int len = str.length();
        if (len <= 1) return ""; 
        char firstChar = str.charAt(0);
        if (firstChar == 'a') {
            return "01" + TreeRepToRep(str.substring(1, len));
        } else { // firstChar is (
            int closing = findMatchingClosingBracket(str);
            if (closing == len-1) { // removing the pair of brackets if they encloses thge whose thing
                return TreeRepToRep(str.substring(1, len-1));
            }
            return "0" + TreeRepToRep(str.substring(1, closing)) + "1" + TreeRepToRep(str.substring(closing+1, len));
        }
    }

    // find matching closing bracket in String str, assuming the first char is (
    private int findMatchingClosingBracket(String str) {
        int openBracketN = 1;
        for (int i = 1; i < str.length(); i++) {
            if (str.charAt(i) == ')') {
                if (openBracketN == 1) { // match is found
                    return i;
                } else { // an inner pair is found
                    openBracketN --;
                }
            } else if (str.charAt(i) == '(') {
                openBracketN ++;
            }
        }
        return -1; // something is wrong
    }

    // return the tree rep
    public String getTreeRep() {
        return treeRep;
    }

    // return the rep
    public String getRep() {
        return rep;
    }

    // return the repN
    public int getRepN() {
        return repN;
    }

    // check if two triangulations are equivalent
    public boolean IsEquivalent(Triangulation t) {
        return rep.equals(t.getRep());
    }

    public Edge[] getLines() {
        return line;
    }

    public int getLineN() {
        return lineN;
    }

    public boolean containsEdge(Edge e) {
        for (int i = 0; i < lineN; i++) {
            if (line[i].match(e.getStartIndex(), e.getEndIndex())) {
                return true;
            }
        }
        return false;
    }
}
