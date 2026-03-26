import acm.program.*;
import acm.graphics.*;
import acm.util.*;
import acm.gui.*;
import java.awt.*;
import java.util.*;
import java.io.*;
import java.awt.event.*;
import javax.swing.*;
//import java.util.Arrays;
/**
 * @Ziyi Liu
 */

/**
 * TriangulationFlip.java <p>
 * 
 */
public class TriangulationFlip extends GraphicsProgram {
    // skip the case where the optimal solution makes a fan at the max_degree point
    static final boolean SKIP_FAN = false; 
    static final boolean PRINT_OUT = true; 
    
    int caseCnt = 0;
    
    // initial size of the window
    public static int 
    APPLICATION_WIDTH = 1000,
    APPLICATION_HEIGHT = 1000;

    // instance variables 
    private int n = 16; // number of nodes, default is 10
    private String genStr;

    private int[] currentN = new int[2]; // the current triangulation displayed
    private Triangulation[][] triangulation = new Triangulation[2][]; // keep all previous triangulations in an array
    private int[] triangulationN = new int[2]; // number of triangulations in the array

    private Triangulation[] solution = new Triangulation[2]; 

    private RandomGenerator rand = new RandomGenerator();

    private IntField numField; // number of vertices
    private JTextField[] inField = new JTextField[2]; // input tree rep
    private JButton generateButton, solveButton, qSolveButton; // generate triangulation

    private JButton[] forwardButton = new JButton[2]; // move to next triangulation
    private JButton[] backwardButton = new JButton[2]; // move to previous triangulation
    private JButton[] fixButton = new JButton[2]; // fix the graph
    private JButton[] readButton = new JButton[2]; // read the graph

    private JCheckBox skipSimpleCases;
    private boolean skipSimple = false;

    private byte[] dist = new byte[(int) Math.pow(2,30)-2]; // distance from s, is really dist + 1
    //private byte[][] dist2 = new byte[3][(int) Math.pow(2,31)-2]; // distance from s, is really dist + 1
    private Queue<Triangulation> bfsQueue = new LinkedList<Triangulation>();
    
    int nextGain = -1; // 2*edges_created - #moves; -1 if the next move is a free move
    int nextGain2 = -1;
    int nextSide = -1; // which side is next move
    int nextLine = -1; // which line to move
    
    Triangulation sI, dI; // intermadiates
    int answer = -1;
    
    Set<Integer>[] totalDeg = new Set[n];
    int maxDeg = 0;

    /** the run method, draw the inital graphics */
    public void init() {
        drawGUI();
    }

    private void drawGUI() {
        // forward button
        backwardButton[0] = new JButton("<");
        backwardButton[0].addActionListener(this);
        add(backwardButton[0], NORTH);

        // backward button
        forwardButton[0] = new JButton(">");
        forwardButton[0].addActionListener(this);
        add(forwardButton[0], NORTH);
        forwardButton[0].setBounds(20,30,50,30);

        // fix button
        fixButton[0] = new JButton("Fix");
        fixButton[0].addActionListener(this);
        add(fixButton[0], NORTH);

        // read button
        readButton[0] = new JButton("Read");
        readButton[0].addActionListener(this);
        add(readButton[0], SOUTH);

        // status label
        add(new JLabel("Input: "), SOUTH);

        // number of vertices to generate
        inField[0] = new JTextField();
        inField[0].setColumns(25);
        add(inField[0], SOUTH);
        
        // number of vertices to generate
        inField[1] = new JTextField();
        inField[1].setColumns(25);
        add(inField[1], SOUTH);

        // status label
        add(new JLabel("Size: "), NORTH);

        // number of vertices to generate
        numField = new IntField(n);
        numField.setColumns(2);
        add(numField, NORTH);

        // generate button
        generateButton = new JButton("Generate");
        generateButton.addActionListener(this);
        add(generateButton, NORTH);
        
        
        // quick solve button
        qSolveButton = new JButton("qSolve");
        qSolveButton.addActionListener(this);
        add(qSolveButton, NORTH);
        
        
        
        // skip simple cases
        skipSimpleCases = new JCheckBox("No Simple");
        add(skipSimpleCases, NORTH);

        // solve button
        solveButton = new JButton("Solve");
        solveButton.addActionListener(this);
        add(solveButton, NORTH);



        // forward button
        backwardButton[1] = new JButton("<");
        backwardButton[1].addActionListener(this);
        add(backwardButton[1], NORTH);

        // backward button
        forwardButton[1] = new JButton(">");
        forwardButton[1].addActionListener(this);
        add(forwardButton[1], NORTH);

        // fix button
        fixButton[1] = new JButton("Fix");
        fixButton[1].addActionListener(this);
        add(fixButton[1], NORTH);

        // read button
        readButton[1] = new JButton("Read");
        readButton[1].addActionListener(this);
        add(readButton[1], SOUTH);

        // enable or disable forward and backward buttons
        updateForwardBackwardButtons();
    }

