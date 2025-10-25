package sort;

public class InsertionSort {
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
        for (int i = 1; i < n; ++i) {
            int key = arr[i];
            int j = i - 1;

            // Using a hack to count comparisons without changing loop structure
            // This counts every evaluation of the arr[j] > key condition
            while (j >= 0 && (comparisons++ > -1) && arr[j] > key) {
                arr[j + 1] = arr[j];
                swaps++; // Count each shift as a "swap" or move
                j = j - 1;
            }
            arr[j + 1] = key;
            swaps++; // Count the final placement of the key
        }
    }
}