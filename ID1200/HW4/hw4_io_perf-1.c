// TESTING: 
// 1. gcc -o hw4_io_perf hw4_io_perf-1.c -pthread
// 2. ./hw4_io_perf 16000000 1
// 3. ./hw4_io_perf 16000000 2
// 4. ./hw4_io_perf 16000000 4
// 5  ./hw4_io_perf 160000000 2

#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>

// added these libraries from demo file 4
#include <fcntl.h>
#include <sys/stat.h>
#include <errno.h>
#include <string.h>  

// for timer to calculate write bandwidth
#include <time.h>

typedef struct {
     off_t offset; // position
     size_t bytes;   
} request;

typedef struct {
     int fd;
     char *buf;
     request *reqs; 
     int req_per_slice;
} thread_arguments;

void *reader_thread_func(void *arg) { 
     thread_arguments *a = (thread_arguments *) arg;
     
     // @Add code for reader threads
     char read_buffer[16384]; // biggest request size 

     // @Given a list of [offset1, bytes1], [offset2, bytes2], ...
     // @for each: read bytes_i from offset_i
     for (int i = 0; i < a->req_per_slice; i++) {
          pread(a->fd, read_buffer, a->reqs[i].bytes, a->reqs[i].offset);
     }
     pthread_exit(0);
}

void *writer_thread_func(void *arg) { 
     thread_arguments *a = (thread_arguments *) arg;
     
     // @Add code for writer threads
     // @Given a list of [offset1, bytes1], [offset2, bytes2], ...
     // @for each: write bytes_i to offset_i
     for (int i = 0; i < a->req_per_slice; i++) {
          pwrite(a->fd, a->buf, a->reqs[i].bytes, a->reqs[i].offset);
     }
     pthread_exit(0);
}

