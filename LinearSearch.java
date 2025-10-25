package search;

public class LinearSearch {
    private static long comparisons;

    public static void resetStats() {
        comparisons = 0;
    }

    public static long getComparisons() {
        return comparisons;
    }


    public static long getSwaps() {
        return 0;
    }

    public static int search(int[] arr, int key) {
        for (int i = 0; i < arr.length; i++) {
            comparisons++; // Count each element check
            if (arr[i] == key) {
                return i;
            }
        }
        return -1;
    }
}