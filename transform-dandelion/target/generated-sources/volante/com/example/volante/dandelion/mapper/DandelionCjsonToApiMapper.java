package com.example.volante.dandelion.mapper;

import com.example.volante.CartridgeMapper;
import com.example.volante.MappingRule;
import com.example.volante.TemplateMapper;
import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest;
import com.example.volante.dandelion.dto.dandelion.DandelionPayoutRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** [AUTO-GENERATED] DO NOT EDIT. Source template: DANDELION_CJSON_TO_API.json */
@Component
public class DandelionCjsonToApiMapper
        implements CartridgeMapper<CjsonPayoutRequest, DandelionPayoutRequest> {

    @Autowired
    private TemplateMapper templateMapper;

    private static final List<MappingRule> RULES = List.of(
        MappingRule.of("paymentData.txInf[0].productId", "ProductID"),
        MappingRule.of("paymentData.txInf[0].valDt", "Transaction.OrderDate"),
        MappingRule.of("paymentData.txInf[0].orderTime", "Transaction.OrderTime"),
        MappingRule.of("paymentData.txInf[0].instrId", "Transaction.OrderNo"),
        MappingRule.of("paymentData.txInf[0].cdtrAgtPstlAdrCtry", "Transaction.CountryFrom"),
        MappingRule.of("paymentData.txInf[0].dbtrPstlAdrCtry", "Transaction.CountryTo"),
        MappingRule.of("paymentData.txInf[0].deliveryMethod", "Transaction.DeliveryMethod"),
        MappingRule.of("paymentData.txInf[0].transferReasonID", "Transaction.TransferReasonID"),
        MappingRule.of("paymentData.txInf[0].pymtAmtCcy", "Quotation.PaymentCurrency"),
        MappingRule.of("paymentData.txInf[0].pymtAmt", "Quotation.PaymentAmount"),
        MappingRule.of("paymentData.txInf[0].pymtAmtCcy", "Quotation.BeneCurrency"),
        MappingRule.of("paymentData.txInf[0].pymtAmt", "Quotation.BeneAmount"),
        MappingRule.of("paymentData.txInf[0].custTypeID", "Customer.RiaInformation.CustTypeID"),
        MappingRule.of("paymentData.txInf[0].custPaymentMethod", "Customer.RiaInformation.CustPaymentMethod"),
        MappingRule.of("paymentData.txInf[0].agentCustID", "Customer.RiaInformation.AgentCustID"),
        MappingRule.of("paymentData.txInf[0].dbtrNm", "Customer.EntityInformation.CustEntityName"),
        MappingRule.of("paymentData.txInf[0].dbtrPstlAdrCtry", "Customer.Residence.CustCountryofResidence"),
        MappingRule.of("paymentData.txInf[0].dbtrCrctMobNb", "Customer.ContactDetails.CustCellCountryCode"),
        MappingRule.of("paymentData.txInf[0].dbtrCrctMobNb", "Customer.ContactDetails.CustCellNo"),
        MappingRule.of("paymentData.txInf[0].dbtrPstlAdrAdrLine1", "Customer.PostalAddress.CustAddress1"),
        MappingRule.of("paymentData.txInf[0].dbtrPstlAdrCtrySubDvsn", "Customer.PostalAddress.CustState"),
        MappingRule.of("paymentData.txInf[0].beneTypeID", "Beneficiary.RiaInformation.BeneTypeID"),
        MappingRule.of("paymentData.txInf[0].cdtrPrvtIdBirthDt", "Beneficiary.PersonalInformation.BeneDateofBirth"),
        MappingRule.of("paymentData.txInf[0].cdtrPrvtIdCtryOfBirth", "Beneficiary.PersonalInformation.BeneCountryofBirth"),
        MappingRule.of("paymentData.txInf[0].cdtrNm", "Beneficiary.EntityInformation.BeneEntityName"),
        MappingRule.of("paymentData.txInf[0].cdtrOrgIdBic", "Beneficiary.IdentityDocument.BeneIDNo",
                "firstNonBlank", List.of("paymentData.txInf[0].cdtrOrgIdBic", "paymentData.txInf[0].cdtrOrgIdLei", "paymentData.txInf[0].cdtrOrgIdOthrId")),
        MappingRule.of("paymentData.txInf[0].cdtrPstlAdrCtry", "Beneficiary.Residence.BeneCountry"),
        MappingRule.of("paymentData.txInf[0].cdtrCtctMobNb", "Beneficiary.ContactDetails.BeneCellNo"),
        MappingRule.of("paymentData.txInf[0].cdtrAcctOthrId", "Beneficiary.BankAccount.AccountNo"),
        MappingRule.of("paymentData.txInf[0].bankRoutingCode", "Beneficiary.BankAccount.BankRoutingCode"),
        MappingRule.of("paymentData.txInf[0].cdtrAgtBic", "Beneficiary.BankAccount.BIC_SWIFT"),
        MappingRule.of("paymentData.txInf[0].cdtrAcctIban", "Beneficiary.BankAccount.IBAN"),
        MappingRule.of("paymentData.txInf[0].unitaryType", "Beneficiary.BankAccount.UnitaryType"),
        MappingRule.of("paymentData.txInf[0].cdtrPstlAdrAdrLine1", "Beneficiary.PostalAddress.BeneAddress1"),
        MappingRule.of("paymentData.txInf[0].cdtrPstlAdrCtrySubDvsn", "Beneficiary.PostalAddress.BeneState"),
        MappingRule.of("paymentData.txInf[0].bankDepositBankID", "PayoutPartner.BankDeposit.BankID"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtLei", "DebtorAgent.LEI"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtPstlAdrAdrLine1", "DebtorAgent.PostalAddress.Address1"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtPstlAdrPstCd", "DebtorAgent.PostalAddress.PostCode"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtPstlAdrTwnNm", "DebtorAgent.PostalAddress.TownName"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtPstlAdrCtrySubDvsn", "DebtorAgent.PostalAddress.State"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtPstlAdrCtry", "DebtorAgent.PostalAddress.Country"),
        MappingRule.of("paymentData.txInf[0].dbtrAgtBic", "SendingPartner.BIC")
    );

    @Override
    public DandelionPayoutRequest map(CjsonPayoutRequest source) {
        return templateMapper.apply(source, DandelionPayoutRequest.class, RULES);
    }
}