int main(int argc, char *argv[])
{
     int n = atoi(argv[1]); //number of bytes
     int p = atoi(argv[2]); //number of threads

     // @create a file for saving the data
     int fd = open("path", O_CREAT | O_RDWR | O_TRUNC, 0761);    // owner access = 7, group access = 6, public access = 1

     // @allocate a buffer and initialize it
     char *buf = malloc(n);
     for (int i = 0; i < n; i++) {
          buf[i] = i;                                              
     }

     // @create two lists of 100 requests in the format of [offset, bytes]
     
     // @List 1: sequtial requests of 16384 bytes, where offset_n = offset_(n-1) + 16384
     // @e.g., [0, 16384], [16384, 16384], [32768, 16384] ...
     // @ensure no overlapping among these requests.
     request list1[100];
     for (int i = 0; i < 100; i++) {
          list1[i].offset = (off_t) i * 16384;
          list1[i].bytes = 16384;
     }

     // @List 2: random requests of 128 bytes, where offset_n = random[0,N/4096] * 4096
     // @e.g., [4096, 128], [16384, 128], [32768, 128], etc.
     // @ensure no overlapping among these requests.
     request list2[100];
     for (int i = 0; i < 100; i++) {                       
          off_t offset;
          int ok = 0;                                       // 0 means not valid yet (not unique)

          while (!ok) {
               offset = (off_t) (rand() % (n/4096) * 4096); // randomize an offset
               ok = 1;                                      // assume its unique
               for (int j = 0; j < i; j++) {
                    if (list2[j].offset == offset) {   
                         ok = 0;                            // if not unique, randomize again
                    }
               }
          }

          list2[i].offset = offset;
          list2[i].bytes = 128;
     }

     /* LIST 1: WRITE */

     // @start timing 
     struct timespec start, end;
     clock_gettime(CLOCK_MONOTONIC, &start);

     /* Create writer workers and pass in their portion of list1 */   
     pthread_t tid[p];
     thread_arguments args[p];
     int requests_per_thread = 100 / p;
     int leftover_requests = 100 % p;
     int first_request = 0;

     // goal is that all requests gets the same number of threads, even distribution
     for (int t = 0; t < p; t++) {
          args[t].fd = fd;
          args[t].buf = buf;
          args[t].reqs = list1;

          int count = requests_per_thread;
          if (t < leftover_requests) {
               count++;
          }

          args[t].reqs = &list1[first_request];
          args[t].req_per_slice = count; 
          first_request += count;
          pthread_create(&tid[t], NULL, writer_thread_func, &args[t]);
     }

     /* Wait for all writers to finish */ 
     for (int t = 0; t < p; t++) {
          pthread_join(tid[t], NULL);
     }

     // @close the file 
     close(fd);

     // @end timing 
     clock_gettime(CLOCK_MONOTONIC, &end);
     double elapsed_time = (end.tv_sec - start.tv_sec) + (end.tv_nsec- start.tv_nsec) / 1e9;
     double bytes_written = (100 * 16384); 
     double band_width = (bytes_written / 1e6) / (elapsed_time); // to get MB

     //@Print out the write bandwidth
     printf("List1: Write %.0f bytes, use %d threads, elapsed time %f s, write bandwidth: %f MB/s \n", bytes_written, p, elapsed_time, band_width);
     
     /* LIST 1: READ */
     // @reopen the file 
     fd = open("path", O_RDONLY);

     // @start timing 
     clock_gettime(CLOCK_MONOTONIC, &start);

     first_request = 0;
     /* Create reader workers and pass in their portion of list1 */   
     for (int t = 0; t < p; t++) {
          args[t].fd = fd;
          args[t].buf = buf;
          args[t].reqs = list1;

          int count = requests_per_thread;
          if (t < leftover_requests) {
               count++;
          }

          args[t].reqs = &list1[first_request];
          args[t].req_per_slice = count; 
          first_request += count;
          pthread_create(&tid[t], NULL, reader_thread_func, &args[t]);
     }
     
     /* Wait for all reader to finish */ 
     for (int t = 0; t < p; t++) {
          pthread_join(tid[t], NULL);
     }

     // @close the file 
     close(fd);

     // @end timing 
     clock_gettime(CLOCK_MONOTONIC, &end);
     elapsed_time = (end.tv_sec - start.tv_sec) + (end.tv_nsec- start.tv_nsec) / 1e9;
     band_width = (bytes_written / 1e6) / (elapsed_time);

     //@Print out the read bandwidth
     printf("List1: Read %.0f bytes, use %d threads, elapsed time %f s, read bandwidth: %f MB/s \n", bytes_written, p, elapsed_time, band_width);

     // @Repeat the write and read test now using List2 
     /* LIST 2: WRITE */
     fd = open("path", O_CREAT | O_RDWR | O_TRUNC, 0761);

     clock_gettime(CLOCK_MONOTONIC, &start);

     first_request = 0; 
     for (int t = 0; t < p; t++) {
          args[t].fd = fd;
          args[t].buf = buf;
          args[t].reqs = list2;

          int count = requests_per_thread;
          if (t < leftover_requests) {
               count++;
          }

          args[t].reqs = &list2[first_request];
          args[t].req_per_slice = count; 
          first_request += count;
          pthread_create(&tid[t], NULL, writer_thread_func, &args[t]);
     }

     for (int t = 0; t < p; t++) {
          pthread_join(tid[t], NULL);
     }

     close(fd);

     clock_gettime(CLOCK_MONOTONIC, &end);
     elapsed_time = (end.tv_sec - start.tv_sec) + (end.tv_nsec- start.tv_nsec) / 1e9;
     bytes_written = 100 * 128;
     band_width = (bytes_written / 1e6) / (elapsed_time);

     //@Print out the write bandwidth
     printf("List2: Write %.0f bytes, use %d threads, elapsed time %f s, write bandwidth: %f MB/s \n", bytes_written, p, elapsed_time, band_width);
    
     /* LIST 2: READ */
     fd = open("path", O_RDONLY);

     clock_gettime(CLOCK_MONOTONIC, &start);

     first_request = 0;
     for (int t = 0; t < p; t++) {
          args[t].fd = fd;
          args[t].buf = buf;
          args[t].reqs = list2;

          int count = requests_per_thread;
          if (t < leftover_requests) {
               count++;
          }

          args[t].reqs = &list2[first_request];
          args[t].req_per_slice = count; 
          first_request += count;
          pthread_create(&tid[t], NULL, reader_thread_func, &args[t]);
     }
     
     /* Wait for all reader to finish */ 
     for (int t = 0; t < p; t++) {
          pthread_join(tid[t], NULL);
     }

     // @close the file 
     close(fd);

     // @end timing 
     clock_gettime(CLOCK_MONOTONIC, &end);
     elapsed_time = (end.tv_sec - start.tv_sec) + (end.tv_nsec- start.tv_nsec) / 1e9;
     band_width = (bytes_written / 1e6) / (elapsed_time);

     //@Print out the read bandwidth
     printf("List2: Read %.0f bytes, use %d threads, elapsed time %f s, read bandwidth: %f MB/s \n", bytes_written, p, elapsed_time, band_width);


     /*free up resources properly */
     free(buf); 
}
