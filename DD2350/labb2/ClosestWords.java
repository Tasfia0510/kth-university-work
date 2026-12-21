/* Labb 2 i DD2350 Algoritmer, datastrukturer och komplexitet    */
/* Se labbinstruktionerna i kursrummet i Canvas                  */
/* Ursprunglig författare: Viggo Kann KTH viggo@kth.se           */
import java.util.LinkedList;
import java.util.List;

// optimering 1: ta bort partDist som har en exponentiell tidskomplexitet O(3^n) 

// optimering 2: Dynamisk programmering - lade till partDistDynprogM som skapar en DP-matris och återanvänder resultaten
// som gjorde att vi fick tidskomplexitet O(n*m) 

// optimering 3: hinten vi fick av Q9 och Q10 på förberedelsematerialet. Vi kan titta på föregående ord och nuvarande ord 
// för att se hur många bokstäver de har gemensamt, så vi kan återanvända rader. Vi skapar matrisen en gång och återanvänder för alla ord i listan.
// I värsta fall är tidskomplexiteten fortfarande O(n*m) men 
// i vissa fall med många av samma prefix kan flera beräkningar sparas

public class ClosestWords {
  LinkedList<String> closestWords = null;

  int closestDistance = -1;

  // skapa en matris som kan ta max 39 tecken enl det som står på kattis 
  int[][] M = new int [40] [40];

  // föregående ord 
  String previousWord = null;

  int partDistDynprogM(String w1, String w2) {
    int x = w1.length();
    int y = w2.length();

    // Optimering 3! 
    int samePrefix = 0;

    //tittar hur många bokstäver som är lika i början 
    if(previousWord != null) {
      while(samePrefix < w1.length() && samePrefix < previousWord.length() && w1.charAt(samePrefix) == previousWord.charAt(samePrefix)) {
        samePrefix++;
      }
    }

    // Basfall, fyll i första raden om vi inte har ett tidigare ord 
    if(previousWord == null) {
      for (int j = 0; j <= y; j++) {
        M[0][j] = j;
      }
    }

    // Beräkna resten av matrisen M från rad prefix + 1 då prefix raderna redan är beräknade
    for (int i = samePrefix + 1; i <= x; i++) {
      // fyll första kolumnen
      M[i][0] = i;
      for (int j = 1; j <= y; j++) {
        int cost;
        if (w1.charAt(i-1) == w2.charAt(j-1)) {
          cost = 0; 
        } else {
          cost = 1;
        }
        // Math min kan endast jämföra två tal åt gången
        M[i][j] = Math.min(M[i-1][j-1] + cost, Math.min(M[i-1][j] + 1, M[i][j-1] + 1));
      }
    }
    // kom ihåg senaste ordet så vi kan jämföra
    previousWord = w1;
    return M[x][y]; 
  }

  public ClosestWords(String w, List<String> wordList) {
    for (String s : wordList) {
      int dist = partDistDynprogM(s, w);
      // System.out.println("d(" + w + "," + s + ")=" + dist);
      if (dist < closestDistance || closestDistance == -1) {
        closestDistance = dist;
        closestWords = new LinkedList<String>();
        closestWords.add(s);
      }
      else if (dist == closestDistance)
        closestWords.add(s);
    }
  }

  int getMinDistance() {
    return closestDistance;
  }

  List<String> getClosestWords() {
    return closestWords;
  }
}
