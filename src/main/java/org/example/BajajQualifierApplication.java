package org.example;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BajajQualifierApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(BajajQualifierApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 Starting Bajaj Finserv Qualifier flow...");

        RestTemplate restTemplate = new RestTemplate();

        // ---------- STEP 1: Generate Webhook ----------
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = Map.of(
                "name", "Your Name",          // <-- replace with your actual name
                "regNo", "REG12346",          // <-- replace with your real registration number
                "email", "you@example.com"    // <-- replace with your real email
        );

        ResponseEntity<Map> response =
                restTemplate.postForEntity(generateUrl, body, Map.class);

        // Parse response
        String webhook = (String) response.getBody().get("webhook");
        String token   = (String) response.getBody().get("accessToken");

        System.out.println("✅ Webhook URL: " + webhook);
        System.out.println("✅ Token: " + token);

        // ---------- STEP 2: Prepare final SQL query ----------
        String finalQuery = """
        SELECT
            e1.EMP_ID,
            e1.FIRST_NAME,
            e1.LAST_NAME,
            d.DEPARTMENT_NAME,
            COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
        FROM EMPLOYEE e1
        JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
        LEFT JOIN EMPLOYEE e2
               ON e1.DEPARTMENT = e2.DEPARTMENT
              AND e2.DOB > e1.DOB
        GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
        ORDER BY e1.EMP_ID DESC;
        """;

        // ---------- STEP 3: Submit the SQL query ----------
        String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", token);

        Map<String, String> solution = Map.of("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(solution, headers);

        ResponseEntity<String> submitResponse =
                restTemplate.postForEntity(submitUrl, request, String.class);

        System.out.println("📤 Submission Response: " + submitResponse.getBody());
    }

}
