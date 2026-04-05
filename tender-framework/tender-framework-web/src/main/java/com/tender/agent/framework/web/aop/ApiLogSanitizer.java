package com.tender.agent.framework.web.aop;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

final class ApiLogSanitizer {

    private ApiLogSanitizer() {
    }

    static String sanitize(Object[] arguments, int maxLength) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < arguments.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(sanitizeValue(arguments[i], maxLength));
        }
        builder.append(']');
        return truncate(builder.toString(), maxLength);
    }

    private static Object sanitizeValue(Object value, int maxLength) {
        if (value == null) {
            return "null";
        }
        if (value instanceof MultipartFile multipartFile) {
            return "<multipart:" + truncate(multipartFile.getOriginalFilename(), maxLength) + ">";
        }
        if (value instanceof HttpServletRequest) {
            return "<HttpServletRequest>";
        }
        if (value instanceof HttpServletResponse) {
            return "<HttpServletResponse>";
        }
        if (value instanceof byte[] bytes) {
            return "<byte[" + bytes.length + "]>";
        }
        if (value instanceof CharSequence sequence) {
            return truncate(sequence.toString(), maxLength);
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof Enum<?>) {
            return value;
        }
        if (value instanceof Map<?, ?> map) {
            return sanitizeMap(map, maxLength);
        }
        if (value instanceof Collection<?> collection) {
            return "<collection:size=" + collection.size() + ">";
        }
        if (value.getClass().isArray()) {
            return "<array:length=" + Array.getLength(value) + ">";
        }
        return "<" + value.getClass().getSimpleName() + ">";
    }

    private static Map<String, Object> sanitizeMap(Map<?, ?> map, int maxLength) {
        Map<String, Object> sanitized = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = String.valueOf(entry.getKey());
            Object value = isSensitiveKey(key) ? "******" : sanitizeValue(entry.getValue(), maxLength);
            sanitized.put(key, value);
        }
        return sanitized;
    }

    private static boolean isSensitiveKey(String key) {
        String normalizedKey = key.toLowerCase();
        return normalizedKey.contains("password")
            || normalizedKey.contains("token")
            || normalizedKey.contains("authorization")
            || normalizedKey.contains("secret");
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "null";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "...";
    }
}
