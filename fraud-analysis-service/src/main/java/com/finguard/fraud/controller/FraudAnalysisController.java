package com.finguard.fraud.controller;

import com.finguard.fraud.dto.FraudAnalysisResponse;
import com.finguard.fraud.service.FraudAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fraud-analysis")
@Tag(name = "Fraud Analysis", description = "Fraud analysis results and high-risk transactions")
public class FraudAnalysisController {

    private final FraudAnalysisService service;

    public FraudAnalysisController(FraudAnalysisService service) {
        this.service = service;
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get fraud analysis by transaction ID")
    public FraudAnalysisResponse findByTransactionId(@PathVariable UUID transactionId) {
        return service.findByTransactionId(transactionId);
    }

    @GetMapping("/high-risk")
    @Operation(summary = "List all high-risk fraud analyses")
    public List<FraudAnalysisResponse> findHighRisk() {
        return service.findHighRisk();
    }
}
