// QUESTION 2

// gcc hw1-question2.c -o q2
// ./q2 &
// ps aux | grep q2 | grep -v grep

#include <stdio.h>
#include <unistd.h>

int main () {
    int pid = fork();
    if(pid == 0)
        printf("I'm the child %d\n", getpid());
    else {
        printf("My child is called %d\n", pid);
        sleep(10);
    }

    printf("PID%d says goodbye\n", getpid());
    return 0;
}   