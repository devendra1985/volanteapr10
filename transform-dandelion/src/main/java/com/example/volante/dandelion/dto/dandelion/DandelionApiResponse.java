package com.example.volante.dandelion.dto.dandelion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DandelionApiResponse {

    @JsonProperty("Errors")   private Object errors;
    @JsonProperty("Response") private ResponseDetail response;

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResponseDetail {
        @JsonProperty("SCOrderNo")        private String scOrderNo;
        @JsonProperty("PCOrderNo")        private String pcOrderNo;
        @JsonProperty("PIN")              private String pin;
        @JsonProperty("ProcessDate")      private String processDate;
        @JsonProperty("ProcessTime")      private String processTime;
        @JsonProperty("NotificationCode") private String notificationCode;
        @JsonProperty("NotificationDesc") private String notificationDesc;
    }
}
