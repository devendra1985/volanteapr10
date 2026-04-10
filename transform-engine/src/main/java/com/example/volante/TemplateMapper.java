package com.example.volante;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;

/**
 * Engine-level service that executes a list of {@link MappingRule}s against a source
 * object and produces a populated target object — entirely via Jackson's tree model.
 *
 * <h3>How it works</h3>
 * <ol>
 *   <li>Serialise the source POJO to a {@link JsonNode} tree (respects {@code @JsonProperty}
 *       annotations, so PascalCase API DTOs produce PascalCase JSON keys).</li>
 *   <li>For each rule: read the value at the <em>source</em> dot-path, then write it at
 *       the <em>target</em> dot-path — building intermediate objects and arrays as needed.</li>
 *   <li>Deserialise the constructed target tree into the requested target class
 *       ({@code objectMapper.convertValue}) — again honouring {@code @JsonProperty}.</li>
 * </ol>
 *
 * <p>Paths use dot notation with optional array indices: {@code paymentData.txInf[0].valDt}.
 *
 * <p>Built-in transform: {@code "firstNonBlank"} — iterates {@code transformArgs} (each a
 * full source path) and returns the first non-blank value found.
 */
public final class TemplateMapper {

    private final ObjectMapper objectMapper;

    public TemplateMapper(ObjectMapper objectMapper) {
        if (objectMapper == null) throw new IllegalArgumentException("objectMapper must not be null");
        this.objectMapper = objectMapper;
    }

    /**
     * Apply {@code rules} to {@code source} and return a new instance of {@code targetClass}.
     *
     * @param <S>         source type
     * @param <T>         target type
     * @param source      non-null source object
     * @param targetClass target class (must be Jackson-deserializable)
     * @param rules       ordered list of field mapping rules
     * @return fully populated target instance
     */
    public <S, T> T apply(S source, Class<T> targetClass, List<MappingRule> rules) {
        if (source      == null) throw new IllegalArgumentException("source must not be null");
        if (targetClass == null) throw new IllegalArgumentException("targetClass must not be null");
        if (rules       == null || rules.isEmpty()) return objectMapper.convertValue(objectMapper.createObjectNode(), targetClass);

        JsonNode   sourceNode = objectMapper.valueToTree(source);
        ObjectNode targetNode = objectMapper.createObjectNode();

        for (MappingRule rule : rules) {
            JsonNode value = resolveValue(sourceNode, rule);
            if (value != null && !value.isNull() && !value.isMissingNode()) {
                writePath(targetNode, rule.getTarget(), value);
            }
        }

        return objectMapper.convertValue(targetNode, targetClass);
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private JsonNode resolveValue(JsonNode sourceNode, MappingRule rule) {
        if ("firstNonBlank".equals(rule.getTransform()) && !rule.getTransformArgs().isEmpty()) {
            for (String argPath : rule.getTransformArgs()) {
                JsonNode v = readPath(sourceNode, argPath);
                if (v != null && !v.isNull() && !v.isMissingNode() && !v.asText().isBlank()) {
                    return v;
                }
            }
            return null;
        }
        return readPath(sourceNode, rule.getSource());
    }

    /**
     * Convert dot-path (with optional {@code [n]} array indices) to a Jackson JsonPointer
     * and read the value from {@code node}.
     *
     * <p>Example: {@code "paymentData.txInf[0].valDt"} → {@code /paymentData/txInf/0/valDt}
     */
    private JsonNode readPath(JsonNode node, String path) {
        // "foo.bar[0].baz" → "/foo/bar/0/baz"
        String pointer = "/" + path
                .replace(".", "/")
                .replaceAll("\\[(\\d+)]", "/$1");
        JsonNode result = node.at(pointer);
        return result.isMissingNode() ? null : result;
    }

    /**
     * Write {@code value} into {@code root} at the given dot-path, creating intermediate
     * {@link ObjectNode}s and {@link ArrayNode}s as necessary.
     */
    private void writePath(ObjectNode root, String path, JsonNode value) {
        String[]   parts   = path.split("\\.");
        ObjectNode current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            current = getOrCreateObjectChild(current, parts[i]);
        }

        String lastPart = parts[parts.length - 1];
        if (lastPart.contains("[")) {
            // e.g. "items[0]" as last segment (uncommon but handled)
            String fieldName = lastPart.substring(0, lastPart.indexOf('['));
            current.set(fieldName, value);
        } else {
            current.set(lastPart, value);
        }
    }

    /**
     * Navigate one path segment, which may contain an array index like {@code "txInf[0]"}.
     */
    private ObjectNode getOrCreateObjectChild(ObjectNode parent, String segment) {
        if (!segment.contains("[")) {
            if (!parent.has(segment) || !parent.get(segment).isObject()) {
                parent.set(segment, objectMapper.createObjectNode());
            }
            return (ObjectNode) parent.get(segment);
        }

        // segment is e.g. "txInf[0]"
        String fieldName = segment.substring(0, segment.indexOf('['));
        int    index     = Integer.parseInt(segment.substring(segment.indexOf('[') + 1, segment.indexOf(']')));

        if (!parent.has(fieldName) || !parent.get(fieldName).isArray()) {
            parent.set(fieldName, objectMapper.createArrayNode());
        }
        ArrayNode arr = (ArrayNode) parent.get(fieldName);
        while (arr.size() <= index) {
            arr.add(objectMapper.createObjectNode());
        }
        return (ObjectNode) arr.get(index);
    }
}