    public void actionPerformed (ActionEvent evt) {
        if (evt.getSource() == generateButton) {  

            generateTriangulation();

            // regen until not simple
            skipSimple = skipSimpleCases.isSelected();
            int regenN = 0;
            if (skipSimple) {
                while (isSimpleCase()) {
                    generateTriangulation();
                    regenN ++;
                }
            }

            System.out.println("regenN: " + regenN);
            System.out.println(triangulation[0][0].getTreeRep()); 
            System.out.println(triangulation[1][0].getTreeRep());
            System.out.println(genStr);
            System.out.println("---------------------------------------");

        } else if (evt.getSource() == forwardButton[0]) {

            currentN[0] ++; // select the next triangulation as the current triangulation

        } else if (evt.getSource() == backwardButton[0]) {      
            currentN[0] --; // select the previous triangulation as the current triangulation

        } else if (evt.getSource() == fixButton[0]) {      

            fixTriangulation(0); // remove the history
        } else if (evt.getSource() == forwardButton[1]) {

            currentN[1] ++; // select the next triangulation as the current triangulation

        } else if (evt.getSource() == backwardButton[1]) {      

            currentN[1] --; // select the previous triangulation as the current triangulation

        } else if (evt.getSource() == fixButton[1]) {      

            fixTriangulation(1); // remove the history

        } else if (evt.getSource() == solveButton) {      

            solve(0, 1, 0); // solve the flip distance
            solve(1, 0, 1); // solve the flip distance
        } else if (evt.getSource() == qSolveButton) {      

            //qSolve(0, 1, 0); // solve the flip distance
            System.out.println("is simple: " + isSimpleCase());
            findNextMove();
            System.out.println(nextSide + " " + nextLine + " (" + triangulation[nextSide][currentN[nextSide]-1].getLines()[nextLine] + "): " + nextGain);
        } else if (evt.getSource() == readButton[0]) {      

            readTriangulation(0, inField[0].getText());
        } else if (evt.getSource() == readButton[1]) {      

            readTriangulation(1, inField[1].getText());
        }

        redraw();

    } 

    private void readTriangulation(int k, String s) {
        // create a triangulation from s as the only triangulation
        triangulation[k][0] = new Triangulation(n, rand, this);
        triangulation[k][0].readTraingulate(s);
        currentN[k] = 1;
        triangulationN[k] = 1;

        System.out.println(triangulation[k][0].getTreeRep() + " | " + 
            triangulation[k][0].getRep() + " | " + 
            triangulation[k][0].getRepN());

        // redraw the triangulation
        redraw();
    }

