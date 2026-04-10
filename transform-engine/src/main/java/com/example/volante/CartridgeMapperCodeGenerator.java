package com.example.volante;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Build-time code generator that reads declarative JSON mapping templates and emits
 * type-safe {@link CartridgeMapper} Java source files.
 *
 * <h3>Usage (Maven exec-maven-plugin)</h3>
 * <pre>
 *   mainClass  = com.example.volante.CartridgeMapperCodeGenerator
 *   argument 1 = ${project.basedir}/src/main/mapping-templates   (input dir)
 *   argument 2 = ${project.build.directory}/generated-sources/volante  (output dir)
 * </pre>
 *
 * <h3>Template JSON schema</h3>
 * <pre>{@code
 * {
 *   "templateKey"   : "DANDELION_CJSON_TO_API",
 *   "mapperPackage" : "com.example.volante.dandelion.mapper",
 *   "sourceClass"   : "com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest",
 *   "targetClass"   : "com.example.volante.dandelion.dto.dandelion.DandelionPayoutRequest",
 *   "mappings": [
 *     { "source": "paymentData.txInf[0].productId", "target": "ProductID" },
 *     {
 *       "source": "paymentData.txInf[0].cdtrOrgIdBic",
 *       "target": "Beneficiary.IdentityDocument.BeneIDNo",
 *       "transform": "firstNonBlank",
 *       "transformArgs": [
 *         "paymentData.txInf[0].cdtrOrgIdBic",
 *         "paymentData.txInf[0].cdtrOrgIdLei",
 *         "paymentData.txInf[0].cdtrOrgIdOthrId"
 *       ]
 *     }
 *   ]
 * }
 * }</pre>
 *
 * <p>The generated mapper is a Spring {@code @Component} that autowires
 * {@link TemplateMapper} and delegates {@code map(source)} to it with its static
 * {@code RULES} list.
 */
