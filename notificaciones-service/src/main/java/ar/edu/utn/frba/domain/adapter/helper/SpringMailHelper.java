package ar.edu.utn.frba.domain.adapter.helper;

import ar.edu.utn.frba.config.EnvProvider;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.util.HtmlUtils;

import java.util.Optional;
import java.util.Properties;
import java.util.regex.Pattern;

public class SpringMailHelper {

    private static final Pattern COMPROBANTE_DONANTE = Pattern.compile(
            " Comprobante: https?://\\S+?/donante/donaciones(?:#donacion-[0-9]+)?\\s*\\z");

    private JavaMailSenderImpl mailSender;

    public void init() {
        if (mailSender != null) {
            return;
        }

        mailSender = new JavaMailSenderImpl();
        mailSender.setHost(EnvProvider.getRequired("MAIL_HOST"));
        mailSender.setPort(Integer.parseInt(EnvProvider.getRequired("MAIL_PORT")));
        mailSender.setUsername(EnvProvider.getRequired("MAIL_USERNAME"));
        mailSender.setPassword(EnvProvider.getRequired("MAIL_PASSWORD"));
        mailSender.setProtocol("smtp");
        mailSender.setDefaultEncoding("UTF-8");

        Properties properties = mailSender.getJavaMailProperties();
        properties.put("mail.smtp.auth", getOrDefault("MAIL_SMTP_AUTH", "true"));
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");
        properties.put("mail.smtp.starttls.enable", getOrDefault("MAIL_SMTP_STARTTLS_ENABLE", "true"));
        properties.put("mail.smtp.starttls.required", getOrDefault("MAIL_SMTP_STARTTLS_REQUIRED", "true"));
    }

    public SimpleMailMessage createMailMessage(Notificacion notificacion) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(notificacion.getMedio().getValor());
        message.setFrom(getFromAddress());
        message.setSubject(getSubject());
        message.setText(notificacion.getMensaje());
        return message;
    }

    public void send(SimpleMailMessage message) {
        init();
        String portal = getOrDefault("DONATRACK_PUBLIC_URL", "http://localhost:8085");
        correoConComprobante(message, portal, mailSender).ifPresentOrElse(mailSender::send, () -> mailSender.send(message));
    }

    Optional<MimeMessage> correoConComprobante(SimpleMailMessage message, String portal, JavaMailSender sender) {
        if (message.getText() == null) return Optional.empty();
        var comprobante = COMPROBANTE_DONANTE.matcher(message.getText());
        if (!comprobante.find()) return Optional.empty();

        String contenido = message.getText().substring(0, comprobante.start());
        String url = portal.strip().replaceFirst("/+$", "") + "/donante/donaciones";
        String alias = "Ver mis donaciones";
        String texto = contenido + "\n\n" + alias + ": " + url;
        String html = "<p>" + HtmlUtils.htmlEscape(contenido, "UTF-8").replace("\n", "<br>") + "</p>"
                + "<p><a href=\"" + HtmlUtils.htmlEscape(url, "UTF-8") + "\">" + alias + "</a></p>";
        try {
            MimeMessage mime = sender.createMimeMessage();
            var helper = new MimeMessageHelper(mime, true, "UTF-8");
            helper.setTo(message.getTo());
            helper.setFrom(message.getFrom());
            helper.setSubject(message.getSubject());
            helper.setText(texto, html);
            return Optional.of(mime);
        } catch (MessagingException e) {
            throw new MailPreparationException("No se pudo preparar el correo de entrega", e);
        }
    }

    private String getFromAddress() {
        String from = EnvProvider.get("MAIL_FROM");
        if (from != null && !from.isBlank()) {
            return from;
        }
        return EnvProvider.getRequired("MAIL_USERNAME");
    }

    private String getSubject() {
        return getOrDefault("MAIL_SUBJECT", "Notificacion");
    }

    private String getOrDefault(String key, String defaultValue) {
        String value = EnvProvider.get(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return defaultValue;
    }
}
