package com.example.volante;

/**
 * Library entry point for all transformations.
 *
 * <p>This class is the only thing a consumer needs to call. It is framework-agnostic
 * (no Spring, no annotations) so it can be used in any Java project.
 *
 * <p>Usage:
 * <pre>
 *   VolanteMappingService volante = new VolanteMappingService();
 *
 *   // Forward: CJSON -> Vendor API
 *   DandelionRequest apiDto = volante.transform(cjson, new DandelionCjsonToApiMapper());
 *
 *   // Reverse: Vendor Response -> CJSON
 *   CjsonPayoutRequest cjson = volante.transform(apiResponse, new DandelionResponseToCjsonMapper());
 * </pre>
 *
 * <p>In Spring projects, declare this as a @Bean once and inject it everywhere.
 */
public final class VolanteMappingService {

    /**
     * Execute the given mapper to transform source into the target type.
     *
     * @param source the input DTO
     * @param mapper the mapper that knows how to convert S into T
     * @param <S>    source type
     * @param <T>    target type
     * @return the populated target DTO
     * @throws IllegalArgumentException if source or mapper is null
     */
    public <S, T> T transform(S source, CartridgeMapper<S, T> mapper) {
        if (source == null)  throw new IllegalArgumentException("source must not be null");
        if (mapper == null)  throw new IllegalArgumentException("mapper must not be null");
        return mapper.map(source);
    }
}
