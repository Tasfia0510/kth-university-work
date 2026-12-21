/**
 * Steg 3: använd bipartit graf och bygg flödesgrafen från steg 1, använd metod från steg 2 för att hitta största matchning och skriv ut det 
 */
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class steg3 {
    Kattio io;

    int X, Y, V, E; 
    int s, t; 
    int[][] edges;
    char[][] capacity;
    char[][] flow;

    ArrayList<Integer>[] adjList;
    int totalFlow;

    void readBipartiteGraph() {
        // återanvänder från steg 1, dvs läser samma indata 
        X = io.getInt();
        Y = io.getInt();
        E = io.getInt();

        edges = new int[E][2];
        
        for (int i = 0; i < E; ++i) {
            edges[i][0] = io.getInt(); // a
            edges[i][1] = io.getInt(); // b
        }
    }

    // bygger flödesgrafen i tre delar
    void writeFlowGraph() {
        V = X + Y + 2; 
        s = 1;         
        t = X + Y + 2; 

        capacity = new char [V+1][V+1];
        flow = new char [V+1][V+1];
        adjList = new ArrayList[V+1];

        for (int i = 0; i <= V; i++) {
            adjList[i] = new ArrayList<>();
        }

        // från s till varje nod i X
        for (int i = 1; i <= X; i++) {
            addEdge(s, i+1);
        }

        // kanter mellan X och Y
        for (int i = 0; i < E; i++) {
            int a = edges[i][0] + 1;
            int b = edges[i][1] + 1;
            addEdge(a,b);
        }

        // från varje nod i Y till t 
        for (int i = X + 1; i <= X + Y; i++) {
            addEdge(i+1, t);
        }
    }

    /**
     * lägger till en kant med kapacitet 1 
     * båda riktningarna läggs i grannlistan så att BFS även kan hitta bakåtriktade residualkanter 
     */
    void addEdge(int u, int v) {
        // sätter kapaciteten för kanten från u till v
        capacity[u][v] = 1;
        // registrerar v som granne till u
        adjList[u].add(v);
        // registerar u som granne till v (om vi ska gå bakåt)
        adjList[v].add(u);
    }

    /**
     * BFS hittar väg från källan s till utloppet t 
     * BFS implementering följer enligt föreläsning 4 pseudokod
     * Returnerar true om t kan nås annars returernas false
     * */ 
    boolean findPathBFS(int[] parent) {
        Queue<Integer> q = new LinkedList<>();
        int[] d = new int[V+1];

        // -1 innebär att den inte är besökt ännu
        for(int u=1; u<= V; u++) {
            d[u] = -1;
        }

        q.add(s);
        d[s] = 0;
        parent[s] = -1;

        while(!q.isEmpty()) {
            int u = q.poll();

            //loopar endast över de noder som är granne med nod u 
            for(int v : adjList[u]) {
                int restCapacity = capacity[u][v] - flow[u][v] + flow[v][u];
                
                // vi tittar även så kanten har restkapacitet
                if(d[v] == -1 && restCapacity > 0) {
                    q.add(v);
                    d[v] = d[u] +1;
                    parent[v] = u;
                    
                    // vi har hittat en väg till t
                    if(v==t) {
                        return true;
                    }
                }
            }
        }
        // ingen väg hittades från s till t 
        return false;
    }

    /**
     * beräknar maximalt flöde med Edmonds-karp algoritm 
     * hittar väg med BFS flera gånger, beräknar r och ökar flödet 
     * @return det maximala flödets värde
     */
    int maxFlow() {
        int totalFlow = 0;
        int [] parent = new int [V+1];

        // while det finns en stig p från s till t i restflödesgrafen do 
        while(findPathBFS(parent)) {
            // r:=min(cf[u,v]: (u,v) ingår i p)
            // hitta flaskhalsen r 
            int r = Integer.MAX_VALUE;
            int v = t;

            while(v!=s) {
                int u = parent[v];
                int restCapacity = capacity[u][v] - flow[u][v] + flow[v][u];
                r = Math.min(r,restCapacity);
                v = parent[v];
            }
            v = t; // börja om vid t för nästa loop

            //uppdatera flödet 
            while(v!= s) {
                int u = parent[v];
                if (flow[v][u] > 0) {
                    flow[v][u] -= r;
                } else {
                    flow[u][v] += r;
                }
                v = parent[v];
            }
            totalFlow += r;
        }
        return totalFlow;
    }

    /**
     * Skriver ut kanterna som utgör matchningen 
     */
    void writeBipMatchSolution() {
        int maxMatch = 0;

        // markera kanter som har flöde 1 
        for (int i = 0; i < E; i++) {
            int a = edges[i][0] + 1;
            int b = edges[i][1] + 1;
            if (flow[a][b] == 1) {
                maxMatch++;
            }
        }

        io.println(X + " " + Y);
        io.println(maxMatch);

        // skriv ut matchningarna
        for (int i = 0; i < E; i++) {
            int a = edges[i][0] + 1;
            int b = edges[i][1] + 1;
            if (flow[a][b] == 1) {
                io.println(edges[i][0] + " " + edges[i][1]);
            }
        }
        io.flush();
    }

    public steg3() {
        io = new Kattio(System.in, System.out);
        readBipartiteGraph();
        writeFlowGraph();
        maxFlow();
        writeBipMatchSolution();
        io.close();
    }

    public static void main(String[] args) {
        new steg3();
    }
}
