package com.pulsedesk.service;

import com.pulsedesk.enums.Category;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiCategorizationService {

    private final ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    public Category categorize(String description) {
        try {
            ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
            if (builder == null) {
                return Category.GENERAL;
            }
            String response = builder.build()
                    .prompt("""
                            Classify this support ticket into exactly one of these categories:
                            BILLING, TECHNICAL, ACCOUNT, GENERAL, OTHER.
                            Return only the category name.
                            Ticket: %s
                            """.formatted(description))
                    .call()
                    .content();
            return Category.valueOf(response.trim().toUpperCase());
        } catch (Exception ex) {
            log.warn("AI categorization failed, defaulting to GENERAL: {}", ex.getMessage());
            return Category.GENERAL;
        }
    }
}
