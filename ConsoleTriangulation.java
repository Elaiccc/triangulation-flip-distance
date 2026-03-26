import acm.graphics.*;
import acm.util.*;
import java.awt.*;
import java.util.*;

/**
 * Triangulation in a non-graphical setting.
 * A triangulation is represented by an encoded tree rep e.g., a((aa)a), which has a corresponding bracket rep ()(()) (or 010011 in binary form)
 * 
 * @Ziyi Liu
 */
public class ConsoleTriangulation
{
    static final boolean PRINT_OUT = false; 
    // instance variables
    private int n; // number of nodes

    private int[][] edge; // each edge is a pair of indices of end points
    private int edgeN = 0; // number of inner edges

    private ConsoleTriangle[] triangle; // triangles
    private int triaN = 0; // number of triangles

    private Random rand;
    private String treeRep, rep; // bracket based rep of the triangulation
    private int repN; // rep in numerical value

    /**
     * Constructor for objects of class Triangulation
     */
    public ConsoleTriangulation(int n, Random rand)
    {
        this.n = n;
        this.rand = rand;

        edge = new int[n-3][2]; // each edge is a pair of indices of end points
        triangle = new ConsoleTriangle[n-2]; // triangles
        triaN = 0;
    }

    // compute a random triangulation
    public void randTraingulate() {
        char[] a = new char[n-1];
        Arrays.fill(a, 'a');

        int[] vertex = new int[n];
        int[][] hull = new int[n][2];
        // add edges on hull
        for (int i = 0; i < n; i++) {
            vertex[i] = i;
            int j = i+1;
            if (j > n-1) j = j - n; // endpoint index

            hull[i][0] = i;
            hull[i][1] = j;
        }

        traingulate(vertex, hull, n);

        computeRep();
        if (PRINT_OUT) System.out.println(treeRep + " | " + rep + " | " + repN);
    }
    
    // compute a random triangulation
    public void readTraingulate(String str) {
        char[] a = new char[n-1];
        Arrays.fill(a, 'a');

        int[] vertex = new int[n];
        int[][] hull = new int[n][2];
        // add edges on hull
        for (int i = 0; i < n; i++) {
            vertex[i] = i;
            int j = i+1;
            if (j > n-1) j = j - n; // endpoint index

            hull[i][0] = i;
            hull[i][1] = j;
        }
        
        String[] ss = str.split("a", -2);

        Stack<Integer> stack = new Stack<Integer>();
        
        
        for (int i = 0; i < ss.length; i++) {
            String s = ss[i];
            for (int j = 0; j < s.length(); j++) {
                if (s.charAt(j) == '(') stack.push(i);
                if (s.charAt(j) == ')') {
                    int k = stack.pop();
                    edge[edgeN][0] = vertex[k];
                    edge[edgeN][1] = vertex[i];
                    edgeN++;
                }
        
        
            }
        }

        traingulateFromEdge(vertex, hull, n);

        computeRep();
        if (PRINT_OUT) System.out.println(treeRep + " | " + rep + " | " + repN);
    }

    public ConsoleTriangulation clone2() {
        ConsoleTriangulation t = new ConsoleTriangulation(n, rand);
        t.setReps(treeRep, rep, repN); 
        // copy edges
        for (int i = 0; i < edgeN; i++) {
            t.addEdge(edge[i][0], edge[i][1]);
        }

        // copy triangles
        for (int i = 0; i < triaN; i++) {
            t.addTriangle(triangle[i].getV1(), triangle[i].getV2(), triangle[i].getV3());
        }

        return t;
    }

    // add an edge
    private void addEdge(int v1, int v2) {
        edge[edgeN][0] = v1; 
        edge[edgeN][1] = v2;

        edgeN++;
    }

    // add a triangle
    private void addTriangle(int v1, int v2, int v3) {
        triangle[triaN] = new ConsoleTriangle(v1, v2, v3);

        triaN++;
    }

    public void setReps(String treeRep, String rep, int repN) {
        this.treeRep = treeRep;
        this.rep = rep;
        this.repN = repN;
    }

