package com.merchie.common.web;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.format.FormatterRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.lang.reflect.Method;

/**
 * Web MVC customizations shared across all features.
 *
 * <p>OpenAPI-generated enums (e.g. {@code ProductStatus}) expose a {@code value}
 * ({@code "active"}) that differs from the Java constant name ({@code ACTIVE}), and
 * carry a static {@code fromValue(String)}. Spring's default query-parameter binding
 * uses {@code Enum.valueOf(name)}, which fails for these. This registers a converter
 * factory that prefers {@code fromValue} (falling back to {@code valueOf}) so enum
 * query parameters bind by their wire value for every endpoint.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new ValueAwareStringToEnumConverterFactory());
    }

    static final class ValueAwareStringToEnumConverterFactory
            implements ConverterFactory<String, Enum<?>> {

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public <T extends Enum<?>> Converter<String, T> getConverter(Class<T> targetType) {
            return new ValueAwareStringToEnum(targetType);
        }
    }

    static final class ValueAwareStringToEnum<T extends Enum<T>> implements Converter<String, T> {

        private final Class<T> enumType;
        private final Method fromValue;

        ValueAwareStringToEnum(Class<T> enumType) {
            this.enumType = enumType;
            Method method = null;
            try {
                method = enumType.getMethod("fromValue", String.class);
            } catch (NoSuchMethodException ignored) {
                // Plain enum without a wire value — fall back to valueOf below.
            }
            this.fromValue = method;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T convert(String source) {
            if (source.isEmpty()) {
                return null;
            }
            if (fromValue != null) {
                try {
                    return (T) fromValue.invoke(null, source);
                } catch (ReflectiveOperationException ex) {
                    throw new IllegalArgumentException("Invalid value '" + source + "' for "
                            + enumType.getSimpleName(), ex);
                }
            }
            return Enum.valueOf(enumType, source);
        }
    }
}
