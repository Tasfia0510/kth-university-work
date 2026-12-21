#include <pthread.h> 
#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>

#include <sys/mman.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <string.h>
#include <sys/wait.h>

int
main (int arc, char *arg[])
{
    char *mmaped_ptr;
    int fd;
    struct stat sb;

    // pipes
    int to_parent[2];
    int to_child[2];
    char sign = 'x';
    pipe(to_parent);
    pipe(to_child);

    // need to open the file first
    fd = open("file_to_map.txt", O_RDWR);
    if (fd == -1) {
        perror("open");
        exit(EXIT_FAILURE);
    }

    if (fstat(fd, &sb) == -1) {
        perror("fstat");
        exit(EXIT_FAILURE);
    }

    pid_t pid = fork();

    // both child and parent create a shared mapping
    mmaped_ptr = mmap(NULL, sb.st_size, PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0);

    if (mmaped_ptr == MAP_FAILED) {
        perror("mmap");
        exit(EXIT_FAILURE);
    }

    if (pid == 0) {
        printf("Child process (pid=%d); mmap address: %p\n", getpid(), mmaped_ptr);
        memcpy(&mmaped_ptr[0], "01234", 5);
        msync(mmaped_ptr, sb.st_size, MS_SYNC);

        write(to_parent[1], &sign, 1);
        read(to_child[1], &sign, 1);

        printf("Child process (pid=%d); read from mmaped_ptr [4096]: %.5s\n", getpid(), &mmaped_ptr[4096]);
    } else {
        printf("Parent process (pid=%d); mmap address: %p\n", getpid(), mmaped_ptr);
        memcpy(&mmaped_ptr[4096], "56789", 5);
        msync(mmaped_ptr, sb.st_size, MS_SYNC);

        write(to_child[1], &sign, 1);
        read(to_parent[1], &sign, 1);

        printf("Parent process (pid=%d); read from mmaped_ptr [0]: %.5s\n", getpid(), &mmaped_ptr[0]);

        wait(NULL);
    }

    exit(EXIT_SUCCESS);

}