package com.example.volante.dandelion.mapper;

import com.example.volante.CartridgeMapper;
import com.example.volante.MappingRule;
import com.example.volante.TemplateMapper;
import com.example.volante.dandelion.dto.dandelion.DandelionApiResponse;
import com.example.volante.dandelion.dto.cjson.CjsonPayoutRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** [AUTO-GENERATED] DO NOT EDIT. Source template: DANDELION_RESPONSE_TO_CJSON.json */
@Component
public class DandelionResponseToCjsonMapper
        implements CartridgeMapper<DandelionApiResponse, CjsonPayoutRequest> {

    @Autowired
    private TemplateMapper templateMapper;

    private static final List<MappingRule> RULES = List.of(
        MappingRule.of("Response.SCOrderNo", "paymentData.txInf[0].instrId"),
        MappingRule.of("Response.PCOrderNo", "paymentData.txInf[0].endToEndId"),
        MappingRule.of("Response.PIN", "paymentData.txInf[0].uetr"),
        MappingRule.of("Response.ProcessDate", "paymentData.txInf[0].prcsngDt"),
        MappingRule.of("Response.ProcessTime", "paymentData.txInf[0].eventDtTm"),
        MappingRule.of("Response.NotificationCode", "paymentData.txInf[0].pymtRef"),
        MappingRule.of("Response.NotificationDesc", "paymentData.txInf[0].eventDescription")
    );

    @Override
    public CjsonPayoutRequest map(DandelionApiResponse source) {
        return templateMapper.apply(source, CjsonPayoutRequest.class, RULES);
    }
}
