// QUESTION 1

// gcc hw1-question1.c -o testfork
// ./testfork | wc -l

#include <stdio.h>
#include <unistd.h>

#define N 3
int main () {
    for (int i=0; i<N; i++) {
        fork();
        fork();
    }
    printf("PID: %d\n", getpid());
    return 0;
}