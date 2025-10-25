import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import search.BinarySearch;
import search.LinearSearch;
import sort.BubbleSort;
import sort.HeapSort;
import sort.InsertionSort;
import sort.MergeSort;
import sort.QuickSort;
import sort.SelectionSort;
import sort.ShellSort;

public class Main {

    private static List<Integer> inputSizes = new ArrayList<>();
    private static int testRuns = 1; // Number of times to run tests for averaging
    private static final Random RANDOM = new Random();
    private static final String LOG_FILE = "algorithm_test_log.txt";
    private static final int SEARCH_TEST_REPETITIONS = 100_000;
    private static final DateTimeFormatter LOG_DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //to hold the results of a single algorithm run.
    static class AlgorithmStats {
        final double executionTimeMs;
        final double comparisons;
        final double swaps;

        AlgorithmStats(double executionTimeMs, double comparisons, double swaps) {
            this.executionTimeMs = executionTimeMs;
            this.comparisons = comparisons;
            this.swaps = swaps;
        }
    }

    //to hold accumulated results before averaging.
    static class AccumulatedStats {
        double totalTimeMs = 0;
        double totalComparisons = 0;
        double totalSwaps = 0;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- Algorithm Complexity Tester ---");

        boolean running = true;
        while (running) {
            System.out.println("\nSelect an Option:");
            System.out.println("1. Set Test Parameters (Sizes and Runs)");
            System.out.println("2. Run Full Test");
            System.out.println("3. Run Single Test");
            System.out.println("4. Show Previous Results Log");
            System.out.println("0. Exit");
            System.out.print("Enter choice (0-4): ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        setTestParameters(scanner);
                        break;
                    case 2:
                        runFullTest();
                        break;
                    case 3:
                        runSingleAlgorithmTest(scanner);
                        break;
                    case 4:
                        showLog();
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting application. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number between 0 and 4.");
                }
            } catch (Exception e) {
                System.err.println("Invalid input. Please enter a valid number.");
                scanner.nextLine(); // Clear bad input
            }
        }
        scanner.close();
    }

    // --- Main Testing Logic ---

    private static void setTestParameters(Scanner scanner) {
        System.out.println("\n--- Set Test Parameters ---");
        // 1. Get Input Sizes
        getInputSizes(scanner);

        // 2. Get Number of Test Runs
        while (true) {
            System.out.print("Enter how many times to run the test (for averaging): ");
            try {
                int runs = scanner.nextInt();
                if (runs <= 0) {
                    System.out.println("Please enter a positive number (at least 1).");
                    continue;
                }
                testRuns = runs;
                System.out.printf("Tests will be averaged over %,d run(s).\n", testRuns);
                break;
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            }
        }
    }

    private static int[] generateRandomArray(int size) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = RANDOM.nextInt(size * 10);
        }
        return arr;
    }

    private static void getInputSizes(Scanner scanner) {
        inputSizes.clear();
        System.out.println("\nEnter the sizes for testing");
        System.out.println("Enter a positive number for the array size");
        System.out.println("Enter 0 when you're done entering sizes");
        
        while (true) {
            System.out.print("Enter size (or 0 to finish): ");
            try {
                int size = scanner.nextInt();
                if (size < 0) {
                    System.out.println("Please enter a positive number.");
                    continue;
                }
                if (size == 0) {
                    if (inputSizes.isEmpty()) {
                        System.out.println("Please enter at least one size.");
                        continue;
                    }
                    break;
                }
                inputSizes.add(size);
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // Clear invalid input
            }
        }
        Collections.sort(inputSizes); // Sort sizes for better readability
        System.out.println("Sizes to be tested: " + inputSizes);
    }

    private static void runFullTest() {
        if (inputSizes.isEmpty()) {
            System.out.println("\nPlease set test parameters (Option 1) before running a test.");
            return;
        }

        System.out.printf("\n--- Running Full Test (Averaging %,d Runs) ---\n", testRuns);
        
        // **BAGONG List para i-store ang bawat run**
        List<Map<Integer, Map<String, AlgorithmStats>>> allRunResults = new ArrayList<>();
        
        for (int run = 1; run <= testRuns; run++) {
            System.out.printf("...Starting Run %d of %d\n", run, testRuns);
            
            // Gumawa ng map para sa *buong* run na ito
            Map<Integer, Map<String, AlgorithmStats>> currentRunMap = new LinkedHashMap<>();
            double keyPercentage = RANDOM.nextDouble();

            for (int size : inputSizes) {
                // This map holds the results for just this single run and size
                Map<String, AlgorithmStats> resultsForThisSize = new LinkedHashMap<>();
                int[] originalArray = generateRandomArray(size);

                // Pre-sort a copy for searching algorithms
                int[] sortedArray = Arrays.copyOf(originalArray, size);
                QuickSort.sort(sortedArray); // Using QuickSort as a fast utility sort

                int keyIndex = (int) (size * keyPercentage);
                if (keyIndex >= size) keyIndex = size - 1;
                if (keyIndex < 0) keyIndex = 0;

                testSearchingAlgorithms(originalArray, sortedArray, keyIndex, resultsForThisSize);
                testSortingAlgorithms(originalArray, resultsForThisSize);

                // **BAGONG LOGIC: Ilagay ang resulta ng size na ito sa map ng run**
                currentRunMap.put(size, resultsForThisSize);
            }
            
            // **BAGONG LOGIC: Ilagay ang resulta ng run na ito sa listahan ng lahat ng runs**
            allRunResults.add(currentRunMap);
        }
        System.out.println("...All runs complete. Calculating averages...");

        // --- **BAGONG LOGIC: I-print ang bawat individual run** ---
        if (testRuns > 1) {
            System.out.println("\n\n--- INDIVIDUAL RUN RESULTS ---");
            for (int i = 0; i < allRunResults.size(); i++) {
                String runTitle = String.format("RESULTS FOR RUN %d of %d", i + 1, testRuns);
                displayResults(allRunResults.get(i), runTitle);
                System.out.println("\n======================================================================\n");
            }
        }

        // --- Calculate Averages ---
        Map<Integer, Map<String, AlgorithmStats>> finalAveragedResults = calculateAveragesFromAllRuns(allRunResults);

        LocalDateTime logTime = LocalDateTime.now();
        String logTitle = String.format("Full Test (Averaged over %,d Runs)", testRuns);
        String logEntry = formatResultsForLog(finalAveragedResults, logTitle, logTime);
        
        String displayTitle = String.format("FINAL AVERAGED RESULTS (%,d Runs)", testRuns);
        displayResults(finalAveragedResults, displayTitle);
        saveToLog(logEntry);
    }

    private static void runSingleAlgorithmTest(Scanner scanner) {
        if (inputSizes.isEmpty()) {
            System.out.println("\nPlease set test parameters (Option 1) before running a test.");
            return;
        }

        boolean testingSingle = true;
        while (testingSingle) {
            System.out.println("\n--- Select Single Algorithm to Test ---");
            // [Menu options snipped for brevity]
            System.out.println("1. Linear Search");
            System.out.println("2. Binary Search");
            System.out.println("3. Quick Sort");
            System.out.println("4. Merge Sort");
            System.out.println("5. Heap Sort");
            System.out.println("6. Bubble Sort");
            System.out.println("7. Insertion Sort");
            System.out.println("8. Selection Sort");
            System.out.println("9. Shell Sort");
            System.out.println("0. Return to Main Menu");

            System.out.print("Choose an algorithm (0-9): ");

            try {
                int algoChoice = scanner.nextInt();
                scanner.nextLine();

                if (algoChoice == 0) {
                    testingSingle = false;
                    System.out.println("Returning to main menu...");
                    continue;
                }

                String selectedAlgo = getAlgoNameFromChoice(algoChoice);

                if (selectedAlgo == null) {
                    System.out.println("Invalid selection. Please enter a number between 0 and 9.");
                    continue;
                }
                
                String shortAlgoName = selectedAlgo.replace(" Sort", "").replace(" Search", "");
                System.out.printf("\nTesting: %s (Averaging %,d Runs)\n", selectedAlgo, testRuns);
                
                // **BAGONG List para i-store ang bawat run**
                List<Map<Integer, Map<String, AlgorithmStats>>> allRunResults = new ArrayList<>();
                
                double keyPercentage = RANDOM.nextDouble();
                if (selectedAlgo.contains("Search")) {
                    System.out.printf("...Using random key index percentage: %.2f%%\n", keyPercentage * 100);
                }

                for (int run = 1; run <= testRuns; run++) {
                    System.out.printf("...Starting Run %d of %d\n", run, testRuns);
                    Map<Integer, Map<String, AlgorithmStats>> currentRunMap = new LinkedHashMap<>();

                    for (int size : inputSizes) {
                        Map<String, AlgorithmStats> resultsForThisSize = new LinkedHashMap<>();
                        int[] originalArray = generateRandomArray(size);

                        if (selectedAlgo.contains("Search")) {
                            // [Search logic snipped for brevity]
                            int[] arrayToSearch;
                            int key;
                            int keyIndex = (int) (size * keyPercentage);
                            if (keyIndex >= size) keyIndex = size - 1;
                            if (keyIndex < 0) keyIndex = 0;

                            if (selectedAlgo.equals("Binary Search")) {
                                int[] sortedArray = Arrays.copyOf(originalArray, size);
                                QuickSort.sort(sortedArray);
                                arrayToSearch = sortedArray;
                                key = arrayToSearch[keyIndex]; 
                            } else {
                                arrayToSearch = originalArray; 
                                key = arrayToSearch[keyIndex]; 
                            }
                            testSingleSearchingAlgorithm(selectedAlgo, arrayToSearch, key, resultsForThisSize);
                        } else {
                            testSingleSortingAlgorithm(selectedAlgo, originalArray, resultsForThisSize);
                        }
                        
                        // **BAGONG LOGIC: Ilagay ang resulta ng size na ito sa map ng run**
                        currentRunMap.put(size, resultsForThisSize);
                    }
                    // **BAGONG LOGIC: Ilagay ang resulta ng run na ito sa listahan ng lahat ng runs**
                    allRunResults.add(currentRunMap);
                }
                
                System.out.println("...All runs complete. Calculating averages...");

                // --- **BAGONG LOGIC: I-print ang bawat individual run** ---
                if (testRuns > 1) {
                    System.out.println("\n\n--- INDIVIDUAL RUN RESULTS ---");
                    for (int i = 0; i < allRunResults.size(); i++) {
                        String runTitle = String.format("RESULTS FOR RUN %d of %d", i + 1, testRuns);
                        displayResults(allRunResults.get(i), runTitle);
                        System.out.println("\n======================================================================\n");
                    }
                }

                // --- Calculate Averages ---
                Map<Integer, Map<String, AlgorithmStats>> finalAveragedResults = calculateAveragesFromAllRuns(allRunResults);
                
                LocalDateTime logTime = LocalDateTime.now();
                String logTitle = String.format("Single Test: %s (Averaged over %,d Runs)", selectedAlgo, testRuns);
                String logEntry = formatResultsForLog(finalAveragedResults, logTitle, logTime);
                
                String displayTitle = String.format("FINAL AVERAGED RESULTS: %s (%,d Runs)", selectedAlgo, testRuns);
                displayResults(finalAveragedResults, displayTitle);
                saveToLog(logEntry);

            } catch (Exception e) {
                System.err.println("Invalid input. Please enter a number (0-9).");
                e.printStackTrace();
                scanner.nextLine();
            }
        }
    }

    /**
     * **BAGONG HELPER METHOD**
     * Kinakalkula ang average mula sa listahan ng lahat ng individual runs.
     */
    private static Map<Integer, Map<String, AlgorithmStats>> calculateAveragesFromAllRuns(
            List<Map<Integer, Map<String, AlgorithmStats>>> allRunResults) {
        
        Map<Integer, Map<String, AccumulatedStats>> accumulatedResults = new LinkedHashMap<>();
        int testRuns = allRunResults.size();

        if (testRuns == 0) {
            return new LinkedHashMap<>(); // Return empty map if no results
        }

        // Ito ang lumang logic ng accumulation, nilipat lang dito
        for (Map<Integer, Map<String, AlgorithmStats>> runResult : allRunResults) {
            for (Map.Entry<Integer, Map<String, AlgorithmStats>> sizeEntry : runResult.entrySet()) {
                int size = sizeEntry.getKey();
                for (Map.Entry<String, AlgorithmStats> algoEntry : sizeEntry.getValue().entrySet()) {
                    String algoName = algoEntry.getKey();
                    AlgorithmStats runStats = algoEntry.getValue();

                    AccumulatedStats accStats = accumulatedResults
                        .computeIfAbsent(size, k -> new LinkedHashMap<>())
                        .computeIfAbsent(algoName, k -> new AccumulatedStats());
                    
                    accStats.totalTimeMs += runStats.executionTimeMs;
                    accStats.totalComparisons += runStats.comparisons;
                    accStats.totalSwaps += runStats.swaps;
                }
            }
        }

        // Tinatawag ang luma at gumaganang computeAverages method
        return computeAverages(accumulatedResults, testRuns);
    }
    
    /**
     * Helper method to convert accumulated stats into final averaged stats.
     * **WALANG BINAGO DITO**
     */
    private static Map<Integer, Map<String, AlgorithmStats>> computeAverages(
        Map<Integer, Map<String, AccumulatedStats>> accumulatedResults, int runs) {
        
        Map<Integer, Map<String, AlgorithmStats>> finalAveragedResults = new LinkedHashMap<>();
        
        for (Map.Entry<Integer, Map<String, AccumulatedStats>> sizeEntry : accumulatedResults.entrySet()) {
            int size = sizeEntry.getKey();
            Map<String, AccumulatedStats> algoStatsMap = sizeEntry.getValue();
            Map<String, AlgorithmStats> averagedStatsMap = new LinkedHashMap<>();

            for (Map.Entry<String, AccumulatedStats> algoEntry : algoStatsMap.entrySet()) {
                String algoName = algoEntry.getKey();
                AccumulatedStats accStats = algoEntry.getValue();

                // Calculate the average using double division
                double avgTime = accStats.totalTimeMs / runs;
                double avgComparisons = accStats.totalComparisons / runs; 
                double avgSwaps = accStats.totalSwaps / runs;       

                averagedStatsMap.put(algoName, new AlgorithmStats(avgTime, avgComparisons, avgSwaps));
            }
            finalAveragedResults.put(size, averagedStatsMap);
        }
        return finalAveragedResults;
    }

    
    private static String getAlgoNameFromChoice(int choice) {
        switch (choice) {
            case 1: return "Linear Search";
            case 2: return "Binary Search";
            case 3: return "Quick Sort";
            case 4: return "Merge Sort";
            case 5: return "Heap Sort";
            case 6: return "Bubble Sort";
            case 7: return "Insertion Sort";
            case 8: return "Selection Sort";
            case 9: return "Shell Sort";
            default: return null;
        }
    }
    
    private static void runSorting(int[] array, String algoName) {
        switch (algoName) {
            case "Quick Sort": QuickSort.sort(array); break;
            case "Merge Sort": MergeSort.sort(array); break;
            case "Heap Sort": HeapSort.sort(array); break;
            case "Bubble Sort": BubbleSort.sort(array); break;
            case "Insertion Sort": InsertionSort.sort(array); break;
            case "Selection Sort": SelectionSort.sort(array); break;
            case "Shell Sort": ShellSort.sort(array); break;
        }
    }

    private static void testSingleSortingAlgorithm(String algoName, int[] originalArray, Map<String, AlgorithmStats> results) {
        int[] arrayCopy = Arrays.copyOf(originalArray, originalArray.length);
        String shortAlgoName = algoName.replace(" Sort", "");

        resetStatsFor(algoName);
        long startTime = System.nanoTime();
        runSorting(arrayCopy, algoName);
        long endTime = System.nanoTime();

        double durationMs = (endTime - startTime) / 1_000_000.0;
        long[] stats = getAlgorithmStats(algoName);
        results.put(shortAlgoName, new AlgorithmStats(durationMs, (double)stats[0], (double)stats[1]));
    }

    private static void testSingleSearchingAlgorithm(String algoName, int[] array, int key, Map<String, AlgorithmStats> results) {
        String shortAlgoName = algoName.replace(" Search", "");

        resetStatsFor(algoName);
        long startTime = System.nanoTime();

        for (int i = 0; i < SEARCH_TEST_REPETITIONS; i++) {
             if (algoName.equals("Linear Search")) {
                 LinearSearch.search(array, key);
            } else if (algoName.equals("Binary Search")) {
                 BinarySearch.search(array, key);
            }
        }

        long endTime = System.nanoTime();
        
        double totalDurationMs = (endTime - startTime) / 1_000_000.0;
        long[] stats = getAlgorithmStats(algoName);
        
        double avgDurationMs = totalDurationMs / SEARCH_TEST_REPETITIONS;
        double avgComparisons = (double)stats[0] / SEARCH_TEST_REPETITIONS;
        
        results.put(shortAlgoName, new AlgorithmStats(avgDurationMs, avgComparisons, (double)stats[1]));
    }

    private static void testSortingAlgorithms(int[] originalArray, Map<String, AlgorithmStats> results) {
        String[] algorithms = {"Quick Sort", "Merge Sort", "Heap Sort", "Shell Sort", "Insertion Sort", "Selection Sort", "Bubble Sort"};
        for (String fullAlgoName : algorithms) {
            testSingleSortingAlgorithm(fullAlgoName, originalArray, results);
        }
    }

    private static void testSearchingAlgorithms(int[] originalArray, int[] sortedArray, int keyIndex, Map<String, AlgorithmStats> results) {
        int linearKey = originalArray[keyIndex];
        int binaryKey = sortedArray[keyIndex]; 
        testSingleSearchingAlgorithm("Linear Search", originalArray, linearKey, results);
        testSingleSearchingAlgorithm("Binary Search", sortedArray, binaryKey, results);
    }

    // --- Utility Methods for Stats ---
    
    private static void resetStatsFor(String algoName) {
        switch (algoName) {
            case "Linear Search": LinearSearch.resetStats(); break;
            case "Binary Search": BinarySearch.resetStats(); break;
            case "Quick Sort": QuickSort.resetStats(); break;
            case "Merge Sort": MergeSort.resetStats(); break;
            case "Heap Sort": HeapSort.resetStats(); break;
            case "Bubble Sort": BubbleSort.resetStats(); break;
            case "Insertion Sort": InsertionSort.resetStats(); break;
            case "Selection Sort": SelectionSort.resetStats(); break;
            case "Shell Sort": ShellSort.resetStats(); break;
        }
    }

    private static long[] getAlgorithmStats(String algoName) {
        long comparisons = 0;
        long swaps = 0;
        switch (algoName) {
            case "Linear Search":
                comparisons = LinearSearch.getComparisons();
                swaps = LinearSearch.getSwaps();
                break;
            case "Binary Search":
                comparisons = BinarySearch.getComparisons();
                swaps = BinarySearch.getSwaps();
                break;
            case "Quick Sort":
                comparisons = QuickSort.getComparisons();
                swaps = QuickSort.getSwaps();
                break;
            case "Merge Sort":
                comparisons = MergeSort.getComparisons();
                swaps = MergeSort.getSwaps();
                break;
            case "Heap Sort":
                comparisons = HeapSort.getComparisons();
                swaps = HeapSort.getSwaps();
                break;
            case "Bubble Sort":
                comparisons = BubbleSort.getComparisons();
                swaps = BubbleSort.getSwaps();
                break;
            case "Insertion Sort":
                comparisons = InsertionSort.getComparisons();
                swaps = InsertionSort.getSwaps();
                break;
            case "Selection Sort":
                comparisons = SelectionSort.getComparisons();
                swaps = SelectionSort.getSwaps();
                break;
            case "Shell Sort":
                comparisons = ShellSort.getComparisons();
                swaps = ShellSort.getSwaps();
                break;
        }
        return new long[]{comparisons, swaps};
    }
    
    // --- Logging and Display Logic ---

    private static String formatResultsForLog(Map<Integer, Map<String, AlgorithmStats>> results, String testType, LocalDateTime logTime) {
        StringBuilder log = new StringBuilder();
        String formattedTimestamp = logTime.format(LOG_DATE_FORMATTER);

        log.append("================================================================================\n");
        log.append(String.format("Test Type: %s\n", testType));
        log.append(String.format("Date: %s\n", formattedTimestamp));
        log.append("================================================================================\n");

        if (results.isEmpty()) return log.toString();

        Map<String, AlgorithmStats> firstResult = results.values().iterator().next();
        List<String> algoNames = new ArrayList<>(firstResult.keySet());
        
        for (String algoName : algoNames) {
            String fullAlgoName = algoName.contains("Linear") || algoName.contains("Binary") 
                                    ? algoName + " Search" 
                                    : algoName + " Sort";
            log.append(String.format("\n\n--- %s ---", fullAlgoName));

            // Define formats
            String formatHeaderStats = "%-12s";
            String formatTimeStats = "%15s"; // For Time(ms) header
            String formatValueTimeStats = "%15.4f"; 
            String formatStatsHeader = "%20s"; // For Comparisons/Swaps header
            String formatStatsValue = "%,20.2f"; 
            
            // Header
            log.append(String.format("\n" + formatHeaderStats + formatTimeStats + formatStatsHeader + formatStatsHeader + "\n", 
                                     "Input Size", "Avg Time(ms)", "Avg Comparisons", "Avg Swaps/Moves"));
            int lineLength = 12 + 16 + 21 + 21;
            log.append("-".repeat(lineLength)).append("\n");

            // Data rows
            for (Map.Entry<Integer, Map<String, AlgorithmStats>> entry : results.entrySet()) {
                int size = entry.getKey();
                AlgorithmStats stats = entry.getValue().get(algoName);
                
                log.append(String.format(formatHeaderStats + formatValueTimeStats + formatStatsValue + formatStatsValue + "\n", 
                                   String.format("%,d", size), 
                                   stats.executionTimeMs, 
                                   stats.comparisons,     
                                   stats.swaps));           
            }
            log.append("-".repeat(lineLength));
        }
        
        log.append("\n\n\n"); 
        return log.toString();
    }
    
    private static void displayResults(Map<Integer, Map<String, AlgorithmStats>> results, String title) {
        System.out.println("\n\n--- " + title + " ---");
        if (results.isEmpty()) {
            System.out.println("No results to display.");
            return;
        }

        displayStatisticsTables(results);
    }
    
    private static void displayStatisticsTables(Map<Integer, Map<String, AlgorithmStats>> results) {
        Map<String, AlgorithmStats> firstResult = results.values().iterator().next();
        List<String> algoNames = new ArrayList<>(firstResult.keySet());

        for (String algoName : algoNames) {
            String fullAlgoName = algoName.contains("Linear") || algoName.contains("Binary") 
                                    ? algoName + " Search" 
                                    : algoName + " Sort";
            System.out.println("\n--- " + fullAlgoName + " ---");

            // Define formats
            String formatHeader = "%-12s";
            String formatTime = "%15.4f"; 
            String formatStats = "%,20.2f"; 
            
            // Header
            System.out.printf(formatHeader + "%15s %20s %20s\n", "Input Size", "Avg Time(ms)", "Avg Comparisons", "Avg Swaps/Moves");
            int lineLength = 12 + 16 + 21 + 21;
            System.out.println("-".repeat(lineLength));

            // Data rows
            for (Map.Entry<Integer, Map<String, AlgorithmStats>> entry : results.entrySet()) {
                int size = entry.getKey();
                AlgorithmStats stats = entry.getValue().get(algoName);
                
                System.out.printf(formatHeader + formatTime + formatStats + formatStats + "\n", 
                                  String.format("%,d", size), 
                                  stats.executionTimeMs, 
                                  stats.comparisons,     
                                  stats.swaps);          
            }
            System.out.println("-".repeat(lineLength));
        }
    }


    private static void saveToLog(String content) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(content);
            System.out.println("\nSuccessfully saved results to " + LOG_FILE);
        } catch (IOException e) {
            System.err.println("An error occurred while writing to the log file: " + e.getMessage());
        }
        
    }

    private static void showLog() {
        System.out.println("\n--- Contents of " + LOG_FILE + " ---");
        try {
            String logContent = Files.readString(Paths.get(LOG_FILE));
            if (logContent.trim().isEmpty()) {
                System.out.println("[Log file is currently empty.]");
            } else {
                System.out.println(logContent);
            }
        } catch (IOException e) {
            System.err.println("[Log file not found or could not be read. Please run a test first.]");
        }
    }
}