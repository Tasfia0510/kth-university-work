#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>
          
typedef struct page { 
     int page_id;
     int reference_bit;
     struct page *next;
     // @other auxiliary 
} Node;

// @create an active list
Node *active_list = NULL;

// @create an inactive list
Node *inactive_list = NULL;

// mutext så att player och checker inte läser av från samma linked list
pthread_mutex_t lock;
int *ref_string;
int *total_refs;
int N;
int M;
int water_mark;
// flagga så att checker vet när den ska sluta
int player_done = 0;

void *player_thread_func(void *arg) { 
     // @Add code for player
     for (int i = 0; i < 10000; i++) {
          int p_id = ref_string[i];
          pthread_mutex_lock(&lock);

          // kollar om page redan finns i active list innan vi lägger till den
          Node *current = active_list;
          Node *previous = NULL;
          Node *target = NULL;

          while (current != NULL) {
               if (current->page_id == p_id) {
                    target = current;
                    break;
               }
               previous = current;
               current = current->next;
          }
          
          if (target != NULL) {
               if (previous == NULL) {
                    // page låg i början
                    active_list = target->next;
               } else {
                    // page låg inte i början (mitten eller sist)
                    previous->next = target->next;
               }
               target->reference_bit = 1;
               target->next = NULL; 
          }
          else {
               // page finns inte i active list, kolla då i inactive list
               current = inactive_list;
               previous = NULL;
               while (current != NULL) {
                    if (current->page_id == p_id) {
                         target = current;
                         break;
                    }
                    previous = current;
                    current = current->next;
               }
               if (target != NULL) {
                    if (previous == NULL) {
                         inactive_list = target->next;
                    } else {
                         previous->next = target->next;
                    }
                    target->next = NULL; 
               } else {
                    // page finns inte i någon lista
                    target = malloc(sizeof(Node));
                    target->page_id = p_id;
                    target->next = NULL;
               }
               target->reference_bit = 1;
          }

          // flytta page till slutet av active list
          if (active_list == NULL) {
               active_list = target;
          } else {
               Node *tail = active_list;
               while (tail->next != NULL) {
                    tail = tail->next;
               }
               tail->next = target;
          }

          // räkna hur många pages finns i active list just nu
          int count = 0;
          Node *c = active_list;
          while (c != NULL) {
               count++;
               c = c->next;
          } 
          // om vi överskrider vattenmärket 
          if (count > (water_mark) && active_list != NULL) {
               Node *victim = active_list;
               active_list = active_list->next;
               // flyttar först till inactive list
               victim ->next = inactive_list;
               inactive_list = victim;
          }
          pthread_mutex_unlock(&lock);
          usleep(10);    
     }
     pthread_mutex_lock(&lock);
     player_done = 1;
     pthread_mutex_unlock(&lock);   
     pthread_exit(0);
}

void *checker_thread_func() { 
     // @Add code for checker
     // blir 1 när player har räknat klart
     int done = 0;
     while(!done) {
          usleep(M);
          pthread_mutex_lock(&lock);
          Node *current = active_list;
          while (current != NULL) {
               if (current->reference_bit == 1) {
                    // räkna och nollställ biten så att vi kan upptäcka nästa referens
                    total_refs[current->page_id]++;
                    current->reference_bit = 0;
               }
               current = current->next;
          }
          done = player_done;
          pthread_mutex_unlock(&lock);
     }
     pthread_exit(0);
}


int main(int argc, char *argv[])
{
     int n = atoi(argv[1]);
     int m = atoi(argv[2]);
     N = n;
     M = m;
     water_mark = 0.7 * N;

    // @create a random reference string of N
    ref_string = malloc(10000 * sizeof(int));
    // nollställer minnet så alla räknare börjar från 0
    total_refs = calloc(N, sizeof(int));
    
    for (int i = 0; i < 10000; i++) {
     ref_string[i] = rand() % N;
    }

    pthread_mutex_init(&lock, NULL);

     /* Create two workers */ 
     pthread_t player;   
     pthread_t checker;    

     pthread_create(&player, NULL, player_thread_func, NULL); 
     pthread_create(&checker, NULL, checker_thread_func, NULL); 
     
     pthread_join(player, NULL);
     pthread_join(checker, NULL);

     printf("Page_Id, Total_Referenced\n");
     //@Print out the statistics of page references
     for (int i = 0; i < N; i++) {
          printf("%d, %d\n", i, total_refs[i]);
     }
     
     printf("Pages in active list: ");
     //@Print out the list of pages in active list
     Node *current = active_list;
     while (current != NULL) {
          printf("%d", current->page_id);
          if (current->next != NULL) {
               printf(", ");
          }
          current = current->next;
     }

     printf("\n");

     printf("Pages in inactive list: ");
     //@Print out the list of pages in inactive list
     current = inactive_list;
     while (current != NULL) {
          printf("%d", current->page_id);
          if (current->next != NULL) {
               printf(", ");
          }
          current = current->next;
     }

     printf("\n");
     
     /*free up resources properly */
     pthread_mutex_destroy(&lock);
     free(ref_string);
     free(total_refs);
     // frigör alla noder i båda listorna
     Node *temp;
     while (active_list != NULL) {
          temp = active_list;
          active_list = active_list->next;
          free(temp);
     }
     while (inactive_list != NULL) {
          temp = inactive_list;
          inactive_list = inactive_list->next;
          free(temp);
     }
     return 0;
}
