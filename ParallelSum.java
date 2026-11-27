import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ParallelSum {

    public static long sumSequential(long N) {
        long sum = 0;
        for (long value = 1; value <= N; value++) {
            sum += value;
        }
        return sum;
    }

    public static long sumParallel(long N, int threadCount) throws InterruptedException {
        List<SumWorker> workers = new ArrayList<>();
        long baseSize = N / threadCount;
        long remainder = N % threadCount;
        long nextStart = 1;

        for (int i = 0; i < threadCount; i++) {
            long size = baseSize + (i < remainder ? 1 : 0);
            long rangeEnd = nextStart + size - 1;
            SumWorker worker = new SumWorker(nextStart, rangeEnd);
            workers.add(worker);
            worker.start();
            nextStart = rangeEnd + 1;
        }

        long total = 0;
        int number = 1;
        for (SumWorker worker : workers) {
            worker.join();
            System.out.println("Thread " + number + " [" + worker.getStart() + " to " + worker.getEnd()
                    + "] Partial Sum: " + worker.getPartialSum());
            total += worker.getPartialSum();
            number++;
        }
        return total;
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner input = new Scanner(System.in);

        System.out.print("Enter the value of N: ");
        long n = input.nextLong();
        System.out.print("Enter the number of threads: ");
        int threads = input.nextInt();

        if (threads < 1) {
            threads = 1;
        }

        System.out.println();
        System.out.println("--- Sequential Computation ---");
        long sequentialTotal = sumSequential(n);
        System.out.println("Sequential Total: " + sequentialTotal);

        System.out.println();
        System.out.println("--- Parallel Computation (" + threads + " threads) ---");
        long parallelTotal = sumParallel(n, threads);
        System.out.println("Parallel Total: " + parallelTotal);

        System.out.println();
        String result = (sequentialTotal == parallelTotal) ? "Both totals are equal (match)" : "Totals do not match";
        System.out.println("Verification: " + result);

        input.close();
    }
}

class SumWorker extends Thread {
    private final long start;
    private final long end;
    private long partialSum;

    SumWorker(long start, long end) {
        this.start = start;
        this.end = end;
        this.partialSum = 0;
    }

    @Override
    public void run() {
        for (long value = start; value <= end; value++) {
            partialSum += value;
        }
    }

    long getStart() {
        return start;
    }

    long getEnd() {
        return end;
    }

    long getPartialSum() {
        return partialSum;
    }
}
