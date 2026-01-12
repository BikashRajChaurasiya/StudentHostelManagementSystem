package model;

import java.util.List;
import java.util.ArrayList;

public class BubbleSort {
    
    // Bubble sort by Student ID
    public static void bubbleSortByStudentId(List<Student> students) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                // Compare student IDs (as strings, but they should be numeric)
                if (compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Bubble sort by Room Number
    public static void bubbleSortByRoomNumber(List<Student> students) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                // Compare room numbers
                if (compareRoomNumbers(s1.getRoomNumber(), s2.getRoomNumber()) > 0) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Bubble sort by Name
    public static void bubbleSortByName(List<Student> students) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                // Compare names alphabetically
                if (s1.getName().compareToIgnoreCase(s2.getName()) > 0) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Bubble sort by Contact Number
    public static void bubbleSortByContact(List<Student> students) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                // Compare contact numbers
                if (s1.getContact().compareTo(s2.getContact()) > 0) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Bubble sort by Address
    public static void bubbleSortByAddress(List<Student> students) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                // Compare addresses
                if (s1.getAddress().compareToIgnoreCase(s2.getAddress()) > 0) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Generic bubble sort for Rooms by Room ID
    public static void bubbleSortRoomsById(List<Room> rooms) {
        if (rooms == null || rooms.size() <= 1) {
            return;
        }
        
        int n = rooms.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Room r1 = rooms.get(j);
                Room r2 = rooms.get(j + 1);
                
                // Compare room IDs
                if (compareRoomNumbers(r1.getRoomId(), r2.getRoomId()) > 0) {
                    // Swap rooms
                    rooms.set(j, r2);
                    rooms.set(j + 1, r1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Generic bubble sort for Rooms by Room Charge
    public static void bubbleSortRoomsByCharge(List<Room> rooms) {
        if (rooms == null || rooms.size() <= 1) {
            return;
        }
        
        int n = rooms.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Room r1 = rooms.get(j);
                Room r2 = rooms.get(j + 1);
                
                // Compare room charges
                if (r1.getRoomCharge() > r2.getRoomCharge()) {
                    // Swap rooms
                    rooms.set(j, r2);
                    rooms.set(j + 1, r1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Generic bubble sort for FeeRecords by Amount
    public static void bubbleSortFeesByAmount(List<FeeRecord> fees) {
        if (fees == null || fees.size() <= 1) {
            return;
        }
        
        int n = fees.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                FeeRecord f1 = fees.get(j);
                FeeRecord f2 = fees.get(j + 1);
                
                // Compare amounts
                if (f1.getAmount() > f2.getAmount()) {
                    // Swap fees
                    fees.set(j, f2);
                    fees.set(j + 1, f1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Generic bubble sort for FeeRecords by Student ID
    public static void bubbleSortFeesByStudentId(List<FeeRecord> fees) {
        if (fees == null || fees.size() <= 1) {
            return;
        }
        
        int n = fees.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                FeeRecord f1 = fees.get(j);
                FeeRecord f2 = fees.get(j + 1);
                
                // Compare student IDs
                if (compareStudentIds(f1.getStudentId(), f2.getStudentId()) > 0) {
                    // Swap fees
                    fees.set(j, f2);
                    fees.set(j + 1, f1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Optimized bubble sort (with early exit)
    public static void optimizedBubbleSort(List<Student> students, String sortBy) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                boolean shouldSwap = false;
                
                switch (sortBy.toLowerCase()) {
                    case "id":
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0;
                        break;
                    case "name":
                        shouldSwap = s1.getName().compareToIgnoreCase(s2.getName()) > 0;
                        break;
                    case "room":
                        shouldSwap = compareRoomNumbers(s1.getRoomNumber(), s2.getRoomNumber()) > 0;
                        break;
                    case "contact":
                        shouldSwap = s1.getContact().compareTo(s2.getContact()) > 0;
                        break;
                    case "address":
                        shouldSwap = s1.getAddress().compareToIgnoreCase(s2.getAddress()) > 0;
                        break;
                    default:
                        // Default sort by ID
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0;
                }
                
                if (shouldSwap) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            // If no swapping occurred, array is sorted
            if (!swapped) {
                break;
            }
        }
    }
    
    // Reverse bubble sort (descending order)
    public static void bubbleSortDescending(List<Student> students, String sortBy) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                boolean shouldSwap = false;
                
                switch (sortBy.toLowerCase()) {
                    case "id":
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) < 0;
                        break;
                    case "name":
                        shouldSwap = s1.getName().compareToIgnoreCase(s2.getName()) < 0;
                        break;
                    case "room":
                        shouldSwap = compareRoomNumbers(s1.getRoomNumber(), s2.getRoomNumber()) < 0;
                        break;
                    default:
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) < 0;
                }
                
                if (shouldSwap) {
                    // Swap students
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            if (!swapped) {
                break;
            }
        }
    }
    
    // Two-way bubble sort (Cocktail Shaker Sort)
    public static void cocktailShakerSort(List<Student> students, String sortBy) {
        if (students == null || students.size() <= 1) {
            return;
        }
        
        boolean swapped = true;
        int start = 0;
        int end = students.size() - 1;
        
        while (swapped) {
            swapped = false;
            
            // Forward pass
            for (int i = start; i < end; i++) {
                Student s1 = students.get(i);
                Student s2 = students.get(i + 1);
                
                if (compareStudents(s1, s2, sortBy) > 0) {
                    students.set(i, s2);
                    students.set(i + 1, s1);
                    swapped = true;
                }
            }
            
            if (!swapped) {
                break;
            }
            
            swapped = false;
            end--;
            
            // Backward pass
            for (int i = end - 1; i >= start; i--) {
                Student s1 = students.get(i);
                Student s2 = students.get(i + 1);
                
                if (compareStudents(s1, s2, sortBy) > 0) {
                    students.set(i, s2);
                    students.set(i + 1, s1);
                    swapped = true;
                }
            }
            
            start++;
        }
    }
    
    // Helper method to compare students based on sort criteria
    private static int compareStudents(Student s1, Student s2, String sortBy) {
        switch (sortBy.toLowerCase()) {
            case "id":
                return compareStudentIds(s1.getStudentId(), s2.getStudentId());
            case "name":
                return s1.getName().compareToIgnoreCase(s2.getName());
            case "room":
                return compareRoomNumbers(s1.getRoomNumber(), s2.getRoomNumber());
            case "contact":
                return s1.getContact().compareTo(s2.getContact());
            case "address":
                return s1.getAddress().compareToIgnoreCase(s2.getAddress());
            default:
                return compareStudentIds(s1.getStudentId(), s2.getStudentId());
        }
    }
    
    // Helper method to compare student IDs (handles both numeric and alphanumeric)
    private static int compareStudentIds(String id1, String id2) {
        if (id1 == null && id2 == null) return 0;
        if (id1 == null) return -1;
        if (id2 == null) return 1;
        
        try {
            // Try numeric comparison first
            int num1 = Integer.parseInt(id1.trim());
            int num2 = Integer.parseInt(id2.trim());
            return Integer.compare(num1, num2);
        } catch (NumberFormatException e) {
            // Fall back to string comparison
            return id1.trim().compareTo(id2.trim());
        }
    }
    
    // Helper method to compare room numbers
    private static int compareRoomNumbers(String room1, String room2) {
        if (room1 == null && room2 == null) return 0;
        if (room1 == null) return -1;
        if (room2 == null) return 1;
        
        try {
            // Try numeric comparison first
            int num1 = Integer.parseInt(room1.trim());
            int num2 = Integer.parseInt(room2.trim());
            return Integer.compare(num1, num2);
        } catch (NumberFormatException e) {
            // Fall back to string comparison
            return room1.trim().compareTo(room2.trim());
        }
    }
    
    // Utility method to check if list is sorted
    public static boolean isSorted(List<Student> students, String sortBy) {
        if (students == null || students.size() <= 1) {
            return true;
        }
        
        for (int i = 0; i < students.size() - 1; i++) {
            Student s1 = students.get(i);
            Student s2 = students.get(i + 1);
            
            if (compareStudents(s1, s2, sortBy) > 0) {
                return false;
            }
        }
        return true;
    }
    
    // Method to sort and return a new list (preserves original)
    public static List<Student> getSortedList(List<Student> original, String sortBy) {
        if (original == null) {
            return new java.util.ArrayList<>();
        }
        
        // Create a copy of the original list
        List<Student> sorted = new java.util.ArrayList<>(original);
        
        // Sort the copy
        switch (sortBy.toLowerCase()) {
            case "id":
                bubbleSortByStudentId(sorted);
                break;
            case "name":
                bubbleSortByName(sorted);
                break;
            case "room":
                bubbleSortByRoomNumber(sorted);
                break;
            case "contact":
                bubbleSortByContact(sorted);
                break;
            case "address":
                bubbleSortByAddress(sorted);
                break;
            default:
                bubbleSortByStudentId(sorted);
        }
        
        return sorted;
    }
    
    // Method to sort with comparator
    public static void bubbleSortWithComparator(List<Student> students, 
                                                java.util.Comparator<Student> comparator) {
        if (students == null || students.size() <= 1 || comparator == null) {
            return;
        }
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                
                if (comparator.compare(s1, s2) > 0) {
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    swapped = true;
                }
            }
            
            if (!swapped) {
                break;
            }
        }
    }
    
    // Performance metrics
    public static class SortMetrics {
        private int comparisons;
        private int swaps;
        private long timeTaken;
        
        public SortMetrics() {
            this.comparisons = 0;
            this.swaps = 0;
            this.timeTaken = 0;
        }
        
        public int getComparisons() { return comparisons; }
        public int getSwaps() { return swaps; }
        public long getTimeTaken() { return timeTaken; }
        
        public void reset() {
            comparisons = 0;
            swaps = 0;
            timeTaken = 0;
        }
        
        @Override
        public String toString() {
            return String.format("Comparisons: %d, Swaps: %d, Time: %d ms", 
                                comparisons, swaps, timeTaken);
        }
    }
    
    // Bubble sort with performance tracking
    public static SortMetrics bubbleSortWithMetrics(List<Student> students, String sortBy) {
        SortMetrics metrics = new SortMetrics();
        
        if (students == null || students.size() <= 1) {
            return metrics;
        }
        
        long startTime = System.currentTimeMillis();
        
        int n = students.size();
        boolean swapped;
        
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                metrics.comparisons++;
                
                Student s1 = students.get(j);
                Student s2 = students.get(j + 1);
                boolean shouldSwap = false;
                
                switch (sortBy.toLowerCase()) {
                    case "id":
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0;
                        break;
                    case "name":
                        shouldSwap = s1.getName().compareToIgnoreCase(s2.getName()) > 0;
                        break;
                    case "room":
                        shouldSwap = compareRoomNumbers(s1.getRoomNumber(), s2.getRoomNumber()) > 0;
                        break;
                    default:
                        shouldSwap = compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0;
                }
                
                if (shouldSwap) {
                    students.set(j, s2);
                    students.set(j + 1, s1);
                    metrics.swaps++;
                    swapped = true;
                }
            }
            
            if (!swapped) {
                break;
            }
        }
        
        metrics.timeTaken = System.currentTimeMillis() - startTime;
        return metrics;
    }
    
    // Main method for testing
    public static void main(String[] args) {
        // Test the bubble sort implementation
        System.out.println("Testing BubbleSort implementation...");
        
        // Create test students
        java.util.List<Student> students = new java.util.ArrayList<>();
        students.add(new Student("1003", "John Doe", "9876543210", "Kathmandu", "103"));
        students.add(new Student("1001", "Alice Smith", "9812345678", "Pokhara", "101"));
        students.add(new Student("1002", "Bob Johnson", "9823456789", "Chitwan", "102"));
        students.add(new Student("1005", "Eve Williams", "9834567890", "Biratnagar", "105"));
        students.add(new Student("1004", "Charlie Brown", "9845678901", "Dharan", "104"));
        
        System.out.println("\nOriginal list:");
        for (Student s : students) {
            System.out.println(s.getStudentId() + " - " + s.getName() + " - Room: " + s.getRoomNumber());
        }
        
        // Sort by Student ID
        List<Student> sortedById = getSortedList(students, "id");
        System.out.println("\nSorted by Student ID:");
        for (Student s : sortedById) {
            System.out.println(s.getStudentId() + " - " + s.getName());
        }
        
        // Sort by Name
        bubbleSortByName(students);
        System.out.println("\nSorted by Name:");
        for (Student s : students) {
            System.out.println(s.getName() + " - ID: " + s.getStudentId());
        }
        
        // Sort by Room Number
        bubbleSortByRoomNumber(students);
        System.out.println("\nSorted by Room Number:");
        for (Student s : students) {
            System.out.println("Room: " + s.getRoomNumber() + " - " + s.getName());
        }
        
        // Test performance metrics
        SortMetrics metrics = bubbleSortWithMetrics(students, "id");
        System.out.println("\nPerformance Metrics:");
        System.out.println(metrics);
        
        System.out.println("\nTesting completed successfully!");
    }
}