import java.util.*;
/**
 * Write a description of class Solve here.
 * 
 * @Ziyi Liu 
 */
public class ConsoleSolve
{
    static final boolean PRINT_OUT = false; 
    
    
    // instance variables - replace the example below with your own
    private int n = 6;
    private int trialN = 10;
    private int answer;

    private ConsoleTriangulation start, end; // keep all previous triangulations in an array

    private ConsoleTriangulation solution; 
    private ConsoleTriangulation solution2; 

    private Random rand = new Random();

    private byte[] dist = new byte[(int) Math.pow(2,30)-2]; // distance from s, is really dist + 1
    private Queue<ConsoleTriangulation> bfsQueue = new ArrayDeque<ConsoleTriangulation>();

    /**
     * Constructor for objects of class Solve
     */
    public ConsoleSolve(int n, String s1, String s2)
    {
        // initialise instance variables
        this.n = n;
        
        readTriangulation(s1, s2);
        answer = solve();
        if (PRINT_OUT) System.out.println("---------------------------------------");
        
        
        
    }
    
    public int getAnswer() {
        return answer;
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
            //System.out.println(t.getRepN());
            if (t.getRepN() == d.getRepN()) {
                solution = t;
                int flipN = dist[t.getRepN()]-1;
                if (PRINT_OUT) System.out.print("Solver1: flips: " + flipN);
                if (PRINT_OUT) System.out.println(" | steps: " + steps);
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

   
    
    // initially draw the walls and a label
    private void generateTriangulation() {
        start = new ConsoleTriangulation(n, rand);
        start.randTraingulate();
        end = new ConsoleTriangulation(n, rand);
        end.randTraingulate();

    }
    
    private void readTriangulation(String s1, String s2) {
        start = new ConsoleTriangulation(n, rand);
        start.readTraingulate(s1);
        end = new ConsoleTriangulation(n, rand);
        end.readTraingulate(s2);

    }
    
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        String s1 = in.next();
        String s2 = in.next();
        new ConsoleSolve(Integer.parseInt(args[0]), s1, s2);
    }
}
