/**
 * Steg 1: Omvandlar matchningen till ett flödesproblem
 */

public class steg1 {
    // io är ett objekt av klassen Kattio som hjälper oss att läsa indata och skriva utdata
    Kattio io;

    int X;  // antal noder i mängd X
    int Y;  // antal noder i mängd Y
    int V;  // antal noder
    int E;  // antal kanter
    int s;  // källa
    int t;  // sänka
    int[][] edges; // kantmängden E
    int[][] flowEdges; // kanter för maxflow grafen

    /**
     * Läs indata för matchningsproblemet
     */
    void readBipartiteGraph() {
        // läs antal hörn och kanter
        X = io.getInt();
        Y = io.getInt();
        E = io.getInt();

        // E rader (antal kanter) & 2 kolumner: första kolumnen är en nod från X (a från exempelkod) och andra kolumnen är nod en nod från Y (b från exempelkod)
        edges = new int[E][2];
	
        // läs in kanterna
        for (int i = 0; i < E; ++i) {
            edges[i][0] = io.getInt(); // a
            edges[i][1] = io.getInt(); // b
        }
    }

    /**
     * Översätt matchningsinstansen till en flödesinstans
     */
    void writeFlowGraph() {
        V = X + Y + 2; // lägger till s och t i totala noder
        s = 1;         
        t = X + Y + 2; 
        int amountOfEdges = X + E + Y;

        io.println(V);
        io.println(s + " " + t);
        io.println(amountOfEdges);

        // från s till varje nod i X
        // noderna i X = {1, 2,..., a}
        for (int i = 1; i <= X; i++) {
            io.println(s + " " + (i + 1) + " 1");
        }

        // kanter mellan X och Y
        for (int i = 0; i < E; i++) {
            io.println((edges[i][0] + 1) + " " + (edges[i][1] + X + 1) + " 1");
        }

        // från varje nod i Y till t 
        // noderna i Y = Y = {a+1, a+2,..., a+b}
        for (int i = X + 1; i <= X + Y; i++) {
            io.println((i + 1) + " " + t + " 1");
        }

        // utdata flushas
        io.flush();

    }

    void readMaxFlowSolution() {
        // läsa antal noder
		V = io.getInt();

        // läsa tre tal: s, t och total flöde från s till t
		s = io.getInt();
		t = io.getInt();
		int totalFlow = io.getInt();

        // läsa antalet kanter med positivt flöde
		int flowE = io.getInt();

        //skapar en ny tvådimensionell array, nu lägger vi till flödet f från a till b som kolum 3
        flowEdges = new int[flowE][3];
		
		for (int i = 0; i < flowE; ++i) {
			flowEdges[i][0] = io.getInt(); // a
            flowEdges[i][1] = io.getInt(); // b
            flowEdges[i][2] = io.getInt(); // f
		}
    }

    /**
     * Översätt lösningen på flödesproblemet till en lösning på matchningsproblemet.
     */
    void writeBipMatchSolution() {
        int maxMatch = 0;
        int[][] matchingGraph = new int[X + 1][X + Y + 1];

        // markera kanter som har flöde 1 
        for (int i = 0; i < E; i++) {
            int a = flowEdges[i][0] - 1;
            int b = flowEdges[i][1] - X - 1;
            if (a >= 1 && a <= X && b >= X + 1 && b <= X + Y) {
                matchingGraph[a][b] = 1;
            }
        }

        // räkna matchningarna
        for (int i = 1; i <= X; i++) {
            for (int j = X + 1; j <= X + Y; j++) {
                if (matchingGraph[i][j] == 1) {
                    maxMatch++;
                }
            }
        }

        io.println(X + " " + Y);
        io.println(maxMatch);

        // skriv ut matchningarna
        for (int i = 1; i <= X; i++) {
            for (int j = X + 1; j <= X + Y; j++) {
                if (matchingGraph[i][j] == 1) {
                    io.println(i + " " + j);
                }
            }
        }
        io.flush();
    }

    steg1() {
        // skapar kattio objektet och sparar det i variabeln io 
        io = new Kattio(System.in, System.out);
        readBipartiteGraph();
        writeFlowGraph();
        readMaxFlowSolution();
        writeBipMatchSolution();
          // Kom ihåg att stänga ner Kattio-klassen
	    io.close();
    }

    public static void main (String[] args) {
        new steg1();
    }
}
