package com.yourcompany.automation.worker.service;

import com.yourcompany.automation.worker.common.RunStatus;
import com.yourcompany.automation.worker.model.RunStatusUpdateRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
@SuppressWarnings("all")

/**
 * Service responsible for sending the final test run results back to the Test Management API.
 */
@Service
@Slf4j
public class ResultReporter {

    private final RestTemplate restTemplate;

    // Inject the API base URL from application.properties or docker-compose environment
    @Value("${api.management.url}") // e.g., http://api:8080
    private String apiBaseUrl;

    @Autowired
    public ResultReporter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Bean definition for RestTemplate (add this if not defined elsewhere)
    // You might need a separate @Configuration class for this.
    // @Bean
    // public RestTemplate restTemplate() {
    //    return new RestTemplate();
    // }


    /**
     * --- FIX 4: Corrected Method Signature ---
     * Sends the final status and metrics to the API's update endpoint.
     * Matches the parameters called by TestResultListener.
     */
    public void reportFinalStatus(Long runId, RunStatus finalStatus, int totalTests, int passedTests, int failedTests, LocalDateTime finishedAt, String reportUrl) {
        if (runId == null) {
            log.error("Cannot report final status: Run ID is null.");
            return;
        }

        String updateUrl = apiBaseUrl + "/api/runs/" + runId + "/status";
        log.info("Reporting final status for Run ID {} to URL: {}", runId, updateUrl);

        RunStatusUpdateRequest requestPayload = new RunStatusUpdateRequest();
        requestPayload.setStatus(finalStatus);
        requestPayload.setTotalTests(totalTests);
        requestPayload.setPassedTests(passedTests);
        requestPayload.setFailedTests(failedTests);
        requestPayload.setFinishedAt(finishedAt);
        requestPayload.setReportUrl(reportUrl); // Will be null for now

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<RunStatusUpdateRequest> entity = new HttpEntity<>(requestPayload, headers);

        try {
            // Use PUT method to update the resource
            restTemplate.exchange(updateUrl, HttpMethod.PUT, entity, Void.class); // Expecting no response body
            log.info("Successfully reported final status for Run ID: {}", runId);
        } catch (RestClientException e) {
            log.error("Failed to report final status for Run ID: {}. Error: {}", runId, e.getMessage());
            // Consider adding retry logic or dead-letter queue for reporting failures
        }
    }
}