package model;

import java.util.List;

public class BubbleSort {
    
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
                
                if (compareStudentIds(s1.getStudentId(), s2.getStudentId()) > 0) {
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
                
                if (s1.getRoomNumber().compareTo(s2.getRoomNumber()) > 0) {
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
    
    private static int compareStudentIds(String id1, String id2) {
        try {
            int num1 = Integer.parseInt(id1);
            int num2 = Integer.parseInt(id2);
            return Integer.compare(num1, num2);
        } catch (NumberFormatException e) {
            return id1.compareTo(id2);
        }
    }
}