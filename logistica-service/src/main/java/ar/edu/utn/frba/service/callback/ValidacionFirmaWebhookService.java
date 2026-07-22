package ar.edu.utn.frba.service.callback;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class ValidacionFirmaWebhookService {

    private static final String HEADER_PREFIX = "sha256=";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final String clientSecret;

    public ValidacionFirmaWebhookService(@Value("${services.planificador-rutas.client-secret:}") String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public ResultadoValidacionFirmaWebhook validar(String rawBody, String signatureHeader) {
        if (clientSecret == null || clientSecret.isBlank()) {
            return ResultadoValidacionFirmaWebhook.error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "SIGNATURE_VALIDATION_NOT_CONFIGURED",
                    "No hay clientSecret configurado para validar la firma del webhook."
            );
        }

        if (signatureHeader == null || signatureHeader.isBlank()) {
            return ResultadoValidacionFirmaWebhook.error(
                    HttpStatus.UNAUTHORIZED,
                    "MISSING_SIGNATURE",
                    "El header X-Signature es obligatorio."
            );
        }

        if (!signatureHeader.startsWith(HEADER_PREFIX)) {
            return ResultadoValidacionFirmaWebhook.error(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_SIGNATURE_FORMAT",
                    "El header X-Signature debe tener formato sha256=<hash>."
            );
        }

        String receivedSignature = signatureHeader.substring(HEADER_PREFIX.length());
        String expectedSignature = calcularFirmaHex(rawBody == null ? "" : rawBody);

        boolean matches = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                receivedSignature.getBytes(StandardCharsets.UTF_8)
        );

        if (!matches) {
            return ResultadoValidacionFirmaWebhook.error(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_SIGNATURE",
                    "La firma del webhook no es valida."
            );
        }

        return ResultadoValidacionFirmaWebhook.ok();
    }

    public String calcularFirmaHex(String rawBody) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec secretKey = new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM);
            mac.init(secretKey);
            byte[] hash = mac.doFinal((rawBody == null ? "" : rawBody).getBytes(StandardCharsets.UTF_8));
            return toHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular la firma del webhook", e);
        }
    }

    private String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }
}
