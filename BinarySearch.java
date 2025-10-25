package search;

public class BinarySearch {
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
        int low = 0;
        int high = arr.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            
            comparisons++; // Count the equality check
            if (arr[mid] == key) {
                return mid;
            } 
            
            comparisons++; // Count the less-than check
            if (arr[mid] < key) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}