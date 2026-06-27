package com.merchie.content;

import java.util.List;

/**
 * Inputs for generating a product description.
 *
 * @param title       product title (the main subject)
 * @param productType category/type, if known
 * @param vendor      brand/vendor, if known
 * @param tags        descriptive tags used as feature highlights
 * @param language    target language code ({@code en} or {@code ar})
 */
public record ProductDescriptionPrompt(String title, String productType, String vendor,
                                       List<String> tags, String language) {
}