    // check if it is a simple case, i.e., if there is a common edge or an easy flip
    public boolean isSimpleCase() {
        if (triangulationN[0] <= 0 || triangulationN[1] <= 0) {
            return true;
        }

        // source
        Triangulation s = triangulation[0][currentN[0]-1];
        Triangulation d = triangulation[1][currentN[1]-1];  
        
        //System.out.println(s.getTreeRep() + "::" + d.getTreeRep());

        Edge[] line = s.getLines();
        int lineN = s.getLineN();
        // check every edge in s, return true if there is a common edge or if the new edge after a flip is in d
        for (int i = 0; i < lineN; i++) {
            if (d.containsEdge(line[i])) { // it is simple if the edge is already in d
                return true;
            }

            Triangulation s1 = s.clone2();
            Edge newLine = s1.flip(i);
            if (d.containsEdge(newLine)) { // it is simple if the edge after flip is in d
                return true;
            }
        }

        // check every edge in d, return true if the new edge after a flip is in s
        line = d.getLines();
        lineN = d.getLineN();
        for (int i = 0; i < lineN; i++) {
            Triangulation d1 = d.clone2();
            Edge newLine = d1.flip(i);
            if (s.containsEdge(newLine)) { // it is simple if the edge after flip is in s
                return true;
            }
        }

        if (SKIP_FAN) {
            int[] deg = new int[n];

            line = s.getLines();
            lineN = s.getLineN();

            for (int i = 0; i < lineN; i++) {
                deg[line[i].getStartIndex()]++;
                deg[line[i].getEndIndex()]++;
            }

            line = d.getLines();
            lineN = d.getLineN();

            for (int i = 0; i < lineN; i++) {
                deg[line[i].getStartIndex()]++;
                deg[line[i].getEndIndex()]++;
            }

            int maxDeg = 0;
            ArrayList<Integer> maxDegIdx = new ArrayList<Integer>();
            for (int i = 0; i < n; i++) {
                if (maxDeg < deg[i]) {
                    maxDeg = deg[i];
                    maxDegIdx = new ArrayList<Integer>();
                    maxDegIdx.add(i);
                } else if (maxDeg == deg[i]) {
                    maxDegIdx.add(i);
                }
            }

            genStr = "MaxDeg=" + maxDeg + " at: " + maxDegIdx.toString();
            //if (PRINT_OUT) System.out.println(genStr);
            answer = new ConsoleSolve(n, triangulation[0][0].getTreeRep(), triangulation[1][0].getTreeRep()).getAnswer();
            if (answer == 2*n-6-maxDeg) {
                System.out.println(answer + "== 2*n-6-maxDeg: " + maxDeg);
                return true;
            }
            
            if (answer > (n-3)*1.2) {
                System.out.println("Answer too large: " + answer);
                return true;
            }
            if (caseCnt++ % 100 == 0) System.out.println("cases: " + caseCnt);
            //if (findNextMove()) return true;
        }
        
        return false;
    }

    // solve the flip distance using a BFS search, transform from index start to index end (0 or 1), to produce index solN (0 or 1)
    private void solve(int start, int end, int solN) {
        if (triangulationN[0] <= 0 || triangulationN[1] <= 0) {
            return;
        }

        //System.out.print('\u000C');
        Arrays.fill(dist, (byte)0);
        bfsQueue.clear();

        // source
        Triangulation s = triangulation[start][currentN[start]-1];
        Triangulation d = triangulation[end][currentN[end]-1];

        // set dist of s, 0 is infinity, 1 is really 0
        dist[s.getRepN()] = 1;

        // add s to queue
        bfsQueue.add(s);

        

        long steps = 0;

        // process the queue in BFS
        while (!bfsQueue.isEmpty()) {
            Triangulation t = bfsQueue.poll();
            //System.out.print(dist[t.getRepN()] + " -> ");
            if (t.getRepN() == d.getRepN()) {
                solution[solN] = t;
                //System.out.println("flips: " + (dist[t.getRepN()]-1));
                //System.out.println("steps: " + steps);
                return;
            }
            //System.out.println(Integer.toBinaryString(t.getRepN()) );
            //System.out.println(dist[t.getRepN()]);
            Triangulation[] candidate = new Triangulation[n];
            int cnt = 0;

            Edge[] line = t.getLines();
            int lineN = t.getLineN();
            // try every possible flips, do not flip edges already in d
            // if the new edge after a flip is in d, then this is the only candidate to consider
            for (int i = 0; i < lineN; i++) {
                if (!d.containsEdge(line[i])) { // only flip if the edge is not already in d
                    Triangulation t1 = t.clone2();
                    Edge newLine = t1.flip(i);
                    if (d.containsEdge(newLine)) { // if the edge after flip is in d, this is the step to take
                        if (dist[t1.getRepN()] == 0) { // not seen before
                            candidate[0] = t1;
                            cnt = 1;
                        } else { // if seen before stop this branch
                            cnt = 0;
                        }
                        break;
                    } else { // otherwise, add the new triangulation to candidate if it is not already seen before
                        if (dist[t1.getRepN()] == 0) { // not seen before
                            candidate[cnt] = t1;
                            cnt++;
                        }
                    }
                }
            }

            // add candidates to the queue in order
            for (int i = 0; i < cnt; i++) {
                dist[candidate[i].getRepN()] = (byte) (dist[t.getRepN()] + 1);
                //System.out.print(dist[candidate[i].getRepN()] + " | ");
                bfsQueue.add(candidate[i]);
            }

            //System.out.println(cnt);
            steps += cnt;

        }

    }
    
