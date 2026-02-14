package com.bidforsure.tools.smsGateway;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendContactMail(String formName,
                                String userName,
                                String userEmail,
                                String userPhone,
                                String userstate,
                                String message) throws MessagingException {

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

        helper.setTo("mr.vishalkiroriwal@gmail.com");

        helper.setSubject(formName);

        helper.setReplyTo(userEmail);

        helper.setText(buildHtmlTemplate(
                formName,
                userName,
                userEmail,
                userPhone,
                userstate,
                message
        ), true);

        mailSender.send(mimeMessage);
    }

    private String buildHtmlTemplate(String formName,
                                     String userName,
                                     String userEmail,
                                     String userPhone,
                                     String userstate,
                                     String message) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,sans-serif;background:#f4f6f9;padding:20px;">
                
                    <table width="600" align="center" 
                           style="background:#ffffff;padding:25px;border-radius:8px;">
                
                        <tr>
                            <td align="center">
                               <h2 style="color:#2c3e50;margin-bottom:5px;">
                                   %s
                               </h2>
                                <p style="color:#7f8c8d;font-size:14px;">
                                    A new form submission has been received.
                                </p>
                            </td>
                        </tr>
                
                        <tr><td><hr/></td></tr>
                
                        <tr>
                            <td>
                                <h3>Contact Details</h3>
                                <p><strong>Name: </strong> %s</p>
                                <p><strong>Email: </strong> %s</p>
                                <p><strong>Phone: </strong> %s</p>
                                <p><strong>State: </strong> %s</p>
                            </td>
                        </tr>
                
                        <tr><td><hr/></td></tr>
                
                        <tr>
                            <td>
                                <h3>Message</h3>
                                <p style="white-space:pre-line;">%s</p>
                            </td>
                        </tr>
                
                        <tr><td><hr/></td></tr>
                
                        <tr>
                            <td style="font-size:13px;color:#7f8c8d;">
                                <p><strong>Submitted At:</strong> %s</p>
                            </td>
                        </tr>
                
                        <tr>
                            <td style="font-size:12px;color:#95a5a6;text-align:center;padding-top:20px;">
                                This is an automated system email.
                            </td>
                        </tr>
                
                    </table>
                
                </body>
                </html>
                """.formatted(
                formName,
                userName,
                userEmail,
                userPhone,
                userstate,
                message,
                LocalDateTime.now()
        );
    }
}
