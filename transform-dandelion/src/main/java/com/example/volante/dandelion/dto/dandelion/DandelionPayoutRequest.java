package com.example.volante.dandelion.dto.dandelion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DandelionPayoutRequest {

    @JsonProperty("ProductID")    private Integer productId;
    @JsonProperty("Transaction")  private Transaction transaction;
    @JsonProperty("Quotation")    private Quotation quotation;
    @JsonProperty("Customer")     private Customer customer;
    @JsonProperty("Beneficiary")  private Beneficiary beneficiary;
    @JsonProperty("PayoutPartner") private PayoutPartner payoutPartner;
    @JsonProperty("DebtorAgent")  private DebtorAgent debtorAgent;
    @JsonProperty("SendingPartner") private SendingPartner sendingPartner;

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Transaction {
        @JsonProperty("OrderDate")        private String orderDate;
        @JsonProperty("OrderTime")        private String orderTime;
        @JsonProperty("OrderNo")          private String orderNo;
        @JsonProperty("CountryFrom")      private String countryFrom;
        @JsonProperty("CountryTo")        private String countryTo;
        @JsonProperty("DeliveryMethod")   private Integer deliveryMethod;
        @JsonProperty("TransferReasonID") private String transferReasonID;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Quotation {
        @JsonProperty("PaymentCurrency") private String paymentCurrency;
        @JsonProperty("PaymentAmount")   private BigDecimal paymentAmount;
        @JsonProperty("BeneCurrency")    private String beneCurrency;
        @JsonProperty("BeneAmount")      private BigDecimal beneAmount;
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Customer {
        @JsonProperty("RiaInformation")    private RiaInformation riaInformation;
        @JsonProperty("EntityInformation") private EntityInformation entityInformation;
        @JsonProperty("Residence")         private Residence residence;
        @JsonProperty("ContactDetails")    private ContactDetails contactDetails;
        @JsonProperty("PostalAddress")     private PostalAddress postalAddress;

        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RiaInformation {
            @JsonProperty("CustTypeID")        private Integer custTypeID;
            @JsonProperty("CustPaymentMethod") private String custPaymentMethod;
            @JsonProperty("AgentCustID")       private String agentCustID;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class EntityInformation {
            @JsonProperty("CustEntityName") private String custEntityName;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Residence {
            @JsonProperty("CustCountryofResidence") private String custCountryofResidence;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ContactDetails {
            @JsonProperty("CustCellCountryCode") private String custCellCountryCode;
            @JsonProperty("CustCellNo")          private String custCellNo;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PostalAddress {
            @JsonProperty("CustAddress1") private String custAddress1;
            @JsonProperty("CustState")    private String custState;
        }
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Beneficiary {
        @JsonProperty("RiaInformation")      private RiaInformation riaInformation;
        @JsonProperty("PersonalInformation") private PersonalInformation personalInformation;
        @JsonProperty("EntityInformation")   private EntityInformation entityInformation;
        @JsonProperty("IdentityDocument")    private IdentityDocument identityDocument;
        @JsonProperty("Residence")           private Residence residence;
        @JsonProperty("ContactDetails")      private ContactDetails contactDetails;
        @JsonProperty("BankAccount")         private BankAccount bankAccount;
        @JsonProperty("PostalAddress")       private PostalAddress postalAddress;

        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RiaInformation {
            @JsonProperty("BeneTypeID") private Integer beneTypeID;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PersonalInformation {
            @JsonProperty("BeneDateofBirth")    private String beneDateofBirth;
            @JsonProperty("BeneCountryofBirth") private String beneCountryofBirth;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class EntityInformation {
            @JsonProperty("BeneEntityName") private String beneEntityName;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class IdentityDocument {
            @JsonProperty("BeneIDNo") private String beneIDNo;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Residence {
            @JsonProperty("BeneCountry") private String beneCountry;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class ContactDetails {
            @JsonProperty("BeneCellNo") private String beneCellNo;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class BankAccount {
            @JsonProperty("AccountNo")       private String accountNo;
            @JsonProperty("BankRoutingCode") private String bankRoutingCode;
            @JsonProperty("BIC_SWIFT")       private String bicSwift;
            @JsonProperty("IBAN")            private String iban;
            @JsonProperty("UnitaryType")     private String unitaryType;
        }
        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PostalAddress {
            @JsonProperty("BeneAddress1") private String beneAddress1;
            @JsonProperty("BeneState")    private String beneState;
        }
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PayoutPartner {
        @JsonProperty("BankDeposit") private BankDeposit bankDeposit;

        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class BankDeposit {
            @JsonProperty("BankID") private Integer bankID;
        }
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DebtorAgent {
        @JsonProperty("PostalAddress") private PostalAddress postalAddress;
        @JsonProperty("LEI")           private String lei;

        @Data @JsonIgnoreProperties(ignoreUnknown = true)
        public static class PostalAddress {
            @JsonProperty("Address1") private String address1;
            @JsonProperty("PostCode") private String postCode;
            @JsonProperty("TownName") private String townName;
            @JsonProperty("State")    private String state;
            @JsonProperty("Country")  private String country;
        }
    }

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SendingPartner {
        @JsonProperty("BIC") private String bic;
    }
}
