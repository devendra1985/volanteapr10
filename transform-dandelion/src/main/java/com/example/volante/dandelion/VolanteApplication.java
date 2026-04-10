package com.example.volante.dandelion;

import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest;
import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest.PaymentData;
import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest.TxInf;
import com.example.volante.dandelion.dto.dandelion.DandelionApiResponse;
import com.example.volante.dandelion.dto.dandelion.DandelionApiResponse.ResponseDetail;
import com.example.volante.dandelion.dto.dandelion.DandelionPayoutRequest;
import com.example.volante.dandelion.service.DandelionTransformationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Volante Dandelion — no embedded web server.
 *
 * On startup the ApplicationRunner demonstrates both transformation directions:
 *   1. CjsonPayoutRequest  → DandelionPayoutRequest  (forward)
 *   2. DandelionApiResponse → CjsonPayoutRequest      (reverse)
 *
 * In production, inject DandelionTransformationService into any Spring bean
 * (Camel processor, Kafka consumer, batch job, etc.) and call:
 *   service.transformToApi(cjson)
 *   service.transformToCjson(apiResponse)
 */
@Slf4j
@SpringBootApplication
public class VolanteApplication implements ApplicationRunner {

    private final DandelionTransformationService transformationService;
    private final ObjectMapper                   objectMapper;

    public VolanteApplication(DandelionTransformationService transformationService,
                               ObjectMapper objectMapper) {
        this.transformationService = transformationService;
        this.objectMapper          = objectMapper;
    }

    public static void main(String[] args) {
        SpringApplication.run(VolanteApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("═══════════════════════════════════════════════════");
        log.info("  Volante Dandelion — Transformation Demo");
        log.info("═══════════════════════════════════════════════════");

        demoForward();
        demoReverse();

        log.info("═══════════════════════════════════════════════════");
        log.info("  Demo complete. Inject DandelionTransformationService");
        log.info("  into your processor/service to use in production.");
        log.info("═══════════════════════════════════════════════════");
    }

    // ── Demo 1: CJSON → Dandelion API Request ───────────────────────────────

    private void demoForward() throws Exception {
        log.info("--- [1] CJSON → Dandelion API Request ---");

        CjsonPayoutRequest cjson = buildSampleCjson();
        DandelionPayoutRequest result = transformationService.transformToApi(cjson);

        log.info("Input  (CJSON):\n{}", objectMapper.writeValueAsString(cjson));
        log.info("Output (Dandelion API Request):\n{}", objectMapper.writeValueAsString(result));
    }

    // ── Demo 2: Dandelion API Response → CJSON ──────────────────────────────

    private void demoReverse() throws Exception {
        log.info("--- [2] Dandelion API Response → CJSON ---");

        DandelionApiResponse response = buildSampleApiResponse();
        CjsonPayoutRequest result = transformationService.transformToCjson(response);

        log.info("Input  (Dandelion API Response):\n{}", objectMapper.writeValueAsString(response));
        log.info("Output (CJSON):\n{}", objectMapper.writeValueAsString(result));
    }

    // ── Sample data builders ─────────────────────────────────────────────────

    private static CjsonPayoutRequest buildSampleCjson() {
        TxInf t = new TxInf();
        t.setProductId(101);
        t.setInstrId("TXN-20250118");
        t.setValDt("20250118");
        t.setOrderTime("103000");
        t.setPymtAmt(new BigDecimal("500.00"));
        t.setPymtAmtCcy("USD");
        t.setDbtrNm("Rajesh Kumar");
        t.setDbtrPstlAdrCtry("IN");
        t.setDbtrCrctMobNb("+91");
        t.setCdtrNm("John Smith");
        t.setCdtrAgtPstlAdrCtry("US");
        t.setCdtrOrgIdBic("BOFAUS3N");
        t.setCdtrAgtBic("BOFAUS3N");
        t.setCdtrAcctOthrId("12345678901");
        t.setDbtrAgtBic("HDFCINBB");
        t.setDeliveryMethod(1);
        t.setTransferReasonID("FAM");

        PaymentData pd = new PaymentData();
        pd.setTxInf(List.of(t));

        CjsonPayoutRequest cjson = new CjsonPayoutRequest();
        cjson.setPaymentData(pd);
        return cjson;
    }

    private static DandelionApiResponse buildSampleApiResponse() {
        ResponseDetail detail = new ResponseDetail();
        detail.setScOrderNo("Barclays322");
        detail.setPcOrderNo("US2099311055");
        detail.setPin("ABC123XYZ");
        detail.setProcessDate("20250118");
        detail.setProcessTime("103045");
        detail.setNotificationCode("SUCCESS");
        detail.setNotificationDesc("Payment processed successfully");

        DandelionApiResponse response = new DandelionApiResponse();
        response.setResponse(detail);
        return response;
    }
}
