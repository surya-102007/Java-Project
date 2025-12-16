import java.util.*;

public class QuizApp {
    public static void main(String[] args) {
        System.out.println("=== Quiz Evaluation & Analytics App ===");
        System.out.println("📥 Loading CSV inputs → 📊 Generating report.csv");

        try {
            System.out.println("1. Loading data...");
            Map<String, String> answers = CSVLoader.loadAnswers("answers.csv");
            List<MCQ> questions = CSVLoader.loadQuestions("questions.csv", answers);
            List<Student> students = CSVLoader.loadResponses("responces.csv");

            System.out.println("   ✅ Questions: " + questions.size());
            System.out.println("   ✅ Students: " + students.size());

            System.out.println("2. Evaluating...");
            Evaluator evaluator = new Evaluator(new StandardScoring());
            evaluator.evaluate(students, questions);

            System.out.println("3. Generating report.csv...");
            ReportGenerator.generateExcelCSV(students, questions);

            showResults(students, questions);

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void showResults(List<Student> students, List<MCQ> questions) {
    int maxScore = questions.stream().mapToInt(MCQ::getMarks).sum();

    System.out.println("\n=== SUMMARY ===");
    System.out.println("📊 Total Questions: " + questions.size());
    System.out.println("🎯 Max Score: " + maxScore);

    System.out.println("\n📊 QUESTION DIFFICULTY ANALYSIS");
    System.out.println("QID,Marks,Correct Answer,Resp Count,%Correct,Difficulty,Recommendation");
    System.out.println("=====================================================");

    for (MCQ q : questions) {
        long totalResp = students.stream()
            .filter(s -> s.getResponses().containsKey(q.getId()))
            .count();
        long correct = students.stream()
            .filter(s -> s.getResponses().containsKey(q.getId()))
            .filter(s -> q.isCorrect(s.getResponses().get(q.getId())))
            .count();

        double pctCorrect = totalResp > 0 ? (double) correct / totalResp * 100 : 0;
        String difficulty = pctCorrect < 40 ? "VERY HARD" :
                            pctCorrect < 60 ? "HARD" :
                            pctCorrect < 80 ? "MEDIUM" : "EASY";
        String recommendation = pctCorrect < 50 ? "REVISE" :
                                pctCorrect > 90 ? "SIMPLIFY" : "GOOD";

        System.out.printf("%s,%d,%s,%d,%.1f%%,%s,%s%n",
            q.getId(), q.getMarks(), q.getCorrectAnswer(),
            (int) totalResp, pctCorrect, difficulty, recommendation);
    }

    System.out.println();
    System.out.println("Total Questions: " + questions.size());
    System.out.println("Average Difficulty: Analysis Complete");
}
    }