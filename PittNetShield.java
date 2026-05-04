// Tommy Nicol
// Spring 2026

import java.util.*;
import java.io.*;

public class PittNetShield{

    // Union-Find DS for Kruskal's MST
    // parent[i] -> idx of i's parent | rnk[i] -> upper bound on tree height for union by rank
    private static int[] parent;
    private static int[] rnk;


    public static void main(String args[]) throws IOException {

        // EDGE CASE: no graph file passed in
        if(args.length < 1){
            System.err.println("Usage: java PittNetShield graph.txt");
            System.exit(2);
        }

        // <----NUM NODES----|----NODE NAMES----|----EDGES (u v p)----|EOF|--->
        //  line 0             lines 1 thru n       remaining lines

        // read graph file
        BufferedReader br = new BufferedReader(new FileReader(args[0]));
        int n = Integer.parseInt(br.readLine().trim());

        // map each node name -> int idx so we can use array based Union-Find later
        // O(1) lookup per edge line during the read loop below
        HashMap<String, Integer> nodeIdx = new HashMap<>();
        for(int i = 0; i < n; i++){
            nodeIdx.put(br.readLine().trim(), i);
        }

        // EDGE CASE: single node graph -> no edges -> 0% chance of detection
        if(n == 1){
            System.out.println("0");
            br.close();
            return;
        }

        // The DS that holds every edge in the graph
        // each entry is [u, v, w] where w = -ln(1 - p)
        // transform p -> w b/c MST needs ADDITIVE weights but probabilities combine MULTIPLICATIVELY
        // minimizing sum(-ln(1-p))  <->  maximizing product(1-p)  <->  minimizing chance of detection
        ArrayList<double[]> edges = new ArrayList<>();

        // read every edge line + apply the weight transform up front
        String line;
        while((line = br.readLine()) != null){
            line = line.trim();

            // skip blank lines
            if(line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            int u = nodeIdx.get(parts[0]);
            int v = nodeIdx.get(parts[1]);
            double p = Double.parseDouble(parts[2]);

            edges.add(new double[]{u, v, -Math.log(1 - p)});      // weight transform applied here
        }
        br.close();

        // sort edges in ASCENDING weight order so Kruskal's grabs the stealthiest first
        edges.sort((a, b) -> Double.compare(a[2], b[2]));

        // initalize Union-Find -> every node is its own parent at the start
        parent = new int[n];
        rnk = new int[n];
        for(int i = 0; i < n; i++) parent[i] = i;

        // MAIN MST LOOP: walk sorted edges + union endpoints if they're in different components
        double totalW = 0;
        int edgesAdded = 0;

        for(double[] e : edges){

            // try to union the two endpoints
            // if they were already connected -> skip (would create a cycle)
            if(union((int) e[0], (int) e[1])){
                totalW += e[2];
                edgesAdded++;

                // spanning tree complete once we've added n - 1 edges -> bail early
                if (edgesAdded == n - 1)  break;
            }
        }

        // EDGE CASE: graph is disconnected
        // never reached n-1 edges -> attacker can't span the whole network
        if( edgesAdded < n - 1){
            System.out.println("DISCONNECTED");
            return;
        }

        // P(detected) = 1 - product(1 - p_i) = 1 - exp(-sum(w_i))
        // mult by 100 to convert to percentage, format to 2 decimal places
        double pDetect = 1 - Math.exp(-totalW);
        System.out.printf("%.2f%%%n", pDetect * 100);
    }


    // Standard Union-Find find() w/ path compression
    // basically O(1) for any reasonable n
    private static int find(int x){
        while(parent[x] != x){
            parent[x] = parent[parent[x]];      // path compression -> point at grandparent
            x = parent[x];
        }
        return x;
    }

    // Union by rank: attach the shorter tree under the taller one to keep things balanced
    // returns false if a + b were already in the same set (ie would create a cycle in the MST)
    private static boolean union(int a, int b){
        int ra = find(a);
        int rb = find(b);

        // already connected -> Kruskal's skips this edge
        if(ra == rb) return false;

        // attach the shorter tree under the taller one
        if(rnk[ra] < rnk[rb]){
            parent[ra] = rb;
        }
        else if(rnk[ra] > rnk[rb]){
            parent[rb] = ra;
        }
        else{
            // same rank -> pick either as the new root, bump its rank
            parent[rb] = ra;
            rnk[ra]++;
        }
        return true;
    }
}
