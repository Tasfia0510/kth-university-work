import java.util.Scanner;
import java.util.Stack;

/**
 * En persistant array implementerad som ett binary trie
 * @author Tasfia Alam & Carolina Frisk Garcia
 * 
 * För att testa filera:
 * 1. javac persistantArray.java
 * 2. java persistantArray < test1.txt     
 */

public class persistantArray {
    public static Stack<TreeVersion> tree;

    //nod klass med fyra fält: vänster, höger, värdet och maxvärdet i det subträdet
    public static class Node {
        Node left;
        Node right;
        int value;
        int maxinsubtree;
    }

    // representerar en version av arrayen, med vart den börjar (root) och hur högt den är (height)
    public static class TreeVersion {
        Node root;
        int height;

        TreeVersion(Node root, int height) {
            this.root = root;
            this.height = height;
        }
    }

    // skapar en stack och lägger till en version som är tom
    public persistantArray() {
        tree = new Stack<>();

        // skapa en ny version som startpunkt
        tree.push(new TreeVersion(null, 0) );
    }

    /**
     * räknar hur många bitar som krävs för index i, motsvarar höjden
     */
    public static int height(int i) {
        int bits = 0;
        while (i > 0) {
            // skiftar alla bitar ett steg åt höger 
            i = i >> 1;
            // räknar att vi har gått igenom varje bit
            bits++;
        }
        return bits;
    }
    
    /**
     * utökar trädets höjd genom att skapa nya rotnoder ovanför det gamla trädet
     * på så sätt kan trädet växa om vi behöver lagra större index 
     */
    public static Node growTree(Node oldRoot, int oldHeight, int newHeight) {
        // om trädet är tillräckligt högt behöver vi inte ändra något
        if (oldHeight >= newHeight) {
            return oldRoot;
        }

        // skapar ny rot ovanför det gamla (beständig)
        Node newRoot = new Node();

        // återanvänder det gamla trädet, som placeras i vänster subträd eftersom de gamla indexen får en 0 längst fram (MSB) när höjden ökar med 1
        // exempel: 11 (3) blir 011, så index 3 går fortfarande åt vänster först
        newRoot.left = oldRoot;
        
        // bevarar maxinsubtree för det nya växande trädet
        if (oldRoot != null) {
            newRoot.maxinsubtree = oldRoot.maxinsubtree;
            } else {
                newRoot.maxinsubtree = -1;
            }
        
        // fortsätter rekursivt att växa till den höjd vi behöver (dynamiskt en i taget)
        if (oldHeight + 1 < newHeight) {
            return growTree(newRoot, oldHeight + 1, newHeight);
        }

        return newRoot;
    }

    /**
     * kopierar sökvägen från roten ner till index i och återanvänder alla delträd som inte påverkas av ändringen 
     */
    public static Node copyPath(Node oldNode, int i, int value, int height) {
        Node newNode = new Node();
       
        // basfall: vi har nått botten av trädet (löven)
        if (height == 0) {
            newNode.value = value;
            newNode.maxinsubtree = value;
            return newNode;
        } 

        // titta på den aktuella biten på index i 
        int bit = (i >> (height - 1) & 1);

        Node oldLeft = null;
        Node oldRight = null;

        // om det finns en gammal nod hämtar vi deras barn, så att vi kan återanvända de delar av trädet som inte ändras
        if (oldNode != null) {
            oldLeft = oldNode.left;
            oldRight = oldNode.right;
        }

        // Bit = 0: skapa en ny väg till vänster, återanvänd höger 
        if (bit == 0) {
            newNode.left = copyPath(oldLeft, i, value, height - 1);
            newNode.right = oldRight;  
        } else {
             // Bit = 1: skapa en ny väg åt höger, återanvänd vänster
            newNode.right = copyPath(oldRight, i, value, height - 1);
            newNode.left = oldLeft;  
        }

        // räkna om maxinsubtree för den nya sökvägen
        int leftMax = -1;
        if (newNode.left != null) {
            leftMax = newNode.left.maxinsubtree;
        }
        int rightMax = -1;
        if (newNode.right != null) {
            rightMax = newNode.right.maxinsubtree;
        }
        //jämför vänster och höger och ger max 
        newNode.maxinsubtree = Math.max(leftMax, rightMax);
        return newNode;
    }
    
