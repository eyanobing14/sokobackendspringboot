package com.eyano.sokobackendspringboot.auth.services;

import com.eyano.sokobackendspringboot.auth.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String sender;

    public String sendMail(User user) {
        String subject = "Verify Your Email - Survivor";
        String senderName = "Survivor Team";
        String mailContent = "<html><body>";
        mailContent += "<h2>Salut " + user.getUsername() + ",</h2>";
        mailContent += "<p>Veuillez utiliser le code suivant pour vérifier votre adresse email :</p>";
        mailContent += "<h3 style='color: #2a7ae2;'>" + user.getVerificationCode() + "</h3>";
        mailContent += "<p>Entrez ce code dans l'application Survivor pour compléter votre inscription.</p>";
        mailContent += "<p>Merci,<br>" + senderName + "</p>";
        mailContent += "<p><small>Si vous n'avez pas initié cette demande, ignorez cet email.</small></p>";
        mailContent += "</body></html>";

        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setFrom(sender, senderName);
            helper.setTo(user.getEmail());
            helper.setSubject(subject);
            helper.setText(mailContent, true); // true indique que le contenu est HTML
            javaMailSender.send(mimeMessage);
            logger.info("Email sent successfully to {}", user.getEmail());
            return "Email sent";
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", user.getEmail(), e.getMessage(), e);
            return "Error while Sending Mail: " + e.getMessage();
        }
    }
}