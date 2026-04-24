import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import org.json.*;

public class QuizLeaderboard {

    private static final String REG_NO = "YOUR_REG_NO";

    public static void main(String[] args) throws Exception {

        Set<String> uniqueSet = new HashSet<>();
        Map<String, Integer> scoreMap = new HashMap<>();

        // Poll API 10 times
        for (int i = 0; i < 10; i++) {

            String apiUrl = "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/messages?regNo="
                    + REG_NO + "&poll=" + i;

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            JSONObject json = new JSONObject(response.toString());
            JSONArray events = json.getJSONArray("events");

            for (int j = 0; j < events.length(); j++) {

                JSONObject event = events.getJSONObject(j);

                String roundId = event.getString("roundId");
                String participant = event.getString("participant");
                int score = event.getInt("score");

                String key = roundId + "_" + participant;

                // Remove duplicates
                if (!uniqueSet.contains(key)) {
                    uniqueSet.add(key);
                    scoreMap.put(participant,
                            scoreMap.getOrDefault(participant, 0) + score);
                }
            }

            // 5 sec delay
            Thread.sleep(5000);
        }

        // Convert to list and sort
        List<Map.Entry<String, Integer>> list = new ArrayList<>(scoreMap.entrySet());

        list.sort((a, b) -> b.getValue() - a.getValue());

        JSONArray leaderboard = new JSONArray();

        for (Map.Entry<String, Integer> entry : list) {
            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore", entry.getValue());
            leaderboard.put(obj);
        }

        System.out.println(leaderboard.toString(2));

        // Total score
        int totalScoreAllUsers = 0;
        for (Map.Entry<String, Integer> entry : list) {
            totalScoreAllUsers += entry.getValue();
        }

        System.out.println("Total Score (All Users): " + totalScoreAllUsers);

        // Submit to API
        URL url = new URL("https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/submit");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        JSONObject finalObj = new JSONObject();
        finalObj.put("regNo", REG_NO);
        finalObj.put("leaderboard", leaderboard);

        OutputStream os = conn.getOutputStream();
        os.write(finalObj.toString().getBytes());
        os.flush();
        os.close();

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream()));
        String response = br.readLine();s

        System.out.println("Submission Response: " + response);
    }
}