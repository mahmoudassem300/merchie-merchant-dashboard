package com.merchie.content;

import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * Deterministic, template-based {@link AiContentService} for development — produces
 * plausible {@code en}/{@code ar} copy from the product's own attributes, with no
 * external dependency. Swap for a Claude-backed implementation in production (the
 * interface is intentionally provider-agnostic).
 */
@Service
public class TemplateAiContentService implements AiContentService {

    @Override
    public String generateProductDescription(ProductDescriptionPrompt prompt) {
        boolean arabic = prompt.language() != null && prompt.language().equalsIgnoreCase("ar");
        String title = blankToNull(prompt.title());
        String vendor = blankToNull(prompt.vendor());
        String type = blankToNull(prompt.productType());
        String highlights = (prompt.tags() == null || prompt.tags().isEmpty())
                ? null
                : prompt.tags().stream().filter(t -> t != null && !t.isBlank()).collect(Collectors.joining(", "));
        return arabic
                ? arabic(title, vendor, type, highlights)
                : english(title, vendor, type, highlights);
    }

    private String english(String title, String vendor, String type, String highlights) {
        String subject = title != null ? title : "This product";
        StringBuilder sb = new StringBuilder();
        sb.append("Meet ").append(subject);
        if (vendor != null) {
            sb.append(" from ").append(vendor);
        }
        sb.append(". ");
        if (type != null) {
            sb.append("A standout ").append(type.toLowerCase()).append(", ");
        }
        sb.append("crafted to deliver quality and everyday value for your customers.");
        if (highlights != null) {
            sb.append(" Key highlights: ").append(highlights).append(".");
        }
        sb.append(" Add it to your store and give shoppers a reason to come back.");
        return sb.toString();
    }

    private String arabic(String title, String vendor, String type, String highlights) {
        String subject = title != null ? title : "هذا المنتج";
        StringBuilder sb = new StringBuilder();
        sb.append("تعرّف على ").append(subject);
        if (vendor != null) {
            sb.append(" من ").append(vendor);
        }
        sb.append(". ");
        if (type != null) {
            sb.append("إنه ").append(type).append(" مميز، ");
        }
        sb.append("صُمم ليمنح عملاءك الجودة والقيمة في كل تفصيلة.");
        if (highlights != null) {
            sb.append(" أبرز المميزات: ").append(highlights).append(".");
        }
        sb.append(" أضِفه إلى متجرك وامنح عملاءك سببًا للعودة.");
        return sb.toString();
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
