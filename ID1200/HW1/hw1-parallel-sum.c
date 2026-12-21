// QUESTION 3
#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>

// to be able to use gettimeofday()
#include <sys/time.h>

// Global variables
int num_threads = 0;

// added array
float array[1000301];

// pointer to the threads part sums
double *partial_sums; 

// variable for the size of the array.
int array_size = sizeof(array) / sizeof(array[0]);
     
// to be able to receive unique ids for the threads.
void *thread_func(void *arg); /* the thread function */

int main(int argc, char *argv[])
{
     num_threads = atoi(argv[1]);
     /* Initialize an array of random values */ 
     for (int i = 0; i < array_size; i++) {
          // rand() produces number from 0 up to RAND_MAX, gives a range of [0,1] during division
          array[i] = (float)rand() / RAND_MAX; 
     }

     /* Perform Serial Sum */
     float  sum_serial = 0.0;
     double time_serial = 0.0;
     struct timeval start, end;

     //Timer Begin
     gettimeofday(&start, NULL);

     for (int i = 0; i < array_size; i++) {
          sum_serial += array[i]; 
     }
     
     //Timer End
     gettimeofday(&end, NULL);
     time_serial = (end.tv_sec - start.tv_sec) + (end.tv_usec - start.tv_usec) / 1e6;
     printf("Serial Sum = %f, time = %.6f \n", sum_serial, time_serial);

     /* Create a pool of num_threads workers and keep them in workers */ 
     pthread_t *workers;
     workers = malloc(num_threads * sizeof(pthread_t));  
     int *ids = malloc(num_threads * sizeof(int));  
     partial_sums = malloc(num_threads * sizeof(double));  

     double time_parallel = 0.0;
     double sum_parallel = 0.0;

     //Timer Begin
     gettimeofday(&start, NULL);

     for (int i = 0; i < num_threads; i++) { 
          ids[i] = i; 
          pthread_attr_t attr;
          pthread_attr_init(&attr);
          pthread_create(&workers[i], &attr, thread_func, &ids[i]); 
     }

     for (int i = 0; i < num_threads; i++) 
          pthread_join(workers[i], NULL);

     for (int i = 0; i < num_threads; i++) 
          sum_parallel += partial_sums[i];

     //Timer End
     gettimeofday(&end, NULL);
     time_parallel = (end.tv_sec - start.tv_sec) + (end.tv_usec - start.tv_usec) / 1e6;
     printf("Parallel Sum = %f , time = %.3f \n", sum_parallel, time_parallel);
     
     /*free up resources properly */
     free(ids);
     free(workers);   
     free(partial_sums); 
}

void *thread_func(void *arg) { 
     /* Assign each thread an id so that they are unique in range [0, num_thread -1 ] */
     int my_id = *(int *)arg;
     int slice = array_size / num_threads; 
     int start = my_id * slice;
     int end;
     if (my_id == num_threads-1) {
          end = array_size;
     } else {
          end = start + slice;
     }

     /* Perform Partial Parallel Sum Here */
     float my_sum = 0.0;
     for (int i = start; i < end;i++) {
          my_sum += array[i];
     }

     partial_sums[my_id] = my_sum;

     printf("Thread %d sum = %f\n", my_id, my_sum);
     pthread_exit(0);
}
