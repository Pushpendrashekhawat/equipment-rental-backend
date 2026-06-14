package com.bidforsure.tools.whatsapp;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class WhatsAppOtpRequest {
    @JsonProperty("messaging_product")
    private String messagingProduct = "whatsapp";
    @JsonProperty("to")
    private String to;
    @JsonProperty("type")
    private String type = "template";
    @JsonProperty("template")
    private Template template;
    public WhatsAppOtpRequest(String to, String templateName, String languageCode, String otp) {
        this.to = to;
        this.template = new Template(templateName, languageCode, otp);
    }
    public static class Template {
        @JsonProperty("name")
        private String name;
        @JsonProperty("language")
        private Language language;
        @JsonProperty("components")
        private List<Component> components;
        public Template(String name, String languageCode, String otp) {
            this.name = name;
            this.language = new Language(languageCode);
            this.components = List.of(
                new BodyComponent(otp),    // {{1}} = OTP value
                new ButtonComponent(otp)   // Copy code button
            );
        }
        public String getName() { return name; }
        public Language getLanguage() { return language; }
        public List<Component> getComponents() { return components; }
    }
    public static class Language {
        @JsonProperty("code")
        private String code;
        public Language(String code) { this.code = code; }
        public String getCode() { return code; }
    }
    public static abstract class Component {
        @JsonProperty("type")
        protected String type;
        public String getType() { return type; }
    }
    // Body — carries {{1}} = OTP
    public static class BodyComponent extends Component {
        @JsonProperty("parameters")
        private List<Parameter> parameters;
        public BodyComponent(String otp) {
            this.type = "body";
            this.parameters = List.of(new Parameter(otp));
        }
        public List<Parameter> getParameters() { return parameters; }
    }
    // Copy code button — also needs OTP as payload
    public static class ButtonComponent extends Component {
        @JsonProperty("sub_type")
        private String subType = "url";
        @JsonProperty("index")
        private String index = "0";
        @JsonProperty("parameters")
        private List<ButtonParameter> parameters;
        public ButtonComponent(String otp) {
            this.type = "button";
            this.parameters = List.of(new ButtonParameter(otp));
        }
        public String getSubType() { return subType; }
        public String getIndex() { return index; }
        public List<ButtonParameter> getParameters() { return parameters; }
    }
    public static class Parameter {
        @JsonProperty("type")
        private String type = "text";
        @JsonProperty("text")
        private String text;
        public Parameter(String text) { this.text = text; }
        public String getType() { return type; }
        public String getText() { return text; }
    }
    public static class ButtonParameter {
        @JsonProperty("type")
        private String type = "payload";
        @JsonProperty("payload")
        private String payload;
        public ButtonParameter(String otp) { this.payload = otp; }
        public String getType() { return type; }
        public String getPayload() { return payload; }
    }
    public String getMessagingProduct() { return messagingProduct; }
    public String getTo() { return to; }
    public String getType() { return type; }
    public Template getTemplate() { return template; }
}
