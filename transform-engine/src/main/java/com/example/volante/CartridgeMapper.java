package com.example.volante;

/**
 * Core contract for all transformation mappers.
 *
 * <p>Implement this interface for every vendor/API combination you need to support.
 * The library is completely blind to what S and T are -- it just executes map().
 *
 * <p>Examples:
 * <ul>
 *   <li>CjsonPayoutRequest  -> DandelionBankAccountRequest  (forward)</li>
 *   <li>DandelionApiResponse -> CjsonPayoutRequest          (reverse)</li>
 *   <li>CjsonPayoutRequest  -> VisaAccountPayoutRequest     (forward)</li>
 * </ul>
 *
 * @param <S> source type
 * @param <T> target type
 */
public interface CartridgeMapper<S, T> {

    /**
     * Transform the source object into the target type.
     *
     * @param source the input DTO (must not be null)
     * @return populated target DTO
     */
    T map(S source);
}
