package sort;

public class ShellSort {
    private static long comparisons;
    private static long swaps; // Counts data moves

    public static void resetStats() {
        comparisons = 0;
        swaps = 0;
    }

    public static long getComparisons() {
        return comparisons;
    }

    public static long getSwaps() {
        return swaps;
    }

      public static void sort(int[] arr) {
        int n = arr.length;

        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i += 1) {
                int temp = arr[i];
                int j;
                
                // Using a hack to count comparisons without changing loop structure
                for (j = i; j >= gap && (comparisons++ > -1) && arr[j - gap] > temp; j -= gap) {
                    arr[j] = arr[j - gap];
                    swaps++; // Count each shift
                }

                arr[j] = temp;
                swaps++; // Count the final placement
            }
        }
    }
}