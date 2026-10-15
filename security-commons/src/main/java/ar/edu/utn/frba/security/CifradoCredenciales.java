package ar.edu.utn.frba.security;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Protege las credenciales mientras esperan el envío de la bienvenida. */
public final class CifradoCredenciales {
    private CifradoCredenciales() {}
    private static SecretKeySpec clave(String secreto) throws Exception {
        if (secreto == null || secreto.isBlank()) throw new IllegalStateException("Falta la clave de cifrado de credenciales");
        return new SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(
                ("donatrack:bienvenida:" + secreto).getBytes(StandardCharsets.UTF_8)), "AES");
    }
    public static String cifrar(String texto, String secreto) {
        try {
            byte[] iv = new byte[12]; new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, clave(secreto), new GCMParameterSpec(128, iv));
            var base = Base64.getUrlEncoder().withoutPadding();
            return "v1." + base.encodeToString(iv) + "." + base.encodeToString(cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) { throw new IllegalStateException("No se pudieron proteger las credenciales"); }
    }
    public static String descifrar(String texto, String secreto) {
        try {
            String[] partes = texto.split("\\.");
            if (partes.length != 3 || !partes[0].equals("v1")) throw new IllegalArgumentException();
            var base = Base64.getUrlDecoder();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, clave(secreto), new GCMParameterSpec(128, base.decode(partes[1])));
            return new String(cipher.doFinal(base.decode(partes[2])), StandardCharsets.UTF_8);
        } catch (Exception e) { throw new IllegalStateException("No se pudieron recuperar las credenciales"); }
    }
}