    private int findFreeMoves(Triangulation t1, Triangulation d, int lineN) {
        int c = 0;
        Triangulation t2 = t1.clone2();
        Triangulation d1 = d.clone2();
        Outer:
        while(true) {
            for (int j = 0; j < lineN; j++) {
                Triangulation t3 = t2.clone2();
                Edge newnewLine = t3.flip(j);
                if (d1.containsEdge(newnewLine)) { 
                    t2 = t3;
                    c++; // created 1 edge with 1 flip, 2-1 = 1
                    continue Outer;
                }
            }
            
            for (int j = 0; j < lineN; j++) {
                Triangulation d2 = d1.clone2();
                Edge newnewLine = d2.flip(j);
                if (t2.containsEdge(newnewLine)) { 
                    d1 = d2;
                    c++;
                    continue Outer;
                }
            }
            break;
        }
        return c;
    }

    // solve the flip distance using a greedy approach, transform from start and end (0 or 1) to a common triangulation, produces two solutions from both ends
    private boolean findNextMove() {
        if (triangulationN[0] <= 0 || triangulationN[1] <= 0) {
            return false;
        }

        

        // source
        Triangulation[] t = new Triangulation[2];
        t[0] = triangulation[0][currentN[0]-1];
        t[1] = triangulation[1][currentN[1]-1];
        
        int maxGain = -1; // 2*edges_created - #moves
        int maxGain2 = -1;
        ArrayList<Integer> maxSide = new ArrayList<Integer>(); // list of moves with equal maxFree
        ArrayList<Integer> maxLine = new ArrayList<Integer>();
        ArrayList<Integer> maxSide2 = new ArrayList<Integer>(); // list of moves with equal maxFree
        ArrayList<Integer> maxLine2 = new ArrayList<Integer>();
        ArrayList<Triangulation> ss = new ArrayList<Triangulation>();
        ArrayList<Triangulation> dd = new ArrayList<Triangulation>();
        ArrayList<Triangulation> ss2 = new ArrayList<Triangulation>();
        ArrayList<Triangulation> dd2 = new ArrayList<Triangulation>();

        for (int k = 0; k < 2; k++) {
            Triangulation s = t[k];
            Triangulation d = t[(k+1) % 2];
            
            Edge[] line = s.getLines(); // set of lines
            int lineN = s.getLineN(); // # of lines
            // try every possible flips, do not flip edges already in d
            // if the new edge after a flip is in d, then this is the only candidate to consider
            for (int i = 0; i < lineN; i++) {
                if (!d.containsEdge(line[i])) { // only flip if the edge is not already in d
                    Triangulation t1 = s.clone2();
                    Edge newLine = t1.flip(i);
                    if (d.containsEdge(newLine)) { // if the edge after flip is in d, this is the step to take
                        nextGain = -1;
                        nextSide = k;
                        nextLine = i;
                        return false;
                    } 
                    // otherwise, compute how many free moves come next
                    int c = -1; // already 1 flip
                    int c2 = -1;
                    
                    c += findFreeMoves(t1, d, lineN);
                    
                    //if (c <= 0) { // try 2 flips
                        //System.out.println("~~~~ Case 2: ");
                        Triangulation tt1 = t1.clone2();
                        for (int h = 0; h < lineN; h++) {
                            //if (i == h || d.containsEdge(line[h])) continue;
                            Triangulation ttt1 = tt1.clone2();
                            Edge tttLine = ttt1.flip(h);
                            if (d.containsEdge(tttLine)) continue;
                            int cc = -2; // already 2 flips
                            
                            cc += findFreeMoves(ttt1, d, lineN);
                            if (cc > c2) {
                                //if (PRINT_OUT) System.out.println("~~~~ Case 2: c=" + c + " cc=" +cc);
                                c2 = cc;
                            }
                        }
                    //} 
                    
                    if (c > maxGain) {
                        maxGain = c;
                        maxSide.clear();
                        maxSide.add(k);
                        maxLine.clear();
                        maxLine.add(i);
                        ss.clear();
                        ss.add(t1.clone2());
                        dd.clear();
                        dd.add(d.clone2());
                    } else if (c == maxGain) {
                        maxSide.add(k);
                        maxLine.add(i);
                        ss.add(t1.clone2());
                        dd.add(d.clone2());
                    }
                    
                    if (c2 > maxGain2) {
                        maxGain2 = c2;
                        maxSide2.clear();
                        maxSide2.add(k);
                        maxLine2.clear();
                        maxLine2.add(i);
                        ss2.clear();
                        ss2.add(t1.clone2());
                        dd2.clear();
                        dd2.add(d.clone2());
                    } else if (c2 == maxGain2) {
                        maxSide2.add(k);
                        maxLine2.add(i);
                        ss2.add(t1.clone2());
                        dd2.add(d.clone2());
                    }
                }
            }
        }

        nextGain = maxGain;
        
        for (int i  = 0; i < maxSide.size(); i++) {
            nextSide = maxSide.get(i);
            nextLine = maxLine.get(i);
        
            sI = ss.get(i);
            dI = dd.get(i);
            
            if (PRINT_OUT) System.out.println(nextSide + " " + nextLine + " (" + triangulation[nextSide][currentN[nextSide]-1].getLines()[nextLine] + "): " + nextGain);

            int myAnswer = 1 + new ConsoleSolve(n, sI.getTreeRep(), dI.getTreeRep()).getAnswer();
            if (PRINT_OUT) System.out.println("******************************************************************** c=" + nextGain + " " + myAnswer + " = " + answer);
            if (myAnswer == answer) {
                System.out.println("greedy works (1)");
                return true;
            }
        }
        
        nextGain2 = maxGain2;
        for (int i  = 0; i < maxSide2.size(); i++) {
            nextSide = maxSide2.get(i);
            nextLine = maxLine2.get(i);
        
            sI = ss2.get(i);
            dI = dd2.get(i);
            
            if (PRINT_OUT) System.out.println(nextSide + " " + nextLine + " (" + triangulation[nextSide][currentN[nextSide]-1].getLines()[nextLine] + "): " + nextGain2);

            int myAnswer = 1 + new ConsoleSolve(n, sI.getTreeRep(), dI.getTreeRep()).getAnswer();
            System.out.println("******************************************************************** c2=" + nextGain2 + " " + myAnswer + " = " + answer);
            if (myAnswer == answer) {
                System.out.println("greedy works (2)");
                return true;
            }
        }
        return false;
    }

