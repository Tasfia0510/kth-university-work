// QUESTION 6
#include <pthread.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <semaphore.h>

#define NUM_THREADS 8

typedef struct {
    int id;
    int priority;      // lower is more important
    int burst_time;    // CPU burst time
    int remaining;     // remaining time
} thread_info_t;

thread_info_t threads[NUM_THREADS];

// Global scheduler lock: only one thread "on CPU" at a time
pthread_mutex_t sched_lock = PTHREAD_MUTEX_INITIALIZER;
pthread_cond_t  sched_cond = PTHREAD_COND_INITIALIZER;
int current_running_tid = -1;   // the id of thread allowed to run

// helper to solve TODO 1 and then to reuse in TODO 2 
int choose_better(int i, int best) {
    // base case 
    if(best == -1) {
        best = i;
    }
    // checks if there is a lowest priority
    if(threads[i].priority < threads[best].priority) {
        best = i;
    }

    // if there is multiple of the same priority then choose lowest id as said in instruction
    if (threads[i].priority == threads[best].priority && threads[i].id < threads[best].id) {
        best = i;
    }
    return best;
}

int pick_next() {
    int best = -1;
    for (int i = 0; i < NUM_THREADS; i++) {
        if (threads[i].remaining > 0) {
                // TODO: choose the thread with the highest priority.
                //       break ties by lowest id.
               best = choose_better(i,best);
            }
        }
    return best;
}


void schedule() {
    pthread_mutex_lock(&sched_lock);
    current_running_tid = pick_next();
    pthread_cond_broadcast(&sched_cond);
    pthread_mutex_unlock(&sched_lock);
}

void *thread_func(void *arg) {
    thread_info_t *t = (thread_info_t *)arg;

    while (1) {
        pthread_mutex_lock(&sched_lock);
        while (current_running_tid != t->id && t->remaining > 0)
            pthread_cond_wait(&sched_cond, &sched_lock);

        if (t->remaining <= 0) {
            pthread_mutex_unlock(&sched_lock);
            break;
        }

        printf("Thread %d (prio %d) runs for %d units\n",
               t->id, t->priority, t->remaining);
        t->remaining = 0;
        pthread_mutex_unlock(&sched_lock);

        schedule();  // pick the next thread
    }
    return NULL;
}

int main() {
    pthread_t tids[NUM_THREADS];
    int prios[]  = {3, 3, 2, 2, 2, 6, 7, 1}; // lower has higher priority
    int bursts[] = {7, 6, 2, 8, 7, 1, 1, 9};

    for (int i = 0; i < NUM_THREADS; i++) {
        threads[i].id = i;
        threads[i].priority = prios[i];
        threads[i].burst_time = threads[i].remaining = bursts[i];
        pthread_create(&tids[i], NULL, thread_func, &threads[i]);
    }

    sleep(1);       
    schedule();     // kick off scheduling

    for (int i = 0; i < NUM_THREADS; i++) 
        pthread_join(tids[i], NULL);


    // TODO: print each thread's waiting time and turnaround time.
    int current_time = 0;
    int total_waiting = 0;
    int total_turnaround = 0;
    int thread_used[NUM_THREADS] = {0};
    
    for (int i = 0; i < NUM_THREADS; i++) {
        int best = -1;

        for(int j = 0; j < NUM_THREADS; j++) {
        if(!thread_used[j]) {
            best = choose_better(j,best);
        }
        }
        int waiting = current_time;
        int turnaround = waiting + threads[best].burst_time;

        printf("Thread %d \t Waiting: %d \t Turnaround %d \n", best, waiting, turnaround);

        total_waiting += waiting;
        total_turnaround += turnaround;

        current_time += threads[best].burst_time;
        thread_used[best] = 1;
        
    }
    
    // TODO: print the average waiting time and turnaround time.
    printf("Average waiting time: %.2f\n", (double)total_waiting/ NUM_THREADS);
    printf("Average turnaround time: %.2f\n", (double) total_turnaround/ NUM_THREADS);

    return 0;
}

