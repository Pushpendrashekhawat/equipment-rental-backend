package com.bidforsure.tools.smsGateway;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.adminEmail}")
    private String adminEmail;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Generic Dynamic Mail Sender
     */
    public boolean sendMail(String subject, String templateName, Map<String, Object> variables, String replyTo) {

        try {
            Context context = new Context();
            context.setVariables(variables);

            String htmlContent = templateEngine.process(templateName, context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(adminEmail);
            helper.setSubject(subject);

            if (replyTo != null && !replyTo.isBlank()) {
                helper.setReplyTo(replyTo);
            }

            helper.setText(htmlContent, true);
            mailSender.send(message);

            return true;

        } catch (Exception e) {
            // Replace with logger in production
            return false;
        }
    }

    /**
     * Existing Contact Mail (Now uses generic method internally)
     */
//    public boolean sendContactMail(String formSource, String userName, String userEmail, String userPhone, String userState) {
//
//        Map<String, Object> variables = Map.of("formSource", formSource, "name", userName, "email", userEmail, "phone", userPhone, "state", userState, "submittedAt", LocalDateTime.now());
//
//        return sendMail(adminEmail, "New Inquiry – " + formSource, "contact-email", variables, userEmail);
//    }
}
