package sort;

public class BubbleSort {
    private static long comparisons;
    private static long swaps;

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
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                comparisons++; // Increment for each comparison
                if (arr[j] > arr[j + 1]) {
                    swap(arr, j, j + 1);
                }
            }
        }
    }
    
    private static void swap(int[] arr, int i, int j) {
        swaps++; // Increment for each swap operation
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}