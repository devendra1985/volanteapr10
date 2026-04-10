package com.example.volante;

import java.util.List;

/**
 * Declares one field-level mapping: a source JSON-path, a target JSON-path,
 * an optional built-in transform name, and optional arguments for that transform.
 *
 * <p>Instances are typically declared as {@code static final} constants inside
 * a generated (or hand-written) {@link CartridgeMapper} and passed to
 * {@link TemplateMapper#apply}.
 */
public final class MappingRule {

    private final String source;
    private final String target;
    private final String transform;
    private final List<String> transformArgs;

    public MappingRule(String source, String target, String transform, List<String> transformArgs) {
        if (source == null || source.isBlank()) throw new IllegalArgumentException("source must not be blank");
        if (target == null || target.isBlank()) throw new IllegalArgumentException("target must not be blank");
        this.source        = source;
        this.target        = target;
        this.transform     = transform;
        this.transformArgs = (transformArgs != null) ? List.copyOf(transformArgs) : List.of();
    }

    /** Convenience factory for rules without a transform. */
    public static MappingRule of(String source, String target) {
        return new MappingRule(source, target, null, null);
    }

    /** Convenience factory for rules with a named transform + argument paths. */
    public static MappingRule of(String source, String target, String transform, List<String> transformArgs) {
        return new MappingRule(source, target, transform, transformArgs);
    }

    public String getSource()              { return source; }
    public String getTarget()              { return target; }
    public String getTransform()           { return transform; }
    public List<String> getTransformArgs() { return transformArgs; }
}