    // fix the current triangulation as the only triangulation
    private void fixTriangulation(int k) {
        // remove all flipped edges and color the newest edge black
        triangulation[k][currentN[k]-1].fix();

        // create a clone of the current triangulation as the only triangulation
        //triangulation[k][0] = triangulation[k][currentN[k]-1].clone2();
        triangulation[k][0] = triangulation[k][currentN[k]-1];
        currentN[k] = 1;
        triangulationN[k] = 1;

        System.out.println(triangulation[k][0].getTreeRep());
        /* 
        + " | " + 
        triangulation[k][0].getRep() + " | " + 
        triangulation[k][0].getRepN());
         */

        // redraw the triangulation
        redraw();

    }

    /** create a bouncy ball when mouse is pressed */
    public void mousePressed(GPoint point) {
        for (int k = 0; k < 2; k++) {
            if (currentN[k] > 0) {
                int i = triangulation[k][currentN[k]-1].findEdge(point);
                if (i >= 0) {
                    triangulation[k][currentN[k]] = triangulation[k][currentN[k]-1].clone2();
                    currentN[k]++;
                    triangulationN[k] = currentN[k];
                    triangulation[k][triangulationN[k]-1].flip(i);
                    redraw();
                } 
            }
        }

    }

    /*
    void calcDegree(Triangulation triang) {
        totalDeg = new int[n];
        maxDeg = 0;
        
        triang.calcDeg(totalDeg);
        
        maxDeg = 0;
        for (int i: totalDeg) {
            maxDeg = Math.max(maxDeg, i);
        }
    }
    */
    
