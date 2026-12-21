// QUESTION 4
#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>
#include <sys/time.h>

// Global variables
int num_threads = 0;
float *array;
int array_size = 0;
int **partial_histogram;
int num_bins = 0;
     
void *thread_func(void *arg); /* the thread function */

int main(int argc, char *argv[])
{
    num_threads = atoi(argv[1]);
    array_size = atoi(argv[2]);
    num_bins = atoi(argv[3]);

     /* Initialize an array of random values */ 
     array = malloc(array_size * sizeof(float));
     for (int i = 0; i < array_size; i++) {
          // rand() produces number from 0 up to RAND_MAX, gives a range of [0,1] during division
          array[i] = (float)rand() / RAND_MAX; 
     }

     /* Master thread that builds the histogram*/
     int *histogram = malloc(num_bins * sizeof(int));
     for (int i = 0; i < num_bins; i++) {
          histogram[i] = 0; 
     }

     double time_serial = 0.0;
     struct timeval start, end;

     //Timer Begin
     gettimeofday(&start, NULL);

     for (int i = 0; i < array_size; i++) {
        int bin = (int)(array[i] * num_bins);
        if (bin == num_bins) {
            bin = num_bins - 1;
        } 
        histogram[bin]++;
     }

     //Timer End
     gettimeofday(&end, NULL);
     time_serial = (end.tv_sec - start.tv_sec) + (end.tv_usec - start.tv_usec) / 1e6;
     printf("Serial histogram time = %.6f \n", time_serial);

     /* Create partial histograms for each thread */
     partial_histogram = malloc(num_threads * sizeof(int *));

     for (int i = 0; i < num_threads; i++) {
        partial_histogram[i] = malloc(num_bins * sizeof(int));
        
        for (int j = 0; j < num_bins; j++) {
            partial_histogram[i][j] = 0;
        }
     }
     
     /* Create a pool of num_threads workers and keep them in workers */ 
     pthread_t *workers;
     workers = malloc(num_threads * sizeof(pthread_t));  
     int *ids = malloc(num_threads * sizeof(int));  

     double time_parallel = 0.0;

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

     for (int i = 0; i < num_threads; i++) {
        for (int j = 0; j < num_bins; j++) {
            histogram[j] += partial_histogram[i][j];
        }
     }

     //Timer End
     gettimeofday(&end, NULL);
     time_parallel = (end.tv_sec - start.tv_sec) + (end.tv_usec - start.tv_usec) / 1e6;
     printf("Parallel histogram time = %.6f \n", time_parallel);
     
     /*free up resources properly */
     for(int i = 0; i < num_threads; i++) {
        free(partial_histogram[i]);
     }
     free(partial_histogram); 
     free(histogram); 
     free(workers); 
     free(ids); 
     free(array); 

     return 0; 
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
     for (int i = start; i < end;i++) {
        int bin = (int)(array[i] * num_bins);
        if (bin == num_bins) {
            bin = num_bins - 1;
        } 
        partial_histogram[my_id][bin]++;
     }
     pthread_exit(0);
}