public final class CartridgeMapperCodeGenerator {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: CartridgeMapperCodeGenerator <templateDir> <outputDir>");
            System.exit(1);
        }

        File templateDir = new File(args[0]);
        String outputDir = args[1];

        if (!templateDir.exists() || !templateDir.isDirectory()) {
            System.err.printf("[CodeGen] Template directory not found: %s%n", templateDir.getAbsolutePath());
            System.exit(1);
        }

        File[] templates = templateDir.listFiles((d, n) -> n.endsWith(".json"));
        if (templates == null || templates.length == 0) {
            System.out.printf("[CodeGen] No .json templates found in %s%n", templateDir.getAbsolutePath());
            return;
        }

        for (File templateFile : templates) {
            Map<String, Object> template =
                    MAPPER.readValue(templateFile, new TypeReference<>() {});
            generateMapper(template, outputDir, templateFile.getName());
        }
    }

    // ── generation ──────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static void generateMapper(Map<String, Object> template, String outputDir, String fileName)
            throws Exception {

        String templateKey   = required(template, "templateKey",   fileName);
        String mapperPackage = required(template, "mapperPackage",  fileName);
        String sourceClass   = required(template, "sourceClass",    fileName);
        String targetClass   = required(template, "targetClass",    fileName);

        List<Map<String, Object>> mappings =
                (List<Map<String, Object>>) template.get("mappings");
        if (mappings == null || mappings.isEmpty()) {
            System.err.printf("[CodeGen] WARNING: no mappings in %s — skipping%n", fileName);
            return;
        }

        String mapperName  = toMapperClassName(templateKey);
        String sourceSimple = simpleClassName(sourceClass);
        String targetSimple = simpleClassName(targetClass);

        StringBuilder sb = new StringBuilder();

        // ── header ──
        sb.append("package ").append(mapperPackage).append(";\n\n");
        sb.append("import com.example.volante.CartridgeMapper;\n");
        sb.append("import com.example.volante.MappingRule;\n");
        sb.append("import com.example.volante.TemplateMapper;\n");
        sb.append("import ").append(sourceClass).append(";\n");
        if (!targetClass.equals(sourceClass)) {
            sb.append("import ").append(targetClass).append(";\n");
        }
        sb.append("import java.util.List;\n");
        sb.append("import org.springframework.beans.factory.annotation.Autowired;\n");
        sb.append("import org.springframework.stereotype.Component;\n");
        sb.append('\n');

        // ── class declaration ──
        sb.append("/** [AUTO-GENERATED] DO NOT EDIT. Source template: ").append(fileName).append(" */\n");
        sb.append("@Component\n");
        sb.append("public class ").append(mapperName).append('\n');
        sb.append("        implements CartridgeMapper<")
          .append(sourceSimple).append(", ").append(targetSimple).append("> {\n\n");

        // ── TemplateMapper field ──
        sb.append("    @Autowired\n");
        sb.append("    private TemplateMapper templateMapper;\n\n");

        // ── RULES list ──
        sb.append("    private static final List<MappingRule> RULES = List.of(\n");

        for (int i = 0; i < mappings.size(); i++) {
            Map<String, Object> rule = mappings.get(i);
            String src       = (String) rule.get("source");
            String tgt       = (String) rule.get("target");
            String transform = (String) rule.get("transform");
            List<String> transformArgs = (List<String>) rule.get("transformArgs");

            sb.append("        ");
            if (transform != null && transformArgs != null && !transformArgs.isEmpty()) {
                sb.append("MappingRule.of(\"").append(src).append("\", \"").append(tgt).append("\",\n");
                sb.append("                \"").append(transform).append("\", List.of(");
                for (int j = 0; j < transformArgs.size(); j++) {
                    sb.append('"').append(transformArgs.get(j)).append('"');
                    if (j < transformArgs.size() - 1) sb.append(", ");
                }
                sb.append("))");
            } else {
                sb.append("MappingRule.of(\"").append(src).append("\", \"").append(tgt).append("\")");
            }

            if (i < mappings.size() - 1) sb.append(',');
            sb.append('\n');
        }
        sb.append("    );\n\n");

        // ── map() method ──
        sb.append("    @Override\n");
        sb.append("    public ").append(targetSimple).append(" map(").append(sourceSimple).append(" source) {\n");
        sb.append("        return templateMapper.apply(source, ").append(targetSimple).append(".class, RULES);\n");
        sb.append("    }\n");
        sb.append("}\n");

        // ── write file ──
        String packagePath = mapperPackage.replace('.', '/');
        Path outputFile = Path.of(outputDir, packagePath, mapperName + ".java");
        Files.createDirectories(outputFile.getParent());
        Files.writeString(outputFile, sb.toString());
        System.out.printf("[CodeGen] Generated: %s%n", outputFile.toAbsolutePath());
    }

    // ── utilities ────────────────────────────────────────────────────────────

    /**
     * Convert a SCREAMING_SNAKE_CASE template key to a PascalCase mapper class name.
     * Example: {@code DANDELION_CJSON_TO_API} → {@code DandelionCjsonToApiMapper}
     */
    private static String toMapperClassName(String templateKey) {
        String[] words = templateKey.split("_");
        var sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            sb.append(Character.toUpperCase(w.charAt(0)));
            sb.append(w.substring(1).toLowerCase());
        }
        sb.append("Mapper");
        return sb.toString();
    }

    /** Extract the simple (unqualified) class name from a fully-qualified name. */
    private static String simpleClassName(String fqn) {
        int dot = fqn.lastIndexOf('.');
        return dot >= 0 ? fqn.substring(dot + 1) : fqn;
    }

    private static String required(Map<String, Object> map, String key, String file) {
        Object v = map.get(key);
        if (v == null || v.toString().isBlank())
            throw new IllegalArgumentException(
                    "[CodeGen] Required field '" + key + "' missing in template: " + file);
        return v.toString();
    }
}
