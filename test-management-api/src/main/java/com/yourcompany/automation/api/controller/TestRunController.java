package com.yourcompany.automation.api.controller;

import com.yourcompany.automation.api.model.TestRun;
import com.yourcompany.automation.api.model.TestRunRequest;
import com.yourcompany.automation.api.dto.RunStatusUpdateRequest;
import com.yourcompany.automation.api.service.ResultUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/runs")
@CrossOrigin(origins = "*")
@Slf4j
public class TestRunController {

    private final ResultUpdateService resultUpdateService;

    @Autowired
    public TestRunController(ResultUpdateService resultUpdateService) {
        this.resultUpdateService = resultUpdateService;
    }

    // ------------------------------------------------------------
    // 1. Single Run Endpoints
    // ------------------------------------------------------------

    @PostMapping
    public ResponseEntity<TestRun> scheduleTestRun(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRun(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/newqueue")
    public ResponseEntity<TestRun> scheduleRunToNewQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToNewQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/apiqueue")
    public ResponseEntity<TestRun> scheduleRunToApiQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToApiQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    @PostMapping("/dbqueue")
    public ResponseEntity<TestRun> scheduleRunToDbQueue(@RequestBody TestRunRequest request) {
        TestRun run = resultUpdateService.scheduleTestRunToDbQueue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(run);
    }

    // ------------------------------------------------------------
    // 2. Bulk Run Endpoints (NEW)
    // ------------------------------------------------------------

    @PostMapping("/bulk")
    public ResponseEntity<List<TestRun>> scheduleBulkRuns(
            @RequestParam(defaultValue = "5") int count,
            @RequestBody(required = false) TestRunRequest baseRequest) {

        List<TestRun> createdRuns = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            TestRunRequest request = (baseRequest != null)
                    ? baseRequest
                    : new TestRunRequest(null, List.of("smoke"), "staging", "chrome", 1);
            createdRuns.add(resultUpdateService.scheduleTestRun(request));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRuns);
    }

    @PostMapping("/newqueue/bulk")
    public ResponseEntity<List<TestRun>> scheduleBulkRunsToNewQueue(
            @RequestParam(defaultValue = "5") int count,
            @RequestBody(required = false) TestRunRequest baseRequest) {

        List<TestRun> createdRuns = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            TestRunRequest request = (baseRequest != null)
                    ? baseRequest
                    : new TestRunRequest(null, List.of("smoke"), "staging", "chrome", 1);
            createdRuns.add(resultUpdateService.scheduleTestRunToNewQueue(request));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRuns);
    }

    @PostMapping("/apiqueue/bulk")
    public ResponseEntity<List<TestRun>> scheduleBulkRunsToApiQueue(
            @RequestParam(defaultValue = "5") int count,
            @RequestBody(required = false) TestRunRequest baseRequest) {

        List<TestRun> createdRuns = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            TestRunRequest request = (baseRequest != null)
                    ? baseRequest
                    : new TestRunRequest(null, List.of("api"), "staging", "chrome", 1);
            createdRuns.add(resultUpdateService.scheduleTestRunToApiQueue(request));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRuns);
    }

    @PostMapping("/dbqueue/bulk")
    public ResponseEntity<List<TestRun>> scheduleBulkRunsToDbQueue(
            @RequestParam(defaultValue = "5") int count,
            @RequestBody(required = false) TestRunRequest baseRequest) {

        List<TestRun> createdRuns = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            TestRunRequest request = (baseRequest != null)
                    ? baseRequest
                    : new TestRunRequest();
            createdRuns.add(resultUpdateService.scheduleTestRunToDbQueue(request));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRuns);
    }

    // ------------------------------------------------------------
    // 3. Get and Update Endpoints
    // ------------------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<TestRun> getRunDetails(@PathVariable Long id) {
        TestRun run = resultUpdateService.getRunDetails(id);
        return ResponseEntity.ok(run);
    }

    @GetMapping
    public ResponseEntity<List<TestRun>> getAllRuns() {
        return ResponseEntity.ok(resultUpdateService.getAllRuns());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TestRun> updateRunStatus(
            @PathVariable Long id,
            @RequestBody RunStatusUpdateRequest updateRequest) {

        TestRun run = resultUpdateService.updateRunStatus(id, updateRequest);
        return ResponseEntity.ok(run);
    }
}
