CC = gcc
CFLAGS = -Wall -O0 -g -pthread
TARGETS = hw4_io_perf-1 memory_mapped_file memory_mapped_file_modified

all: $(TARGETS)

run: all
	./hw4_io_perf-1 16000000 1
	./hw4_io_perf-1 16000000 2
	./hw4_io_perf-1 16000000 4
	./hw4_io_perf-1 160000000 2
	truncate -s 1M file_to_map.txt
	./memory_mapped_file
	./memory_mapped_file_modified
	
clean:
	rm -f $(TARGETS) path file_to_map.txt