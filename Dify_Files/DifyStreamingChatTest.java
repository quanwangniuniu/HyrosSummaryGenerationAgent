import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class DifyStreamingChatTest {

    private static final String API_KEY = "app-0mVL3QZwaeQfdYWxjia6xAgw";
    private static final String API_URL = "https://api.dify.ai/v1/chat-messages";

    public static void main(String[] args) {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        BufferedWriter writer = null;

        try {
            // Correct JSON structure (no escaped inner JSON)
            String requestBody =
                    "{"
                            + "\"inputs\": {"
                            + "\"granularity\": \"detailed\","
                            + "\"description\": \"Sample marketing report test run.\","
                            + "\"mode\": \"Default Summary\","
                            + "\"tone\":\"professional\","
                            + "\"industry\": \"E-commerce\","
                            + "\"startDate\": \"2025-09-01\","
                            + "\"endDate\": \"2025-09-30\","
                            + "\"metrics\": \"ROAS: 3.5, CTR: 4.2, CPL: 8.1, ConversionRate: 2.5\","
                            + "\"campaignData\": \"Campaign A - spend: 1200, revenue: 4200; Campaign B - spend: 800, revenue: 2600\""
                            + "},"
                            + "\"query\": \"Generate a detailed analysis.\","
                            + "\"response_mode\": \"streaming\","
                            + "\"user\": \"java-test-client\""
                            + "}";

            // Open connection
            URL url = new URL(API_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);

            // Send JSON request
            try (OutputStream os = conn.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            System.out.println("HTTP status: " + status);

            InputStream stream = (status >= 400) ? conn.getErrorStream() : conn.getInputStream();
            reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            writer = new BufferedWriter(new FileWriter("dify_sample_response.txt", false));

            System.out.println("Connecting to Dify streaming API...");
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                writer.write(line);
                writer.newLine();
            }

            System.out.println("Response saved to dify_sample_response.txt");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            try { if (writer != null) writer.close(); } catch (Exception ignored) {}
            if (conn != null) conn.disconnect();
        }
    }
}
