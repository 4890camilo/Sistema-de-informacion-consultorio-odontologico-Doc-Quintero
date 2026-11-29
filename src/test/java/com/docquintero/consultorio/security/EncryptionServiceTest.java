package com.docquintero.consultorio.security;

import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {

    private static final String KEY = "clave-cifrado-pruebas-no-usar-en-produccion-0123";
    private static final String LEGACY = "clave-anterior-solo-para-migracion-0123456";

    private final EncryptionService service = new EncryptionService(KEY, LEGACY);

    @Test
    void cifraYDescifraConGcm() {
        String cifrado = service.encrypt("Alergia a la penicilina");
        assertTrue(cifrado.startsWith(EncryptionService.PREFIX));
        assertFalse(cifrado.contains("penicilina"));
        assertEquals("Alergia a la penicilina", service.decrypt(cifrado));
    }

    @Test
    void elMismoTextoProduceCifradosDistintos() {
        assertNotEquals(service.encrypt("Hipertension"), service.encrypt("Hipertension"));
    }

    @Test
    void fallaCerradoSiElCifradoFueAlterado() {
        String cifrado = service.encrypt("Diabetes tipo 2");

        byte[] datos = Base64.getDecoder().decode(cifrado.substring(EncryptionService.PREFIX.length()));
        datos[datos.length - 5] ^= 0x01;
        String alterado = EncryptionService.PREFIX + Base64.getEncoder().encodeToString(datos);
        assertThrows(IllegalStateException.class, () -> service.decrypt(alterado));
    }

    @Test
    void cifraYDescifraArchivos() {
        byte[] original = "radiografia panoramica".getBytes(StandardCharsets.UTF_8);
        byte[] cifrado = service.encryptBytes(original);
        assertFalse(Arrays.equals(original, cifrado));
        assertArrayEquals(original, service.decryptBytes(cifrado));

        cifrado[cifrado.length - 1] ^= 0x01;
        assertThrows(IllegalStateException.class, () -> service.decryptBytes(cifrado));
    }

    @Test
    void rechazaClaveAusenteOCorta() {
        assertThrows(IllegalStateException.class, () -> new EncryptionService("", null));
        assertThrows(IllegalStateException.class, () -> new EncryptionService("corta", null));
    }

    @Test
    void leeDatosDelFormatoAnteriorParaMigrarlos() throws Exception {
        byte[] k = Arrays.copyOf(MessageDigest.getInstance("SHA-256").digest(LEGACY.getBytes(StandardCharsets.UTF_8)), 16);
        Cipher ecb = Cipher.getInstance("AES/ECB/PKCS5Padding");
        ecb.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(k, "AES"));
        String antiguo = "ENC:" + Base64.getEncoder().encodeToString(ecb.doFinal("Asma".getBytes(StandardCharsets.UTF_8)));

        assertEquals("Asma", service.decrypt(antiguo));
        assertThrows(IllegalStateException.class, () -> new EncryptionService(KEY, null).decrypt(antiguo));
    }

    @Test
    void noVuelveACifrarUnValorYaCifrado() {
        String cifrado = service.encrypt("Bruxismo");
        assertEquals(cifrado, service.encrypt(cifrado));
    }

    @Test
    void textoPlanoSinPrefijoSeDevuelveIgual() {
        assertEquals("dato guardado antes del cifrado", service.decrypt("dato guardado antes del cifrado"));
        assertNull(service.decrypt(null));
    }
}