    // OPERATIONER

    /**
     * newarray() - skapar en ny tom array 
     */
    public static persistantArray newarray(){
        return new persistantArray();
    }

    /**
     * set(a, i, value) - sätter a[i] = value och returnerar den nya versionen av trädet, lägger på stacken
     */
    public static TreeVersion set(TreeVersion a, int i, int value) {
        if (i < 0 || value < 0) {
            throw new IllegalArgumentException("Index i eller value får inte vara negativt");
        }
        
        // räkna ut hur högt trädet måste vara för att index i ska få plats (hur många nivåer högre)
        int neededHeight = height(i);
        int newHeight = Math.max(a.height, neededHeight);
        Node oldRoot = a.root;

        // om trädet är tomt skapar vi den första noden (roten är ett löv)
        if (a.root == null) {
            Node newRoot = new Node();
            // om index är 0 räcker en enda nod 
            if (i == 0) {
                newRoot.value = value;
                newRoot.maxinsubtree = value;
                TreeVersion newVersion = new TreeVersion(newRoot, 0);
                tree.push(newVersion); //pusha till stack
                return newVersion;
            }   
        }

        // måste bygga på trädet om den nya höjden är större än det gamla
        if (newHeight > a.height) {
            oldRoot = growTree(oldRoot, a.height, newHeight);
        }

        // kopiera sökvägen från roten till index i med uppdaterad värde
        Node newRoot = copyPath(oldRoot, i, value, newHeight);
        TreeVersion newVersion = new TreeVersion (newRoot, newHeight);
        // lägger den nya versionen överst på stacken
        tree.push(newVersion);
        return newVersion;
    }

    /**
     * get ( a, i) - hämtar värdet från index i från version a 
     */
    public static int get(TreeVersion a, int i) {
        // gränsfall, vill titta på ett index som överskrider trädets höjd, sätter värdet till 0
        if(height(i) > a.height) {
            return 0;
        }

        // återanvänder logik sedan tidigare, titta på binär representation och jobbar oss nedåt till index

        //skapar en ny nod som visar vart vi är, roten 
        Node currentNode = a.root;
        
        for(int j= 0; j < a.height; j++) {
            // är den tom så ska den ge värdet 0
            if (currentNode == null) {
                return 0;
            }
             // titta på den aktuella biten på index i 
            int bit = (i >> (a.height - 1 - j) & 1);

            if(bit == 0) {
                currentNode = currentNode.left;
            } else {
                currentNode = currentNode.right;
            }
        }

        // om vi hamnar på en tom nod på slutet
        if (currentNode == null) {
            return 0; 
        }
        return currentNode.value;
    }

    /**
     * Returnerar det största elementet i a[left, right]
     */
    public static int maxininterval(TreeVersion a, int left, int right){
        //tittar först om det är ogiltigt
        // vi behövde visst titta om vänster är mindre än höger
        if(left > right) {
            return 0;
        }

        // jämför bitar och ser så höjden inte är större
        int maxIndex = 0;
        for(int i =0; i< a.height; i++) {
            maxIndex = maxIndex*2 +1;
        }

        if(height(left) > a.height) {
            return 0;
        }
        if(height(right) > a.height) {
            right = maxIndex;
        }

        int max = maxsegment(a.root, left, right, a.height);

        if (max == -1) {
            return 0;
        }

        return max; 
    }

