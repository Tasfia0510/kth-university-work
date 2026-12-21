#include <stdio.h>
#include <stdlib.h>
#include <unistd.h> // Krävs för getpagesize()
#include <string.h> // Krävs för memset

int main(int argc, char *argv[]) {
    // Kontrollera att användaren har skickat med ett argument (N)
    if (argc != 2) {
        fprintf(stderr, "Usage: %s <number_of_pages>\n", argv[0]);
        return 1;
    }

    // Konverterar argumentet till ett heltal
    int N = atoi(argv[1]);
    if (N <= 0) {
        fprintf(stderr, "Error: Number of pages must be a positive integer.\n");
        return 1;
    }

    // Hämtar systemets sidstorlek
    int page_size = getpagesize();

    // Beräknar den totala minnesmängden som ska allokeras
    size_t total_memory_size = (size_t)N * page_size;

    // Allokerar minnet
    void *memory = malloc(total_memory_size);
    
    if (memory == NULL) {
        fprintf(stderr, "Error: Memory allocation failed.\n");
        return 1;
    }

    // Initierar minnet, dvs fyller hela blocket med nollor
    memset(memory, 0, total_memory_size);

    // Skriver ut resultatet för att bekräfta att det fungerade
    printf("Successfully allocated %d pages.\n", N);
    printf("System page size: %d bytes.\n", page_size);
    printf("Total memory allocated: %zu bytes.\n", total_memory_size);

    // Frigör minnet innan programmet avslutas
    free(memory);

    return 0;
}
