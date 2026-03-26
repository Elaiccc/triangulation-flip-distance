import java.util.*;
/**
 * Write a description of class Flip here.
 * 
 * @Ziyi Liu
 */
public class ConsoleFlip
{
    // instance variables - replace the example below with your own
    private int n = 6;
    private int trialN = 10;

    private ConsoleTriangulation start, end; // keep all previous triangulations in an array

    private ConsoleTriangulation solution; 
    private ConsoleTriangulation solution2; 

    private Random rand = new Random();

    private byte[] dist = new byte[(int) Math.pow(2,31)-2]; // distance from s, is really dist + 1
    private Queue<ConsoleTriangulation> bfsQueue = new ArrayDeque<ConsoleTriangulation>();

    /**
     * Constructor for objects of class Flip
     */
    public ConsoleFlip(int n, int trialN)
    {
        // initialise instance variables
        this.n = n;
        this.trialN = trialN;
        
        int r2 = -1;
        int r1 = -1;

        //for (int i = 0; i < trialN && r1==r2; i++) {
        for (int i = 0; i < trialN; i++) {
            generateTriangulation();
            r2 = solve2();
            r1 = solve();
            System.out.println("---------------------------------------" + ((r2==r1)?"":"XXXXXXXXXXXXXXX"));
        }
        
        
    }

    // solve the flip distance using a BFS search
    private int solve() {
        if (start == null || end == null) {
            return -1;
        }

        //System.out.print('\u000C');
        Arrays.fill(dist, (byte)0);
        bfsQueue.clear();

        // source
        ConsoleTriangulation s = start;
        ConsoleTriangulation d = end;

        // set dist of s, 0 is infinity, 1 is really 0
        dist[s.getRepN()] = 1;

        // add s to queue
        bfsQueue.add(s);

        long steps = 0;

        // process the queue in BFS
        while (!bfsQueue.isEmpty()) {
            ConsoleTriangulation t = bfsQueue.poll();
            //System.out.print(dist[t.getRepN()] + " -> ");
            if (t.getRepN() == d.getRepN()) {
                solution = t;
                int flipN = dist[t.getRepN()]-1;
                System.out.print("Solver1: flips: " + flipN);
                System.out.println(" | steps: " + steps);
                return flipN;
            }
            //System.out.println(Integer.toBinaryString(t.getRepN()) );
            //System.out.println(dist[t.getRepN()]);
            ConsoleTriangulation[] candidate = new ConsoleTriangulation[n];
            int cnt = 0;

            int[][] edge = t.getEdges();
            int edgeN = t.getEdgeN();
            // try every possible flips, do not flip edges already in d
            // if the new edge after a flip is in d, then this is the only candidate to consider
            for (int i = 0; i < edgeN; i++) {
                if (!d.containsEdge(edge[i][0], edge[i][1])) { // only flip if the edge is not already in d
                    ConsoleTriangulation t1 = t.clone2();
                    int[] newEdge = t1.flip(i);
                    if (d.containsEdge(newEdge[0], newEdge[1])) { // if the edge after flip is in d, this is the step to take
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
        System.out.println("end solve");
        return -1;
    }

    // solve the flip distance using a BFS search
    private int solve2() {
        //System.out.print('\u000C');

        if (start == null || end == null) {
            return -1;
        }

        Arrays.fill(dist, (byte)0);
        bfsQueue.clear();

        // source
        ConsoleTriangulation s = start;
        ConsoleTriangulation d = end;

        // set dist of s, 0 is infinity, 1 is really 0
        dist[s.getRepN()] = 1;

        // add s to queue
        bfsQueue.add(s);

        

        long steps = 0;

        // process the queue in BFS
        while (!bfsQueue.isEmpty()) {
            ConsoleTriangulation t = bfsQueue.poll();
            //System.out.print(dist[t.getRepN()] + " -> ");
            if (t.getRepN() == d.getRepN()) {
                solution2 = t;
                int flipN = dist[t.getRepN()]-1;
                System.out.print("Solver2: flips: " + flipN);
                System.out.println(" | steps: " + steps);
                return flipN;
            }
            //System.out.println(Integer.toBinaryString(t.getRepN()) );
            //System.out.println(dist[t.getRepN()]);
            ConsoleTriangulation[] candidate = new ConsoleTriangulation[n];
            int cnt = 0;

            int[][] edge = t.getEdges();
            int edgeN = t.getEdgeN();
            // try every possible flips, do not flip edges already in d
            // if the new edge after a flip is in d, then this is the only candidate to consider
            for (int i = 0; i < edgeN; i++) {
                if (!d.containsEdge(edge[i][0], edge[i][1])) { // only flip if the edge is not already in d
                    ConsoleTriangulation t1 = t.clone2();
                    int[] newEdge = t1.flip(i);
                    if (d.containsEdge(newEdge[0], newEdge[1])) { // if the edge after flip is in d, this is the step to take
                        if (dist[t1.getRepN()] == 0) { // not seen before
                            candidate[0] = t1;
                            cnt = 1;
                        } else { // if seen before stop this branch
                            cnt = 0;
                        }
                        break;
                    } else { // otherwise, add the new triangulation to candidate if it is not already seen before and the flipped edge is not a result of a flip
                        if (s.containsEdge(edge[i][0], edge[i][1]) && dist[t1.getRepN()] == 0) { // not seen before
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
        System.out.println("end solve2");
        return -1;
    }

    
    // initially draw the walls and a label
    private void generateTriangulation() {
        start = new ConsoleTriangulation(n, rand);
        start.randTraingulate();
        end = new ConsoleTriangulation(n, rand);
        end.randTraingulate();

    }
    
    public static void main(String[] args) {
        new ConsoleFlip(Integer.parseInt(args[0]), Integer.parseInt(args[1]));
    }
}
