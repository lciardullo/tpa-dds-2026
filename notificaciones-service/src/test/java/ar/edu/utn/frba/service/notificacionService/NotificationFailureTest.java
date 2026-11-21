package ar.edu.utn.frba.service.notificacionService;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Map;
import javax.net.ssl.SSLHandshakeException;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import static org.junit.jupiter.api.Assertions.*;

class NotificationFailureTest {
    @Test void explainsDailyQuotaInSpanishWithoutCopyingTheProviderResponse() {
        var error = new MailSendException("private", new MessagingException("550 5.4.5 private@example.invalid"));
        var description = NotificationFailure.describe(error).description();
        assertTrue(description.contains("límite diario"));
        assertTrue(description.contains("550/5.4.5"));
        assertFalse(description.contains("private"));
    }
    @Test void unwrapsPerMessageSmtpFailureWithoutLeakingMailOrCredentials() {
        var rejected = new MessagingException("535 5.7.8 password=private mail recipient@example.invalid");
        var error = new MailSendException("Original body: secret-content", null,
                Map.of("Original email body", rejected));
        var result = NotificationFailure.describe(error);
        assertEquals("MessagingException", result.causeType());
        assertEquals("535/5.7.8", result.smtpCode());
        assertEquals("smtp_rejected", result.reason());
        assertFalse(result.toString().contains("private"));
        assertFalse(result.toString().contains("recipient"));
        assertFalse(result.toString().contains("secret-content"));
        assertFalse(result.toString().contains("Original"));
    }

    @Test void identifiesAuthenticationTlsDnsAndTimeoutFromNestedMailExceptions() {
        for (var example : Map.of(
                new AuthenticationFailedException("private"), "authentication",
                new SSLHandshakeException("private"), "tls",
                new UnknownHostException("private"), "dns",
                new SocketTimeoutException("private"), "timeout").entrySet()) {
            var error = new MessagingException("Email body", example.getKey());
            var result = NotificationFailure.describe(new MailSendException("Send failed", error));
            assertEquals(example.getValue(), result.reason());
            assertFalse(result.toString().contains("private"));
        }
    }

    @Test void stopsOnCyclesInProviderExceptionChains() {
        var first = new IllegalStateException("private");
        var second = new IllegalStateException("private", first);
        first.initCause(second);
        var result = NotificationFailure.describe(first);
        assertEquals("configuration_or_state", result.reason());
        assertFalse(result.toString().contains("private"));
    }
}
