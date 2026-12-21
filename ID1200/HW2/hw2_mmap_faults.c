//#include <malloc.h>
#include <unistd.h>
#include <stdio.h>
#include <stdlib.h>
#include <sys/mman.h>
#include <time.h>

int main(int argc, char** argv){

  struct timespec start, end;
  long diff;
    
  int num_pages = atoi(argv[1]);
  int page_size = getpagesize ();
  
  printf("Allocating %d pages of %d bytes \n", num_pages, page_size);

  char *addr;
  
  // @Add the start of Timer here
  clock_gettime(CLOCK_MONOTONIC, &start);

  // Option 1: @Add mmap below to allocate num_pages anonymous pages 

  // addr : NULL - OS chooses an appropriate address
  // len: allocate num_pages in length, we have to convert it into bytes - num_pages * page_size
  // PROT: Later we are writing and reading to memory so we should be able to do both
  // flags: anonymous - isnt backed by a file, private to the process
  // fd: since it is anonymous we choose -1 
  // offset: where the mapping should start, since anonoymous we can choose 0

  addr = (char*) mmap(NULL, num_pages * page_size, PROT_READ | PROT_WRITE, MAP_ANONYMOUS | MAP_PRIVATE, -1, 0);


  // Option 2: @Add mmap below to allocate num_pages anonymous pages but using Ausing "huge" pages
  // similar as the one before, but we have in flags MAP_HUGETLB to allocate the mapping using "huge" pages
  // system setting that needs to be done reserve pages
  // un-comment this!! 

  //addr = (char*) mmap(NULL, num_pages * page_size, PROT_READ | PROT_WRITE, MAP_ANONYMOUS | MAP_PRIVATE | MAP_HUGETLB, -1, 0);
  

  if (addr == MAP_FAILED) {
    perror("mmap");
    exit(1);
  }

  //the code below updates the pages
  char c = 'a';
  for(int i=0; i<num_pages; i++){
    addr[i*page_size] = c;
    c ++;
  }

  // @Add the end of Timer here
  clock_gettime(CLOCK_MONOTONIC, &end);
  
  // @Add printout of elapsed time in cycles
  diff = ((end.tv_sec - start.tv_sec)* (1000*1000*1000) + (end.tv_nsec- start.tv_nsec))/1000;
  printf("elapsed time: %lu \n", diff);
  
  for(int i=0; (i<num_pages && i<16); i++){
    printf("%c ", addr[i*page_size]);
  }
  printf("\n");
  
  munmap(addr, page_size*num_pages);
  
}
