CC = gcc
CFLAGS = -Wall -O0 -g -pthread
TARGETS = allocator hw2_mmap_faults hw2_page_reclamation

all: $(TARGETS)

run: all
	/usr/bin/time --verbose ./allocator 1024
	/usr/bin/time --verbose ./hw2_mmap_faults 4096
	/usr/bin/time --verbose ./hw2_mmap_faults 8192
	/usr/bin/time --verbose ./hw2_mmap_faults 16384
	./hw2_page_reclamation 64 20
	./hw2_page_reclamation 64 200
	./hw2_page_reclamation 64 2000

clean:
	rm -f $(TARGETS)
