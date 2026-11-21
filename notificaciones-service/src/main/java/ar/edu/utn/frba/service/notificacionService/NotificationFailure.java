package ar.edu.utn.frba.service.notificacionService;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.regex.Pattern;
import javax.net.ssl.SSLException;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;

/** Extracts safe diagnostic fields, never provider messages, addresses or mail bodies. */
record NotificationFailure(String causeType, String reason, String smtpCode) {
    private static final Pattern SMTP_STATUS = Pattern.compile("(?<![0-9])([245][0-9]{2})[ -]+([245]\\.[0-9]{1,3}\\.[0-9]{1,3})(?![0-9])");

    String description() {
        if ("550/5.4.5".equals(smtpCode)) return "El proveedor rechazó el envío porque se alcanzó el límite diario (SMTP 550/5.4.5)";
        String message = switch (reason) {
            case "authentication" -> "El proveedor rechazó las credenciales de correo";
            case "dns" -> "No se pudo resolver la dirección del servidor de correo";
            case "timeout" -> "El servidor de correo no respondió a tiempo";
            case "connection" -> "No se pudo conectar con el servidor de correo";
            case "tls" -> "No se pudo establecer una conexión segura con el servidor de correo";
            case "configuration_or_state" -> "La configuración o el estado del envío no permite enviar el correo";
            case "smtp_rejected" -> "El servidor de correo rechazó el envío";
            default -> "El proveedor no pudo completar el envío";
        };
        return "none".equals(smtpCode) ? message : message + " (SMTP " + smtpCode + ")";
    }

    static NotificationFailure describe(Exception failure) {
        var pending = new ArrayDeque<Throwable>();
        var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
        pending.add(failure);
        String causeType = failure.getClass().getSimpleName();
        String reason = "provider_error";
        String smtpCode = "none";
        while (!pending.isEmpty()) {
            Throwable error = pending.removeFirst();
            if (!seen.add(error)) continue;
            causeType = error.getClass().getSimpleName();
            if (error instanceof MailAuthenticationException || error instanceof AuthenticationFailedException) reason = "authentication";
            else if (error instanceof UnknownHostException) reason = "dns";
            else if (error instanceof SocketTimeoutException) reason = "timeout";
            else if (error instanceof ConnectException) reason = "connection";
            else if (error instanceof SSLException) reason = "tls";
            else if (error instanceof IllegalArgumentException || error instanceof IllegalStateException) {
                if ("provider_error".equals(reason)) reason = "configuration_or_state";
            }
            if (error.getMessage() != null && "none".equals(smtpCode)) {
                var status = SMTP_STATUS.matcher(error.getMessage());
                if (status.find()) smtpCode = status.group(1) + "/" + status.group(2);
            }
            if (error.getCause() != null) pending.add(error.getCause());
            if (error instanceof MessagingException mail && mail.getNextException() != null) pending.add(mail.getNextException());
            if (error instanceof MailSendException mail) {
                for (Exception nested : mail.getMessageExceptions()) pending.add(nested);
            }
        }
        if ("provider_error".equals(reason) && !"none".equals(smtpCode)) reason = "smtp_rejected";
        return new NotificationFailure(causeType, reason, smtpCode);
    }
}
