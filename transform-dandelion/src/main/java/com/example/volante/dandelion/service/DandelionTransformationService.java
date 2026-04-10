package com.example.volante.dandelion.service;

import com.example.volante.VolanteMappingService;
import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest;
import com.example.volante.dandelion.dto.dandelion.DandelionApiResponse;
import com.example.volante.dandelion.dto.dandelion.DandelionPayoutRequest;
import com.example.volante.dandelion.mapper.DandelionCjsonToApiMapper;
import com.example.volante.dandelion.mapper.DandelionResponseToCjsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Direct Java service for Dandelion transformations.
 *
 * Inject this service wherever transformation is needed —
 * Camel processor, batch job, Kafka consumer, another service, etc.
 *
 * <pre>
 *   transformToApi(CjsonPayoutRequest)   →  DandelionPayoutRequest
 *   transformToCjson(DandelionApiResponse) →  CjsonPayoutRequest
 * </pre>
 *
 * The volante-engine lib is the single call: {@code volante.transform(source, mapper)}.
 * It knows nothing about Dandelion — all mapping knowledge lives in the JSON templates.
 */
@Slf4j
@Service
public class DandelionTransformationService {

    private final VolanteMappingService         volante;
    private final DandelionCjsonToApiMapper     cjsonToApiMapper;
    private final DandelionResponseToCjsonMapper responseToCjsonMapper;

    public DandelionTransformationService(VolanteMappingService volante,
                                          DandelionCjsonToApiMapper cjsonToApiMapper,
                                          DandelionResponseToCjsonMapper responseToCjsonMapper) {
        this.volante               = volante;
        this.cjsonToApiMapper      = cjsonToApiMapper;
        this.responseToCjsonMapper = responseToCjsonMapper;
    }

    /**
     * Forward transformation: CJSON → Dandelion API Request.
     *
     * @param cjson enriched internal CJSON payload (must not be null)
     * @return fully populated {@link DandelionPayoutRequest} ready to send to Dandelion API
     */
    public DandelionPayoutRequest transformToApi(CjsonPayoutRequest cjson) {
        if (cjson == null) throw new IllegalArgumentException("cjson must not be null");
        log.debug("transformToApi: instrId={}", extractInstrId(cjson));
        DandelionPayoutRequest result = volante.transform(cjson, cjsonToApiMapper);
        log.debug("transformToApi complete: orderNo={}", extractOrderNo(result));
        return result;
    }

    /**
     * Reverse transformation: Dandelion API Response → CJSON.
     *
     * @param response Dandelion API response (must not be null)
     * @return {@link CjsonPayoutRequest} populated with response fields
     */
    public CjsonPayoutRequest transformToCjson(DandelionApiResponse response) {
        if (response == null) throw new IllegalArgumentException("response must not be null");
        log.debug("transformToCjson: scOrderNo={}", extractScOrderNo(response));
        CjsonPayoutRequest result = volante.transform(response, responseToCjsonMapper);
        log.debug("transformToCjson complete: instrId={}", extractInstrId(result));
        return result;
    }

    // ── private log helpers (null-safe) ─────────────────────────────────────

    private static String extractInstrId(CjsonPayoutRequest c) {
        try { return c.getPaymentData().getTxInf().get(0).getInstrId(); } catch (Exception e) { return "?"; }
    }

    private static String extractOrderNo(DandelionPayoutRequest d) {
        try { return d.getTransaction().getOrderNo(); } catch (Exception e) { return "?"; }
    }

    private static String extractScOrderNo(DandelionApiResponse r) {
        try { return r.getResponse().getScOrderNo(); } catch (Exception e) { return "?"; }
    }
}