    // flip the edge at lineIndex in the line array
    public int[] flip(int edgeIndex) {

        int[] flipped = new int[]{edge[edgeIndex][0], edge[edgeIndex][1]}; // the edge to be flipped
        int[] tria = new int[2]; // index of triangles containing e
        int k = 0;

        // find indices of the two triangles containing edge
        for (int i = 0; i < triaN; i++) {
            if (triangle[i].contains(flipped[0], flipped[1])) {
                tria[k] = i;
                k++;
            }
        }

        int oppoEdge0 = triangle[tria[0]].oppose(flipped[0], flipped[1]); // indedx of node opposing edge in tria[0]
        int oppoEdge1 = triangle[tria[1]].oppose(flipped[0], flipped[1]); // indedx of node opposing edge in tria[1]
        int start0 = triangle[tria[0]].start(flipped[0], flipped[1]); // indedx of start node of edge in tria[0]
        int end0 = triangle[tria[0]].end(flipped[0], flipped[1]); // indedx of end node of edge in tria[0]

        if (oppoEdge0 > oppoEdge1) { // swap so that v1 < v2
            int tmp = oppoEdge0;
            oppoEdge0 = oppoEdge1;
            oppoEdge1 = tmp;
        }

        edge[edgeIndex][0] = oppoEdge0;
        edge[edgeIndex][1] = oppoEdge1;

        // replace triangle, must draw a pic to understand the geometry
        triangle[tria[0]] = new ConsoleTriangle(oppoEdge0, oppoEdge1, end0); 
        triangle[tria[1]] = new ConsoleTriangle(oppoEdge1, oppoEdge0, start0);

        // search the array line to find the neighboring edges of the flipped edge 
        // and swap then to the beginning of the array line
        // ignore if the neighor is on the convex hull
        int[] neighbor = new int[4];
        int neighborCnt = 0;
        for (int i = 0; i < edgeN; i++) {
            if (edgeMatch(edge[i][0], edge[i][1], oppoEdge0, flipped[0]) ||
                edgeMatch(edge[i][0], edge[i][1], oppoEdge0, flipped[1]) ||
                edgeMatch(edge[i][0], edge[i][1], oppoEdge1, flipped[0]) ||
                edgeMatch(edge[i][0], edge[i][1], oppoEdge1, flipped[1])
            ) {
                neighbor[neighborCnt] = i;
                neighborCnt++;
            }
        }
        // do the swap
        for (int i = 0; i < neighborCnt; i++) {
            int[] tmp = new int[2];
            tmp[0] = edge[i][0];
            tmp[1] = edge[i][1];

            edge[i][0] = edge[neighbor[i]][0];
            edge[i][1] = edge[neighbor[i]][1];

            edge[neighbor[i]][0] = tmp[0];
            edge[neighbor[i]][1] = tmp[1];
        }

        //System.out.print("flipping " + flipped[0] +"-"+flipped[1] + " on " + treeRep);
        computeRep();
        //System.out.println(" produces " + oppoEdge0 +"-"+oppoEdge1 + " on " + treeRep);
        
        return new int[]{oppoEdge0, oppoEdge1};
    }

    private boolean edgeMatch(int s1, int e1, int s2, int e2) {
        return (s1==s2 && e1==e2) || (s1==e2 && e1==s2);
    }

