package cory.sakti.common.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class JsonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Ensure the ObjectMapper can handle Java 8+ Date/Time types (e.g., LocalDate)
        objectMapper.registerModule(new JavaTimeModule());
    }

    private JsonUtils() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Converts a Java object to its JSON string representation.
     *
     * @param object The object to serialize.
     * @return A JSON string, or null if an error occurs.
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            log.error("Failed to serialize object to JSON: {}", object, e);
            return null;
        }
    }

    /**
     * Converts a JSON string to an object of the specified class.
     *
     * @param json  The JSON string to deserialize.
     * @param clazz The class of the target object.
     * @return An object of the specified class, or null if an error occurs.
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("Failed to deserialize JSON to object of class {}: {}", clazz.getSimpleName(), json, e);
            return null;
        }
    }

    /**
     * Parses a JSON string into a JsonNode tree model.
     * Essential for handling jsonb fields or dynamic JSON structures.
     *
     * @param json The JSON string.
     * @return A JsonNode object, or null if parsing fails.
     */
    public static JsonNode stringToJsonNode(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            log.error("Failed to parse string to JsonNode: {}", json, e);
            return null;
        }
    }

    /**
     * Converts any Java object into its JsonNode equivalent.
     *
     * @param object The object to convert.
     * @return A JsonNode representation of the object, or null on failure.
     */
    public static JsonNode objectToJsonNode(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return objectMapper.valueToTree(object);
        } catch (IllegalArgumentException e) {
            log.error("Failed to convert object to JsonNode: {}", object, e);
            return null;
        }
    }

    /**
     * Converts a JsonNode tree back into a compact JSON string.
     *
     * @param jsonNode The JsonNode to serialize.
     * @return A JSON string, or null on failure.
     */
    public static String jsonNodeToString(JsonNode jsonNode) {
        if (jsonNode == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            log.error("Failed to serialize JsonNode to string: {}", jsonNode, e);
            return null;
        }
    }

    /**
     * Converts a JsonNode tree into a strongly-typed Java object (POJO).
     *
     * @param jsonNode The JsonNode to convert.
     * @param clazz    The target class.
     * @return An object of the specified class, or null on failure.
     */
    public static <T> T jsonNodeToObject(JsonNode jsonNode, Class<T> clazz) {
        if (jsonNode == null) {
            return null;
        }
        try {
            return objectMapper.treeToValue(jsonNode, clazz);
        } catch (Exception e) {
            log.error("Failed to convert JsonNode to object of class {}: {}", clazz.getSimpleName(), jsonNode, e);
            return null;
        }
    }
}