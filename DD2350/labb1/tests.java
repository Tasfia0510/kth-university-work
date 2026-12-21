package labb1;
public class tests {
    public static void main(String[] args) {
        persistantArray.TreeVersion a = persistantArray.newarray().tree.peek();
        
        persistantArray.TreeVersion z = persistantArray.set(a, 1, 17);
         // kontrollera att trädet fick rätt höjd
        if (z.height == 1) {
            System.out.println("SET test passed");
        } else {
            System.out.println("SET test failed");
        }
        // sätta värdet 17 på index 3 
        persistantArray.TreeVersion b = persistantArray.set(a, 3, 13);

        // kontrollera att trädet fick rätt höjd
        if (b.height == 2) {
            System.out.println("SET test passed");
        } else {
            System.out.println("SET test failed");
        }

        // kontrollera att vi kan hämta värdet 17 på index 3
        int value = persistantArray.get(b,3);

        if(value == 13) {
            System.out.println("GET test passed");
        } else {
            System.out.println("GET test failed :/");
        }

        //testa gleshet 
        int gles = persistantArray.get(b,2);
        if(gles == 0) {
            System.out.println("GET test GLES passed");
        } else {
            System.out.println("GET test failed with the value:" + gles);
        }


        //  testa A fallet på maxinintervall !!! 

        // bygger upp ett träd för att testa maxininterval!!!  B - E FALL
        persistantArray.TreeVersion c = persistantArray.set(a, 0, 10);
        persistantArray.TreeVersion d = persistantArray.set(c, 1, 20);
        persistantArray.TreeVersion e = persistantArray.set(d, 2, 30);
        persistantArray.TreeVersion f = persistantArray.set(e, 3, 40);

        // B ett enda index löv 
        int maxSingle = persistantArray.maxininterval(f, 2,2);
        if(maxSingle == 30) {
            System.out.println("MAXININTERVAL test B passed");
        } else {
            System.out.println("MAXININTERVAL test B failed, max you got: " + maxSingle);
        }

        // C left och right i vänster delträd
        int maxLeft = persistantArray.maxininterval(f,0,1);

        if(maxLeft == 20) {
            System.out.println("MAXININTERVAL test C passed");
        } else {
            System.out.println("MAXININTERVAL test C failed, max you got: " + maxLeft);
        }

        // D left och right i höger delträd
        int maxRight = persistantArray.maxininterval(f,2,3);

        if(maxRight == 40) {
            System.out.println("MAXININTERVAL test D passed");
        } else {
            System.out.println("MAXININTERVAL test D failed, max you got:" + maxRight);
        }

         // E left och right i olika delträd
         int maximum = persistantArray.maxininterval(f,1,2);

         if(maximum == 30) {
             System.out.println("MAXININTERVAL test E passed");
         } else {
             System.out.println("MAXININTERVAL test E failed, max you got:" + maximum);
         }

    }
}
