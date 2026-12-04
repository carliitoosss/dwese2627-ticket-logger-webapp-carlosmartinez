package org.iesalixar.daw2.carlosmartinez.dwese2627_ticket_logger_webapp.services;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;
    private final SpringTemplateEngine templateEngine;
    private final String defaultFrom;

    public MailServiceImpl(JavaMailSender mailSender, MessageSource messageSource, SpringTemplateEngine templateEngine, @Value("${spring.mail.from}") String defaultFrom) {
        this.mailSender = mailSender;
        this.messageSource = messageSource;
        this.templateEngine = templateEngine;
        this.defaultFrom = defaultFrom;
    }

    @Override
    public void sendText(String to, String subject, String text) {
        send(to, subject, text, false);
    }

    @Override
    public void sendHtml(String to, String subject, String html) {
        send(to, subject, html, true);
    }

    @Override
    public void sendTemplate(String to, String subjectKey, String templateName, Map<String, Object> variables, Locale locale) {
        String subject = messageSource.getMessage(subjectKey, null, locale);

        Context context = new Context(locale);
        context.setVariables(variables);
        context.setVariable("subject", subject);
        context.setVariable("lang", locale.getLanguage());

        String html = templateEngine.process(templateName, context);
        sendHtml(to, subject, html);
    }

    private void send(String to, String subject, String body, boolean html) {
        var message = mailSender.createMimeMessage();

        try {
            var helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(defaultFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, html);
        } catch (MessagingException e) {
            throw new IllegalStateException("No se pudo preparar el correo", e);
        }

        mailSender.send(message);
    }
}