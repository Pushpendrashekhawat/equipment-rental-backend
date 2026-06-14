package com.bidforsure.tools.whatsapp;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "meta.whatsapp")
public class WhatsAppProperties {

    private String apiUrl;
    private String phoneNumberId;
    private String accessToken;
    private String otpTemplateName;
    private String otpTemplateLanguage;

    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }

    public String getPhoneNumberId() { return phoneNumberId; }
    public void setPhoneNumberId(String phoneNumberId) { this.phoneNumberId = phoneNumberId; }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getOtpTemplateName() { return otpTemplateName; }
    public void setOtpTemplateName(String otpTemplateName) { this.otpTemplateName = otpTemplateName; }

    public String getOtpTemplateLanguage() { return otpTemplateLanguage; }
    public void setOtpTemplateLanguage(String otpTemplateLanguage) { this.otpTemplateLanguage = otpTemplateLanguage; }
}
