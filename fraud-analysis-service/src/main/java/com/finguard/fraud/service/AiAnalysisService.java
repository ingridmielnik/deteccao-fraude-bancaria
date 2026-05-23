package com.finguard.fraud.service;

import com.finguard.fraud.dto.AiAnalysisResult;
import com.finguard.fraud.event.TransactionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

@Service
public class AiAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AiAnalysisService.class);

    private final ChatModel chatModel;

    public AiAnalysisService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public AiAnalysisResult analyze(TransactionEvent event, int heuristicScore) {
        String prompt = buildPrompt(event, heuristicScore);
        try {
            String response = chatModel.call(new Prompt(prompt))
                    .getResult()
                    .getOutput()
                    .getContent();

            return parseResponse(response);
        } catch (Exception e) {
            log.warn("AI analysis unavailable, falling back to heuristic-only: {}", e.getMessage());
            return fallback(heuristicScore);
        }
    }

    private String buildPrompt(TransactionEvent event, int heuristicScore) {
        return """
                Analyze this financial transaction for fraud risk. Respond ONLY with a JSON object.
                
                Transaction:
                - Amount: %s %s
                - Country: %s
                - Merchant: %s
                - Device: %s
                - Type: %s
                - Heuristic Score: %d/100
                
                Respond in this exact JSON format (no markdown, no extra text):
                {"riskLevel":"LOW|MEDIUM|HIGH","explanation":"one sentence explanation"}
                """.formatted(
                event.amount(), event.currency(), event.country(),
                event.merchantName(), event.deviceId(), event.type(),
                heuristicScore
        );
    }

    private AiAnalysisResult parseResponse(String response) {
        String cleaned = response.strip();
        int start = cleaned.indexOf('{');
        int end = cleaned.lastIndexOf('}');
        if (start >= 0 && end > start) {
            cleaned = cleaned.substring(start, end + 1);
        }

        String riskLevel = extractJsonField(cleaned, "riskLevel");
        String explanation = extractJsonField(cleaned, "explanation");

        if (riskLevel == null || explanation == null) {
            return new AiAnalysisResult("MEDIUM", "AI response could not be fully parsed: " + cleaned);
        }

        riskLevel = riskLevel.toUpperCase();
        if (!riskLevel.equals("LOW") && !riskLevel.equals("MEDIUM") && !riskLevel.equals("HIGH")) {
            riskLevel = "MEDIUM";
        }

        return new AiAnalysisResult(riskLevel, explanation);
    }

    private String extractJsonField(String json, String field) {
        String pattern = "\"" + field + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;

        int colonIdx = json.indexOf(':', idx + pattern.length());
        if (colonIdx < 0) return null;

        int valueStart = json.indexOf('"', colonIdx + 1);
        if (valueStart < 0) return null;

        int valueEnd = json.indexOf('"', valueStart + 1);
        if (valueEnd < 0) return null;

        return json.substring(valueStart + 1, valueEnd);
    }

    private AiAnalysisResult fallback(int heuristicScore) {
        String level;
        if (heuristicScore >= 60) level = "HIGH";
        else if (heuristicScore >= 30) level = "MEDIUM";
        else level = "LOW";

        return new AiAnalysisResult(level, "AI unavailable — risk based on heuristic score: " + heuristicScore);
    }
}