    // För att hitta det största talet i a[left..right] anropar vi denna hjälpfunktion  som förutom roten, left och right tar rotens nivå (höjden på trädet) som parameter
    public static int maxsegment(Node root, int left, int right, int level ) {
         // A Om det inte finns något element alls i delträdet returneras -1 (dvs ett tal mindre än alla tillåtna värden) för att markera det
         if (root == null) {
            return -1;
        }
         // B Om roten är på nivå 0 är den ett löv och värdet i lövet returneras
         if (level == 0) {
             return root.value;
        }

         // C om både left och right ligger i vänster delträd 
         // motsvarande till bit(index, level − 1)
        int leftBit = (left >> (level -1)) & 1;
        int rightBit = (right >> (level -1)) & 1;

        // rekursivt kalla på maxsegment som tittar igenom vänster sökträd 
        if(leftBit == 0 && rightBit == 0) {
            return maxsegment(root.left, left, right, level-1);
        }

        // D om både left och right ligger i höger delträd 
         // rekursivt kalla på maxsegment som tittar igenom höger sökträd 
         if(leftBit == 1 && rightBit == 1) {
            return maxsegment(root.right, left, right, level-1);
        }

        // E om left och right är i olika delträd så tittar i maxrightsegment och maxleftsegment och sedan tar max av de två
        int leftMax = maxrightsegment(root.left, left, level-1 );
        int rightMax = maxleftsegment(root.right, right, level -1);
        
        return Math.max(leftMax, rightMax);
    }

    /**
     * hjälpfunktioner för fall e 
     * detta betyder med andra ord att vi ska hitta största värdet från left till högerkanten av trädet
     */
    public static int maxrightsegment(Node root, int left, int level) {
        // för att stoppa rekursionen
        if (root == null) {
            return -1;
        }

        if (level == 0) {
            return root.value;
        }

        int bit = (left >> (level -1)) & 1;
        // om biten är till höger kan vi strunta i vänster och fortsätt till höger
        if(bit == 1) {
            return maxrightsegment(root.right, left, level -1); 

        }
        // annars fortsätter vi till vänster 
        int leftMax = maxrightsegment(root.left, left, level-1);
        // då kan vi använda maxinsubtree för att få fram max på högerdelträd
        int rightMax = -1;

        if (root.right != null) {
            rightMax = root.right.maxinsubtree;
        }

        return Math.max(leftMax, rightMax);


    }
    // detta betyder med andra ord att vi ska hitta största värdet från right till vänsterkanten av trädet
    public static int maxleftsegment(Node root, int right, int level) {
         // för att stoppa rekursionen
         if (root == null) {
            return -1;
        }

        if (level == 0) {
            return root.value;
        }

        int bit = (right >> (level -1)) & 1;
        // om biten är till vänster kan vi strunta i höger och fortsätt till vänster
        if(bit == 0) {
            return maxleftsegment(root.left, right, level -1); 
        }
        // annars fortsätter vi till höger 
        int rightMax = maxleftsegment(root.right, right, level-1);
        // då kan vi använda maxinsubtree för att få fram max på vänsterdelträd
        int leftMax = -1;

        if (root.left != null) {
            leftMax = root.left.maxinsubtree;
        }

        return Math.max(leftMax, rightMax);
    }

    // Styrprogram
    public static void main(String[] args) {
        newarray();
        Scanner scanner = new Scanner(System.in);

        // läser en rad i taget 
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            // delar upp raden vid mellanslag
            String[] part = line.split(" ");
            String command = part[0];

            if (command.equals("set")) {
                int i = Integer.parseInt(part[1]);
                int value = Integer.parseInt(part[2]);

                // den aktuella versionen ligger överst på stacken
                set(tree.peek(), i, value);

            } else if (command.equals("get")) {
                int i = Integer.parseInt(part[1]);
                int value = get(tree.peek(), i);
                System.out.println(value);

            } else if (command.equals("unset")) {
                if (tree.size() > 1) {
                    tree.pop();
                }
            } else if (command.equals("maxininterval")) {
                int left = Integer.parseInt(part[1]);
                int right = Integer.parseInt(part[2]);

                // räknar max värde i den aktuella versionen 
                int max = maxininterval(tree.peek(), left, right);
                System.out.println(max);
            }
        }
        scanner.close();
    }
}