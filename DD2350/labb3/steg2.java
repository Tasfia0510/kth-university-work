import java.util.Queue;
import java.util.LinkedList;
import java.util.ArrayList;

public  class steg2 {
 // io är ett objekt av klassen Kattio som hjälper oss att läsa indata och skriva utdata
 Kattio io;

int V; // antal hörn i V
int s; // källa
int t; // utlopp
int E; // antal kanter i E

int [][] capacity; // kapaciteten från u till v dvs mellan noder
int [][] flow;     // flödet mellan noder
ArrayList<Integer>[] adjList; // grannlista 

/**
 * läser in grafen enligt indata instruktioner
 */
void readFlow() {
    V = io.getInt();
    s = io.getInt();
    t = io.getInt();
    E = io.getInt();

    capacity = new int [V+1][V+1];
    flow = new int [V+1][V+1];
    adjList = new ArrayList[V+1];

    // skapar en tom grannlista per nod 
    for(int i =0; i<=V ; i++) {
        adjList[i] = new ArrayList<>();
    }

    for(int i = 0; i< E; i++) {
        int a = io.getInt(); // från a hörn, startnod
        int b = io.getInt(); // till b hörn, slutnod
        int c = io.getInt(); // kapacitet

        capacity[a][b] = c; //sparar kapacitet i rätt position
        adjList[a].add(b); // framåtkant
        adjList[b].add(a); // bakåtkant
    }
}

/**
 * BFS hittar väg från källan s till utloppet t 
 * BFS implementering följer enligt föreläsning 4 pseudokod
 * Returnerar true om t kan nås annars returernas false
 * */ 
boolean findPathBFS(int[] parent){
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
            int restCapacity = capacity[u][v] - flow[u][v];
            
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
            int restCapacity = capacity[u][v] - flow[u][v];
            r = Math.min(r,restCapacity);
            v = parent[v];
        }
        v = t; // börja om vid t för nästa loop

        //uppdatera flödet 
        while(v!= s) {
            int u = parent[v];
            flow[u][v] += r;
            flow[v][u] -= r;
            v = parent[v];
        }
        totalFlow += r;
    }
    return totalFlow;
}

/**
 * Skriver ut lösningen i formatet som ges av output i instruktionerna 
 */
void writeFlow(int totalFlow) {
    int countPositiveFlowEdges= 0;

    // räknar ut antalet kanter med positivt flöde
    for(int u = 1; u<= V; u++) {
        for (int v = 1; v <= V; v++) {
            if(flow[u][v] > 0) {
                countPositiveFlowEdges++;
            }
        }
    }

    // rad 1: antal hörn
    io.println(V);
    // rad 2: s källa, t utlopp och max flöde
    io.println(s + " " + t + " " + totalFlow);
    // rad 3: antal kanter med positivt flöde
    io.println(countPositiveFlowEdges);
    // resterande rader: en rad för varje sådan kant.
    // Kanten beskrivs av tre tal på liknande sätt som i indata, men i stället för kapacitet har vi nu flöde
    for(int u = 1; u<= V; u++) {
        for (int v = 1; v <= V; v++) {
            if(flow[u][v] > 0) {
                io.println(u + " " + v + " " + flow[u][v]);
            }
        }
    }
    io.flush();   
}


steg2() {
    // skapar kattio objektet och sparar det i variabeln io 
    io = new Kattio(System.in, System.out);
    
    readFlow();
    int totalFlow = maxFlow();
    writeFlow(totalFlow);
    // Kom ihåg att stänga ner Kattio-klassen
	io.close();
}

public static void main (String[] args) {
    new steg2();
}
    
}
