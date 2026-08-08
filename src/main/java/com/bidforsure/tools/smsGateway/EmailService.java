package com.bidforsure.tools.smsGateway;

import jakarta.mail.internet.MimeMessage;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Getter
    @Value("${app.mail.adminMail}")
    private String adminEmail;

    @Getter
    @Value("${app.mail.salesMail}")
    private String salesEmail;

    @Getter
    @Value("${app.mail.supportMail}")
    private String supportEmail;

    public EmailService(JavaMailSenderImpl mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public boolean sendMail(String toEmail, String subject, String templateName, Map<String, Object> variables, String replyTo) {
        try {
            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = templateEngine.process(templateName, context);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(adminEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            if (replyTo!=null && !replyTo.isBlank()) {
                helper.setReplyTo(replyTo);
            }
            helper.setText(htmlContent, true);
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            log.error("SMTP Configuration or Mail error: {}", e.getMessage());
            return false;
        }
    }
}
