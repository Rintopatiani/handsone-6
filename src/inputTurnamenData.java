import java.util.*;

public class inputTurnamenData {

    static Scanner scanner = new Scanner(System.in);
    static ArrayList<String> teamNames = new ArrayList<>();
    static ArrayList<ArrayList<Integer>> teamScores = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== CODEWARRIORS CHAMPIONSHIP 2025 ===\n");

        inputTournamentData();

        System.out.println("\n=== TOURNAMENT STATISTICS ===\n");
        for (int i = 0; i < teamNames.size(); i++) {
            ArrayList<Integer> scores = teamScores.get(i);
            String name = teamNames.get(i);

            int total = 0;
            int max = scores.get(0);
            int min = scores.get(0);

            for (int score : scores) {
                total += score;
                if (score > max) max = score;
                if (score < min) min = score;
            }

            double avg = (double) total / scores.size();
            int range = max - min;

            String performance = avg >= 85 ? "OUTSTANDING"
                    : avg >= 70 ? "EXCELLENT"
                    : avg >= 60 ? "GOOD"
                    : "NEEDS IMPROVEMENT";

            String consistency = range <= 15 ? "HIGHLY CONSISTENT"
                    : range <= 30 ? "CONSISTENT"
                    : "INCONSISTENT";

            double predicted = predictNextScore(scores);

            System.out.printf("Team: %s\n", name);
            System.out.printf("Average Score: %.2f\n", avg);
            System.out.printf("Highest: %d | Lowest: %d\n", max, min);
            System.out.printf("Performance: %s\n", performance);
            System.out.printf("Consistency: %s (Range: %d)\n", consistency, range);
            System.out.printf("Predicted Next Score: %.2f\n\n", predicted);
        }

        determineWinners();
        specialAwards();
    }

    public static void inputTournamentData() {
        int teamCount = 0;

        while (true) {
            System.out.print("Enter number of teams (3-10): ");
            if (scanner.hasNextInt()) {
                teamCount = scanner.nextInt();
                if (teamCount >= 3 && teamCount <= 10) break;
            } else {
                scanner.next(); // consume invalid
            }
            System.out.println("Invalid! Must be between 3-10.");
        }

        scanner.nextLine(); // clear newline

        for (int i = 0; i < teamCount; i++) {
            System.out.printf("\n--- Team %d ---\n", i + 1);
            System.out.print("Team name: ");
            String name = scanner.nextLine().trim();
            teamNames.add(name);

            ArrayList<Integer> scores = new ArrayList<>();
            System.out.println("Enter 5 match scores (0-100):");

            for (int j = 0; j < 5; j++) {
                int score;
                while (true) {
                    System.out.printf("Match %d: ", j + 1);
                    if (scanner.hasNextInt()) {
                        score = scanner.nextInt();
                        if (score >= 0 && score <= 100) break;
                    } else {
                        scanner.next(); // invalid
                    }
                    System.out.println("Invalid! Score must be 0-100.");
                }
                scores.add(score);
            }
            scanner.nextLine(); // clear buffer
            teamScores.add(scores);
        }
    }

    public static double predictNextScore(ArrayList<Integer> scores) {
        double diffSum = 0;
        for (int i = 1; i < scores.size(); i++) {
            diffSum += scores.get(i) - scores.get(i - 1);
        }
        double avgDiff = diffSum / (scores.size() - 1);
        double prediction = scores.get(scores.size() - 1) + avgDiff;

        if (prediction < 0) return 0;
        if (prediction > 100) return 100;

        return Math.round(prediction * 100.0) / 100.0;
    }

    public static void determineWinners() {
        System.out.println("=== FINAL RANKINGS ===");

        int n = teamNames.size();
        List<Integer> totalScores = new ArrayList<>();
        List<Double> averages = new ArrayList<>();

        for (ArrayList<Integer> scores : teamScores) {
            int total = 0;
            for (int s : scores) total += s;
            totalScores.add(total);
            averages.add((double) total / scores.size());
        }

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < n; i++) indices.add(i);

        indices.sort((a, b) -> totalScores.get(b) - totalScores.get(a));

        String[] ranks = {" 1 Champion", " 2 Runner Up", " 3 Third Place"};
        for (int i = 0; i < Math.min(3, n); i++) {
            int idx = indices.get(i);
            System.out.printf("%s: %s - Total: %d - Average: %.2f\n",
                    ranks[i], teamNames.get(idx), totalScores.get(idx), averages.get(idx));
        }
        System.out.println();
    }

    public static void specialAwards() {
        System.out.println("=== SPECIAL AWARDS ===");

        int maxDiff = Integer.MIN_VALUE;
        String mostImproved = "";
        int mostImprovedPoints = 0;

        int maxComeback = Integer.MIN_VALUE;
        String comebackKing = "";

        int minRange = Integer.MAX_VALUE;
        String consistencyMaster = "";
        int bestRange = 0;

        for (int i = 0; i < teamNames.size(); i++) {
            ArrayList<Integer> scores = teamScores.get(i);

            // Most Improved
            int diff = scores.get(4) - scores.get(0);
            if (diff > maxDiff) {
                maxDiff = diff;
                mostImproved = teamNames.get(i);
                mostImprovedPoints = diff;
            }

            // Comeback King
            int first3Min = Math.min(scores.get(0), Math.min(scores.get(1), scores.get(2)));
            int last2Max = Math.max(scores.get(3), scores.get(4));
            if (first3Min < 70 && last2Max >= 89 && last2Max > first3Min) {
                if (last2Max > maxComeback) {
                    maxComeback = last2Max;
                    comebackKing = teamNames.get(i);
                }
            }

            // Consistency Master
            int maxScore = Collections.max(scores);
            int minScore = Collections.min(scores);
            int range = maxScore - minScore;

            if (range < minRange) {
                minRange = range;
                bestRange = range;
                consistencyMaster = teamNames.get(i);
            }
        }

        System.out.printf(" Most Improved Team: %s (+%d points)\n", mostImproved, mostImprovedPoints);
        System.out.printf("⚡ Comeback King: %s\n", comebackKing.isEmpty() ? "No valid candidate" : comebackKing);
        System.out.printf(" Consistency Master: %s (Range: %d)\n", consistencyMaster, bestRange);
    }
}