    // triangulate the vertex set inside the convex hull
    private void traingulate(int[] vertex, int[][] hull, int m) {
        assert m >= 3:"Error: traingulate polygon less than 3.";

        if (m == 3) { // have a triangle, save it
            triangle[triaN] = new ConsoleTriangle(vertex[0], vertex[1], vertex[2]);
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
        edge[edgeN][0] = vertex[v1];
        edge[edgeN][1] = vertex[v2];
        edgeN++;

        int m1 = v2-v1+1;
        int[] vertex1 = new int[m1];
        int[][] hull1 = new int[m1][2];

        // copy vertex and edge to the first subarea fro, v1 to v2
        for (int i = 0; i < m1; i++) {
            vertex1[i] = vertex[i+v1];
            hull1[i][0] = hull[i+v1][0];
            hull1[i][1] = hull[i+v1][1];
        }
        hull1[m1-1][0] = vertex[v2]; // the last edge is the new edge
        hull1[m1-1][1] = vertex[v1];

        int m2 = m-(v2-v1)+1;
        int[] vertex2 = new int[m2];
        int[][] hull2 = new int[m2][2];

        // copy vertex and edge to the second subarea from v2 wrap around to v1
        for (int i = 0; i < m2; i++) {
            int k = i+v2;
            if (k > m-1) k -= m;

            vertex2[i] = vertex[k];
            hull2[i][0] = hull[k][0];
            hull2[i][1] = hull[k][1];
        }
        hull2[m2-1][0] = vertex[v1]; // the last edge is the new edge    
        hull2[m2-1][1] = vertex[v2];

        // recursively triangulate two subareas
        traingulate(vertex1, hull1, m1);
        traingulate(vertex2, hull2, m2);

    }
    
    // triangulate the vertex set inside the convex hull
    private void traingulateFromEdge(int[] vertex, int[][] hull, int m) {
     
        assert m >= 3:"Error: traingulate polygon less than 3.";

        if (m == 3) { // have a triangle, save it
            triangle[triaN] = new ConsoleTriangle(vertex[0], vertex[1], vertex[2]);
            triaN++;
            return;
        }


        // find a bisection
        int v1 = -1, v2 = -1;
        
        for (int i = 0; i < edgeN; i++) {
            v1 = -1;
            v2 = -1;
            int start = edge[i][0];
            int end = edge[i][1];
            
            for (int j = 0; j < m; j++) {
                if (vertex[j] == start) v1 = j;
                if (vertex[j] == end) v2 = j;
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

        int m1 = v2-v1+1;
        int[] vertex1 = new int[m1];
        int[][] hull1 = new int[m1][2];

        // copy vertex and edge to the first subarea fro, v1 to v2
        for (int i = 0; i < m1; i++) {
            vertex1[i] = vertex[i+v1];
            hull1[i][0] = hull[i+v1][0];
            hull1[i][1] = hull[i+v1][1];
        }
        hull1[m1-1][0] = vertex[v2]; // the last edge is the new edge
        hull1[m1-1][1] = vertex[v1];

        int m2 = m-(v2-v1)+1;
        int[] vertex2 = new int[m2];
        int[][] hull2 = new int[m2][2];

        // copy vertex and edge to the second subarea from v2 wrap around to v1
        for (int i = 0; i < m2; i++) {
            int k = i+v2;
            if (k > m-1) k -= m;

            vertex2[i] = vertex[k];
            hull2[i][0] = hull[k][0];
            hull2[i][1] = hull[k][1];
        }
        hull2[m2-1][0] = vertex[v1]; // the last edge is the new edge    
        hull2[m2-1][1] = vertex[v2];

        // recursively triangulate two subareas
        traingulateFromEdge(vertex1, hull1, m1);
        traingulateFromEdge(vertex2, hull2, m2);
    }

    private void computeRep() {
        // first compute the tree representation, as an exmaple: 
        // in a hexigon, when all diagonal are from 0, the tree representation is
        // (((aa)a)a)a = (((()))). See notes for details
        String[] treeRepArray = new String[n];
        for (int i = 0; i < n; i++) {
            treeRepArray[i] = "";      
        }

        for (int i = 0; i < edgeN; i++) {
            int s = edge[i][0];
            int e = edge[i][1];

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

        //System.out.println(treeRep + " | " + rep + " | " + repN);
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

    public int[][] getEdges() {
        return edge;
    }

    public int getEdgeN() {
        return edgeN;
    }

    public boolean containsEdge(int v1, int v2) {
        for (int i = 0; i < edgeN; i++) {
            if ((edge[i][0] == v1 && edge[i][1] == v2) || (edge[i][0] == v2 && edge[i][1] == v1)) {
                return true;
            }
        }
        return false;
    }

    /* private classes */

    private static class Combo {
        String ComboTreeRep;
        int ComboCutAfter;

        public Combo(String ComboTreeRep, int ComboCutAfter) {
            this.ComboTreeRep = ComboTreeRep;
            this.ComboCutAfter = ComboCutAfter;
        }
    }

    private class ConsoleTriangle {
        private int v1, v2, v3;

        // counter cc-wise, v1, e1, v2, e2, v3, e3
        public ConsoleTriangle(int v1, int v2, int v3) {
            this.v1 = v1;
            this.v2 = v2;
            this.v3 = v3;
        }

        public boolean contains(int s, int e) {
            return matchE1(s, e) || matchE2(s, e) || matchE3(s, e);
        }

        private boolean matchE1(int s, int e) {
            return match(v1, v2, s, e);
        }

        private boolean matchE2(int s, int e) {
            return match(v2, v3, s, e);
        }

        private boolean matchE3(int s, int e) {
            return match(v3, v1, s ,e);
        }

        private boolean match(int s1, int e1, int s2, int e2) {
            return (s1==s2 && e1==e2) || (s1==e2 && e1==s2);
        }

        // vertex opposing e
        public int oppose(int s, int e) {
            if (matchE1(s, e)) return v3;
            else if (matchE2(s, e)) return v1;
            else return v2;
        }

        // start of edge cc-wise
        public int start(int s, int e) {
            if (matchE1(s, e)) return v1;
            else if (matchE2(s, e)) return v2;
            else return v3;
        }

        // end of edge cc-wise
        public int end(int s, int e) {
            if (matchE1(s, e)) return v2;
            else if (matchE2(s, e)) return v3;
            else return v1;
        }

        public int getV1() {
            return v1;
        }

        public int getV2() {
            return v2;
        }

        public int getV3() {
            return v3;
        }
    }
}
