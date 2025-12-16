import java.io.*;
import java.util.*;

public class CSVLoader {
    
    public static Map<String, String> loadAnswers(String filePath) throws IOException {
        Map<String, String> answers = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); 
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    answers.put(parts[0].trim(), parts[1].trim());
                }
            }
        }
        return answers;
    }
    
    public static List<MCQ> loadQuestions(String filePath, Map<String, String> answers) throws IOException {
        List<MCQ> questions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); 
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",", 3);
                    if (parts.length >= 3) {
                        String qid = parts[0].trim();
                        int marks = Integer.parseInt(parts[1].trim());
                        int penalty = Integer.parseInt(parts[2].trim());
                        String correctAns = answers.get(qid);
                        if (correctAns != null) {
                            questions.add(new MCQ(qid, marks, penalty, correctAns));
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Invalid numeric data in questions file at line: " + line);
                  
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.err.println("Malformed line in questions file: " + line);
               
                }
            }
        }
        return questions;
    }
    
    public static List<Student> loadResponses(String filePath) throws IOException {
        List<Student> students = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); 
            String line;
            int lineNumber = 2; 
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(",", 3);
                    if (parts.length >= 3) {
                        String studentId = parts[0].trim();
                        String qid = parts[1].trim();
                        String response = parts[2].trim();
                        
                     
                        if (studentId.isEmpty() || !studentId.matches("^[A-Za-z0-9_-]+$")) {
                            System.err.println("Invalid student ID format at line " + lineNumber + ": " + studentId);
                            lineNumber++;
                            continue;
                        }
                        
                 
                        if (qid.isEmpty() || !qid.matches("^[A-Za-z0-9_-]+$")) {
                            System.err.println("Invalid question ID format at line " + lineNumber + ": " + qid);
                            lineNumber++;
                            continue;
                        }
                        
                     
                        if (response.isEmpty() || response.length() > 10) {
                            System.err.println("Invalid response format at line " + lineNumber + ": " + response);
                            lineNumber++;
                            continue;
                        }
                        
                        Student student = students.stream()
                            .filter(s -> s.getId().equals(studentId))
                            .findFirst().orElse(null);
                        if (student == null) {
                            student = new Student(studentId);
                            students.add(student);
                        }
                        student.addResponse(qid, response);
                    } else {
                        System.err.println("Insufficient columns at line " + lineNumber + ": " + line);
                    }
                } catch (Exception e) {
                    System.err.println("Error processing response line " + lineNumber + ": " + line + " - " + e.getMessage());
               
                }
                lineNumber++;
            }
        }
        return students;
    }
}
