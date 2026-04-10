package com.example.volante.dandelion.dto.cjson;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CjsonPayoutRequest {

    private Header header;
    private PaymentData paymentData;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header {
        private String msgTp;
        private String correlationId;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PaymentData {
        private List<TxInf> txInf;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TxInf {
        // ── Core identifiers ──────────────────────────────────────────────
        private String instrId;
        private String endToEndId;
        private String uetr;
        private String pymtRef;
        private String pymtInfId;
        private String msgId;
        private String cartridgeCode;
        private String apiType;

        // ── Dates / times ─────────────────────────────────────────────────
        private String valDt;
        private String prcsngDt;
        private String eventDtTm;
        private String sysCreDtTm;

        // ── Amounts ───────────────────────────────────────────────────────
        private BigDecimal pymtAmt;
        private String pymtAmtCcy;
        private BigDecimal crPymtAmt;
        private String crPymtAmtCcy;

        // ── Debtor (sender) ───────────────────────────────────────────────
        private String dbtrNm;
        private String dbtrPstlAdrStrtNm;
        private String dbtrPstlAdrPstCd;
        private String dbtrPstlAdrTwnNm;
        private String dbtrPstlAdrCtry;
        private String dbtrPstlAdrAdrLine1;
        private String dbtrPstlAdrCtrySubDvsn;
        private String dbtrCtctEmailAdr;
        private String dbtrCtctMobNb;
        private String dbtrAcctIban;
        private String dbtrCrctMobNb;

        // ── Debtor agent ──────────────────────────────────────────────────
        private String dbtrAgtBic;
        private String dbtrAgtNm;
        private String dbtrAgtPstlAdrCtry;
        private String dbtrAgtLei;
        private String dbtrAgtPstlAdrAdrLine1;
        private String dbtrAgtPstlAdrPstCd;
        private String dbtrAgtPstlAdrTwnNm;
        private String dbtrAgtPstlAdrCtrySubDvsn;

        // ── Creditor (beneficiary) ────────────────────────────────────────
        private String cdtrNm;
        private String cdtrPstlAdrStrtNm;
        private String cdtrPstlAdrPstCd;
        private String cdtrPstlAdrTwnNm;
        private String cdtrPstlAdrCtry;
        private String cdtrPstlAdrAdrLine1;
        private String cdtrPstlAdrCtrySubDvsn;
        private String cdtrCtctEmailAdr;
        private String cdtrCtctMobNb;
        private String cdtrCtryOfRes;
        private String cdtrAcctIban;
        private String cdtrAcctOthrId;
        private String cdtrAcctCcy;
        private String cdtrAcctNm;
        private String cdtrPrvtIdBirthDt;
        private String cdtrPrvtIdCtryOfBirth;

        // ── Creditor agent ────────────────────────────────────────────────
        private String cdtrAgtBic;
        private String cdtrAgtNm;
        private String cdtrAgtPstlAdrCtry;
        private String cdtrOrgIdBic;
        private String cdtrOrgIdLei;
        private String cdtrOrgIdOthrId;

        // ── Dandelion-specific ────────────────────────────────────────────
        private Integer productId;
        private String orderTime;
        private Integer deliveryMethod;
        private String transferReasonID;
        private String custPaymentMethod;
        private String agentCustID;
        private Integer custTypeID;
        private Integer beneTypeID;
        private String bankRoutingCode;
        private String unitaryType;
        private Integer bankDepositBankID;
        private String purpCd;
        private List<String> rmtInfUstrd;
        private String initgPtyNm;
        private Long fxQuoteId;
        private String eventDescription;
    }
}
