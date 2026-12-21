import java.util.ArrayList;

public class heuristik {

    // io är ett objekt av klassen Kattio som hjälper oss att läsa indata och skriva utdata
    Kattio io;

    int n;  // antal roller
    int s;  // antal scener
    int k;  // antal skådespelare

    ArrayList<Integer>[] possibleActors;
    ArrayList<Integer>[] conflictingRoles;   // roller som inte får spelas av samma skådespelare
    ArrayList<Integer>[] assignedRoles;     // roller som varje skådespelare har fått

    void readCasting() {
        n = io.getInt();  
        s = io.getInt(); 
        k = io.getInt(); 

        // numrering börjar från 1, inte 0
        possibleActors = new ArrayList[n + 1];
        conflictingRoles = new ArrayList[n + 1];

        // skapar en tom lista för varje roll: r_1, r_2, r_3 etc
        for (int i = 1; i <= n; i++) {
            possibleActors[i] = new ArrayList<>();
            conflictingRoles[i] = new ArrayList<>();
        }

        // yttre loop går igenom alla roller, inre loop läser in vilka de möjliga skådespelare är (deras nummer) för varje roll
        for (int i = 1; i <= n; i++) {
            int count = io.getInt();
            for (int j = 0; j < count; j++) {
                possibleActors[i].add(io.getInt());
            }
        }

        // läser in scenenerna och bygger upp konfliktlistan 
        // yttre loop: räknar antalet scener, vilka roller som spelas i varje scen sparas i en tillfällig array 
        for (int i = 0; i < s; i++) {
            int count = io.getInt();
            int[] scene = new int[count];
            for (int j = 0; j < count; j++) {
                scene[j] = io.getInt();
            }

            // går igenom alla par av roller i scenen och lägger in dem i varandras conflictingRoles
            for (int j = 0; j < count; j++) {
                for (int m = j+1; m < count; m++) {
                    int role1 = scene[j];
                    int role2 = scene[m];

                    conflictingRoles[role1].add(role2);
                    conflictingRoles[role2].add(role1);
                }
            }
        }
        
        assignedRoles = new ArrayList[k+n+1];
        for (int i = 1; i < assignedRoles.length; i++) {
            assignedRoles[i] = new ArrayList<>();
        }
    }

        // kollar om skådespelaren kan spela rollen utan konflikt
        // "kan den här skådespelaren ta den här rollen utan att hamna i en scen med sig själv"
        boolean canAssignRole(int actor, int role) {
            for (int i = 0; i < conflictingRoles[role].size(); i++) {
                int otherRole = conflictingRoles[role].get(i);
                if (assignedRoles[actor].contains(otherRole)) {
                    return false;
                }
            }
            return true;
        }

        void giveDivasRoles() {
            for (int r1 = 1; r1 <= n; r1++) {
                if (possibleActors[r1].contains(1)) {

                    for (int r2 = 1; r2 <= n; r2++) {
                        if (possibleActors[r2].contains(2) && r1 != r2) {
                            if (!conflictingRoles[r1].contains(r2)) {
                                assignedRoles[1].add(r1);
                                assignedRoles[2].add(r2);
                                return; 
                            }
                        }
                    }
                }
            }

        }

        void giveRestRoles() {
            int superActor = k + 1;
            for (int role = 1; role <= n; role++) {
                // kollar så att inga roller har tilldelats till en diva
                if (!assignedRoles[1].contains(role) && !assignedRoles[2].contains(role)) {
                    boolean isAssigned = false;
                    // tittar om en skådespelare som har roller kan användas, väljer den första som inte är en diva OCH har en roll utan konflikt
                    for(int i =0; i < possibleActors[role].size(); i++) {
                        int actor = possibleActors[role].get(i);
                        // tittar om det är ok att lägga till roll
                        if(actor != 1 && actor != 2 && canAssignRole(actor, role)) {
                            assignedRoles[actor].add(role);
                            isAssigned = true;
                            break;
                        }
                    }
                   
                    // om inget av ovanstående funkar så lägger vi till superskådis
                    if(!isAssigned) {
                        assignedRoles[superActor].add(role);
                        superActor++;
                    }
                }
            }
        }

    void output() {
        // rad 1 : antal skådespelare som fått roller 
        int actorsInUse = 0;

        for(int i = 1; i < assignedRoles.length; i++) {
            if(!assignedRoles[i].isEmpty()) {
                actorsInUse++;
            }
        }
        io.println(actorsInUse);

        // Resterande rader: En rad för varje skådespelare (som fått roller) med skådespelarens nummer, 
        // antalet roller skådespelaren tilldelats samt numren på dessa roller

        for(int i = 1; i < assignedRoles.length; i++) {
            if(!assignedRoles[i].isEmpty()) {
            io.print(i + " ");
            io.print(assignedRoles[i].size() + " ");

            for(int role : assignedRoles[i]) {
                io.print(role + " ");
            }
            io.println();
        }

    }

    }

    heuristik() {
        io = new Kattio(System.in, System.out);
        readCasting();
        giveDivasRoles();
        giveRestRoles();
        output();
        io.close();
    }

    public static void main (String[] args) {
        new heuristik();
    }

    
}
