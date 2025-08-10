#include <stdio.h>
#include <mpi.h>

int main(int argc, char *argv[]) {
    int rank, size;
    int parcel = 1;
    
    MPI_Init(&argc, &argv);
    MPI_Comm_rank(MPI_COMM_WORLD, &rank);
    MPI_Comm_size(MPI_COMM_WORLD, &size);
    
    if (size < 3) {
        if (rank == 0) {
            printf("This program must be run with 3 or more processes.\n");
        }
        MPI_Finalize();
        return 1;
    }
    
    int next_rank = (rank + 1) % size;
    int prev_rank = (rank - 1 + size) % size;
    
    if (rank == 0) {
        MPI_Send(&parcel, 1, MPI_INT, next_rank, 0, MPI_COMM_WORLD);
        printf("Process 0 sent parcel: %d\n", parcel);
        MPI_Recv(&parcel, 1, MPI_INT, size - 1, 0, MPI_COMM_WORLD, MPI_STATUS_IGNORE);
        printf("Process 0 received parcel: %d\n", parcel);
    } else {
        MPI_Recv(&parcel, 1, MPI_INT, prev_rank, 0, MPI_COMM_WORLD, MPI_STATUS_IGNORE);
        printf("Process %d received parcel: %d\n", rank, parcel);
        parcel++;
        MPI_Send(&parcel, 1, MPI_INT, next_rank, 0, MPI_COMM_WORLD);
        printf("Process %d sent parcel: %d\n", rank, parcel);
    }
    
    MPI_Finalize();
    return 0;
}
