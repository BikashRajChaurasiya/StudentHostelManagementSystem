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
    
    // Helper method to compare student IDs (handles both numeric and alphanumeric)
    private static int compareStudentIds(String id1, String id2) {
        try {
            // Try numeric comparison first
            int num1 = Integer.parseInt(id1);
            int num2 = Integer.parseInt(id2);
            return Integer.compare(num1, num2);
        } catch (NumberFormatException e) {
            // Fall back to string comparison
            return id1.compareTo(id2);
        }
    }
    
    // Helper method to compare room numbers
    private static int compareRoomNumbers(String room1, String room2) {
        try {
            // Try numeric comparison first
            int num1 = Integer.parseInt(room1);
            int num2 = Integer.parseInt(room2);
            return Integer.compare(num1, num2);
        } catch (NumberFormatException e) {
            // Fall back to string comparison
            return room1.compareTo(room2);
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
}