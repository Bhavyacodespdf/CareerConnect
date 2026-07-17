package com.careerconnect.chat;

import java.util.List;

/**
 * ADAPTER PATTERN — the model-independent contract (section 4.3).
 * Coupling problem solved: CareerAssistantService must not know Ollama's JSON
 * shape, endpoint, or failure modes. Swapping Ollama for another runtime
 * (or a mock in tests) means writing a new implementation of this interface only.
 */
public interface ChatClient {
    /**
     * @return the assistant's reply text (may be empty; caller decides fallback)
     * @throws ChatUnavailableException when the runtime is unreachable,
     *         times out, or the model is not available
     */
    String chat(List<ChatMessage> messages);
}
