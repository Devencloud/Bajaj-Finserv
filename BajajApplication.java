package com.example.bajaj;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@SpringBootApplication
public class BajajApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Part 1: Generate Webhook on application startup
        System.out.println("🔹 Calling generateWebhook API...");

        // The URL to generate the webhook
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        // Your details for the request body
        String initialJsonPayload = """
                {
                  "name": "Devendra",
                  "regNo": "112215058",
                  "email": "112215058@cse.iiitp.ac.in"
                }
                """;

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> initialRequest = new HttpEntity<>(initialJsonPayload, headers);

        try {
            // Send the first POST request
            ResponseEntity<String> response =
                    restTemplate.postForEntity(generateWebhookUrl, initialRequest, String.class);

            System.out.println(" Response from generateWebhook:");
            System.out.println(response.getBody());

            // Parse JSON to extract the webhook URL and accessToken
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(response.getBody());

            String webhookUrl = node.path("webhook").asText(null);
            String accessToken = node.path("accessToken").asText(null);

            System.out.println(" Webhook URL: " + webhookUrl);
            System.out.println(" Access Token: " + accessToken);

            // Part 2: Prepare and Submit the SQL Query

            // The final SQL query that solves Question 2
            String finalSqlQuery = """
                    SELECT
                        e1.EMP_ID,
                        e1.FIRST_NAME,
                        e1."LAST NAME",
                        d.DEPARTMENT_NAME,
                        COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
                    FROM
                        EMPLOYEE e1
                    JOIN
                        DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
                    LEFT JOIN
                        EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB
                    GROUP BY
                        e1.EMP_ID,
                        e1.FIRST_NAME,
                        e1."LAST NAME",
                        d.DEPARTMENT_NAME
                    ORDER BY
                        e1.EMP_ID DESC;""";


            if (webhookUrl != null && accessToken != null) {
                // Call the method to send the solution
                submitSolution(webhookUrl, accessToken, finalSqlQuery);
            } else {
                System.err.println(" Critical Error: Could not retrieve webhook URL or access token.");
            }

        } catch (Exception e) {
            System.err.println("Error during API interaction: " + e.getMessage());
        }
    }

    /**
     * Sends the final SQL query to the webhook URL.
     */
    private void submitSolution(String webhookUrl, String token, String query) {
        System.out.println("\n🔹 Submitting final SQL query to the webhook...");

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Use the accessToken as the JWT in the Authorization header
        headers.set("Authorization", token);

        // Create the request body with the final SQL query
        Map<String, String> body = Map.of("finalQuery", query);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            // Send the solution to the returned webhook URL
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
            System.out.println("✅ Submission successful!");
            System.out.println("Status Code: " + response.getStatusCode());
            System.out.println("Response Body: " + response.getBody());
        } catch (Exception e) {
            System.err.println("❌ Error submitting solution: " + e.getMessage());
        }
    }
}