    private void redraw() {
        removeAll();
        for (int i = 0; i < n; i++) totalDeg[i] = new HashSet<Integer>();
        
        triangulation[0][currentN[0]-1].calcDeg(totalDeg);
        triangulation[1][currentN[1]-1].calcDeg(totalDeg);
        //triangulation[0][currentN[0]-1].refresh();
        //triangulation[1][currentN[1]-1].refresh();
        
        maxDeg = 0;
        for (Set s: totalDeg) {
            maxDeg = Math.max(maxDeg, s.size());
        }
        
        triangulation[0][currentN[0]-1].drawLabels();
        triangulation[1][currentN[1]-1].drawLabels();
        
        add(triangulation[0][currentN[0]-1], APPLICATION_WIDTH/4, APPLICATION_HEIGHT/4);

        add(triangulation[1][currentN[1]-1], APPLICATION_WIDTH*3/4, APPLICATION_HEIGHT/4);  

        if (solution[0] != null) add(solution[0], APPLICATION_WIDTH/4, APPLICATION_HEIGHT*7/10);

        if (solution[1] != null) add(solution[1], APPLICATION_WIDTH*3/4, APPLICATION_HEIGHT*7/10);

        updateForwardBackwardButtons();
        
    }

    // update the Forward and Backward Buttons
    public void updateForwardBackwardButtons() {
        for (int k = 0; k < 2; k++) {
            forwardButton[k].setEnabled(currentN[k] != triangulationN[k]);

            backwardButton[k].setEnabled(currentN[k] > 1);
        }
    }

    // initially draw the walls and a label
    private void generateTriangulation() {
        for (int i = 0; i < n; i++) totalDeg[i] = new HashSet<Integer>();

        n = numField.getValue();
        //System.out.println("generating two triangulations of " + n + " points");

        for (int k = 0; k < 2; k++) {
            triangulation[k] = new Triangulation[n*n];
            triangulationN[k] = 0;
            currentN[k] = triangulationN[k];

            triangulation[k][currentN[k]] = new Triangulation(n, rand, this);
            triangulation[k][currentN[k]].randTraingulate();
            triangulation[k][currentN[k]].calcDeg(totalDeg);   
            
            //triangulation[k][currentN[k]].drawLabels();
            

            /*
            System.out.println(triangulation[k][currentN[k]].getTreeRep() + " | " + 
            triangulation[k][currentN[k]].getRep() + " | " + 
            triangulation[k][currentN[k]].getRepN());
             */
            triangulationN[k] = currentN[k] + 1;
            currentN[k] = triangulationN[k];
        }
        maxDeg = 0;
        for (Set s: totalDeg) {
            maxDeg = Math.max(maxDeg, s.size());
        }
        for (int k = 0; k < 2; k++) {
            triangulation[k][currentN[k]-1].drawLabels();
        }

        redraw();
    }
    
    public static void main(String[] args) {

        new TriangulationFlip().start(args);
    
    }

}