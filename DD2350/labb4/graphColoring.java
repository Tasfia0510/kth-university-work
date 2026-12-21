import java.util.ArrayList;

public class graphColoring {
    // io är ett objekt av klassen Kattio som hjälper oss att läsa indata och skriva utdata
    Kattio io;

    int V;  // antal hörn
    int E;  // antal kanter
    int m;  // mål, max antal färger, 1 ≤ m ≤ 2^30

    int roles;  // antal roller
    int scenes; // antal scener
    int actors; // antal skådespelare

    ArrayList<int[]> edges = new ArrayList<>(); // grafens kanter 

    /**
     * Läser A-instansen (graffärgningen)
     */
    void readGraph() {
        V = io.getInt();
        E = io.getInt();
        m = io.getInt();

        // sparar kanter 
        for(int i =0; i< E; i++) {
            int[] edge = new int [2];

            edge[0] = io.getInt();
            edge[1] = io.getInt();

            edges.add(edge);
        }
    }

    /**
     * Utför karpreduktionen, dvs bygger om grafen till castingproblemet med roller, scener och skådisar
     */
    void convertGraphToCasting() {
        m = Math.min(m,V); // m kan vara stort, som minst räcker antal hörn/roller

        // antal roller, scener och skådespelare
        roles = V + 2;      // antal hörn + 2 pga divorna
        scenes = E + V + 1; // varje kant blir en scen, V + 1 så att divorna förekommer i minst en scen
        actors = m + 2;     // en per färg + 2 för divorna 
    }

    /**
     * Skriver ut B-instansen (rollbesättning)
     */
    void writeCasting() {
        // de första tre raderna
        io.println(roles);
        io.println(scenes);
        io.println(actors);

        // Villkor av typ 1! roller 1 till V kan spelas av minst 3 skådespelare fram till antal skådespelare
        for(int v = 1; v <= V; v++) {
            io.print(m);    // anger antal möjliga skådespelare för v roll
            for(int a = 3; a<= actors; a++) {
                io.print(" ");
                io.print(a);
            }
            io.println(); 
        }
        io.println("1 1"); // diva p1 på roll V +1 
        io.println("1 2"); // diva p2  på roll V +2 

        // Villkort av typ 2! Alla scener har 2 roller, 

        // en scen per kant
        for(int[]edge: edges) {
            io.println(2 + " " + edge[0] + " " + edge[1]);
        }

        // en scen per hörn och diva 1s roll 
        for(int i= 1; i<=V; i++) {
            io.println(2 + " " + i + " " + (V+1)); // v fram till V+1 paras ihop
        }

        // en scen med diva 2s roll + hörn 1 
        io.println(2 + " " + (V+2) + " " + 1);  // v+2 paras ihop med hörn 1 
    }

    graphColoring() {
        // skapar kattio objektet och sparar det i variabeln io 
        io = new Kattio(System.in, System.out);
        readGraph();
        convertGraphToCasting();
        writeCasting();
          // Kom ihåg att stänga ner Kattio-klassen
	    io.close();
    }

    public static void main (String[] args) {
        new graphColoring();
    }
}
