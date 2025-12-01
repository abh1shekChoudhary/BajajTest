package org.assignment.bajajtest;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajTestApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajTestApplication.class, args);
    }

    @Override
    public void run(String... args) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String baseUrl = "https://bfhldevapigw.healthrx.co.in";
            String generateUrl = baseUrl + "/hiring/generateWebhook/JAVA";

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "Abhishek");
            requestBody.put("regNo", "22BAI10072");
            requestBody.put("email", "abhi1312choudhary@gmail.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

            System.out.println("1. Sending request to: " + generateUrl);
            ResponseEntity<Map> response = restTemplate.postForEntity(generateUrl, requestEntity, Map.class);
            Map<String, Object> responseBody = response.getBody();

            System.out.println("   Response received: " + responseBody);

            if (responseBody != null) {
                String webhookUrl = (String) responseBody.get("webhook");
                String accessToken = (String) responseBody.get("accessToken");

                if (webhookUrl != null && !webhookUrl.startsWith("http")) {
                    webhookUrl = baseUrl + webhookUrl;
                }

                System.out.println("2. Target Webhook URL: " + webhookUrl);

                String sqlSolution = "SELECT d.DEPARTMENT_NAME, AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())) AS AVERAGE_AGE, SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST FROM DEPARTMENT d JOIN EMPLOYEE e ON d.DEPARTMENT_ID = e.DEPARTMENT_ID JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID WHERE p.AMOUNT > 70000 GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME ORDER BY d.DEPARTMENT_ID DESC";

                HttpHeaders submitHeaders = new HttpHeaders();
                submitHeaders.setContentType(MediaType.APPLICATION_JSON);
                submitHeaders.set("Authorization", accessToken);

                Map<String, String> submitBody = new HashMap<>();
                submitBody.put("finalQuery", sqlSolution);

                HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submitBody, submitHeaders);

                System.out.println("3. Submitting solution...");
                ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, submitEntity, String.class);

                System.out.println(">>> SUCCESS! Server Response: " + submitResponse.getBody());
            } else {
                System.out.println("Error: Response body was null");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}