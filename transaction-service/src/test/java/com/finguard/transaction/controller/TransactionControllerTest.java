package com.finguard.transaction.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finguard.transaction.dto.TransactionRequest;
import com.finguard.transaction.dto.TransactionResponse;
import com.finguard.transaction.entity.Transaction.TransactionType;
import com.finguard.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService service;

    @Test
    void shouldCreateTransaction() throws Exception {
        TransactionRequest request = new TransactionRequest(
                "CUST-001", new BigDecimal("100.50"), "USD", "Amazon",
                "BR", "DEV-MOBILE-01", "192.168.1.1", TransactionType.PURCHASE
        );

        UUID id = UUID.randomUUID();
        TransactionResponse response = new TransactionResponse(
                id, "CUST-001", new BigDecimal("100.50"), "USD", "Amazon",
                "BR", "DEV-MOBILE-01", "192.168.1.1", TransactionType.PURCHASE, Instant.now()
        );

        when(service.create(any())).thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value("CUST-001"))
                .andExpect(jsonPath("$.amount").value(100.50));
    }

    @Test
    void shouldReturnBadRequestForInvalidPayload() throws Exception {
        String invalidJson = """
                {"customerId":"","amount":-1,"currency":"X","merchantName":"",
                 "country":"","deviceId":"","customerIp":"","type":null}
                """;

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldListTransactions() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
