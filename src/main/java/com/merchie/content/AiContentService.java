package com.merchie.content;

/**
 * Generates marketing copy for catalog content. The dev implementation produces a
 * deterministic, templated description; a production implementation would call a
 * Claude model (e.g. {@code claude-sonnet-4-6} for cost-effective copy, or
 * {@code claude-opus-4-8}) behind this same interface.
 */
public interface AiContentService {

    String generateProductDescription(ProductDescriptionPrompt prompt);
}
