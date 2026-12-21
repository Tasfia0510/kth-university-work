#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>
#include <stdatomic.h>
     
int num_threads = 0;
     
typedef struct node { 
     int node_id;      //a unique ID assigned to each node
     struct node *next;
} Node;

// Node *top; // top of stack
_Atomic(Node *) top; // top of stack for cas

pthread_mutex_t mutex;
atomic_int next_node_id = 0;
atomic_int next_thread_id = 0; 

/*Option 1: Mutex Lock*/
void push_mutex() { 
     Node *old_node;
     Node *new_node;
     new_node = malloc(sizeof(Node)); 
    
     // lock mutex
     pthread_mutex_lock(&mutex);

     //update top of the stack below
     old_node = top;
     new_node -> next = old_node;
     top = new_node;

     //assign a unique ID to the new node. read the value of next_node and increase one
     new_node-> node_id = atomic_fetch_add(&next_node_id,1);

     // unlock mutex
     pthread_mutex_unlock(&mutex);
}

int pop_mutex() { 
     Node *old_node;
     Node *new_node;

     // lock mutex
     pthread_mutex_lock(&mutex);

     old_node = top; // save current top

     //update top of the stack below if not empty
     if(old_node != NULL) {
          top = old_node ->next;
     }

     if(old_node == NULL) {
          // unlock mutex
          pthread_mutex_unlock(&mutex);
          return -1;
     }
     int save_id = old_node->node_id;
     // unlock mutex
     pthread_mutex_unlock(&mutex);

     free(old_node);

     return save_id;
}

/*Option 2: Compare-and-Swap (CAS)*/
void push_cas() { 
     Node *old_node;
     Node *new_node;
     new_node = malloc(sizeof(Node)); 

     //assign a unique ID to the new node
     new_node->node_id = atomic_fetch_add(&next_node_id, 1);

     //update top of the stack below
     old_node = atomic_load(&top); // gets the value of top node and stores it in old node
     new_node->next = old_node;    
     // control if top node has the same value as old node, if it is update top to new_node
     while (!atomic_compare_exchange_weak(&top, &old_node, new_node)) { 
          new_node->next = old_node;
     } 
}

int pop_cas() { 
     Node *old_node;
     Node *new_node;

     //update top of the stack below
     old_node = atomic_load(&top);

     //update top of the stack below if not empty
     while (old_node != NULL) {
          new_node = old_node->next;

          if (atomic_compare_exchange_weak(&top, &old_node, new_node)) {
               int save_id = old_node->node_id;
               return save_id;
          }
     }

     return -1;
}

/* the thread function */
void *thread_func(void *arg) { 
     // get the value from the thread and save it as an int
     int opt = *(int *)arg;

     /* Assign each thread an id so that they are unique in range [0, num_thread -1 ] */
     int my_id = atomic_fetch_add(&next_thread_id, 1);

     if( opt==0 ){
          push_mutex();push_mutex();pop_mutex();pop_mutex();push_mutex();
     }else{
          push_cas();push_cas();pop_cas();pop_cas();push_cas();
     }
     
     printf("Thread %d: exit\n", my_id);
     pthread_exit(0);
}

int main(int argc, char *argv[])
{
     num_threads = atoi(argv[1]);
     top = NULL;

     /* Option 1: Mutex */ 
     int mutex_opt = 0;
     pthread_mutex_init(&mutex, NULL); // Initiliaze 
     pthread_t *workers = malloc(sizeof(pthread_t)* num_threads);
     for (int i = 0; i < num_threads; i++) { 
          pthread_attr_t attr;
          pthread_attr_init(&attr);
          pthread_create(&workers[i], &attr, thread_func, &mutex_opt); 
     }
     for (int i = 0; i < num_threads; i++) 
          pthread_join(workers[i], NULL);

     //Print out all remaining nodes in Stack
     printf("Mutex: Remaining nodes \n");

     /*free up resources properly */
     int count = 0;
     while (top != NULL) {
          Node *temp= top;
          top = top->next;
          free(temp);
          count++;
     }
     printf("%d\n", count);

     /* Option 2: CAS */ 
     int cas_opt = 1;
     //reset thread counter
     atomic_store(&next_thread_id, 0);

          for (int i = 0; i < num_threads; i++) { 
          pthread_attr_t attr;
          pthread_attr_init(&attr);
          pthread_create(&workers[i], &attr, thread_func, &cas_opt); 
     }
     for (int i = 0; i < num_threads; i++) 
          pthread_join(workers[i], NULL);

     //Print out all remaining nodes in Stack
     printf("CAS: Remaining nodes \n");
     
     /*free up resources properly */
     int count_cas = 0;
     while (top != NULL) {
          Node *temp= top;
          top = top->next;
          free(temp);
          count_cas++;
     }
     printf("%d\n", count_cas);
     free(workers);

     return 0;
}
