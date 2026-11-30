package com.docquintero.consultorio.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Component
public class EncryptionService {

    static final String PREFIX = "ENC2:";

    static final String LEGACY_PREFIX = "ENC:";

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int MIN_SECRET_LENGTH = 32;

    private final SecretKeySpec key;
    private final SecretKeySpec legacyKey;
    private final SecureRandom random = new SecureRandom();

    public EncryptionService(@Value("${app.security.encryption.key}") String secret,
                             @Value("${app.security.encryption.legacy-key:}") String legacySecret) {
        if (secret == null || secret.isBlank() || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "ENCRYPTION_KEY no está configurada o tiene menos de " + MIN_SECRET_LENGTH + " caracteres");
        }
        this.key = new SecretKeySpec(sha256(secret), "AES");

        this.legacyKey = (legacySecret == null || legacySecret.isBlank())
                ? null
                : new SecretKeySpec(Arrays.copyOf(sha256(legacySecret), 16), "AES");
    }

    public String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty() || isEncrypted(plainText)) {
            return plainText;
        }
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] out = ByteBuffer.allocate(iv.length + cipherText.length).put(iv).put(cipherText).array();
            return PREFIX + Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible cifrar el dato", e);
        }
    }

    public String decrypt(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (value.startsWith(PREFIX)) {
            try {
                byte[] data = Base64.getDecoder().decode(value.substring(PREFIX.length()));
                byte[] iv = Arrays.copyOfRange(data, 0, IV_LENGTH);
                byte[] cipherText = Arrays.copyOfRange(data, IV_LENGTH, data.length);
                Cipher cipher = Cipher.getInstance(TRANSFORMATION);
                cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
                return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new IllegalStateException("No fue posible descifrar el dato", e);
            }
        }
        if (value.startsWith(LEGACY_PREFIX)) {
            return decryptLegacy(value);
        }

        return value;
    }

    public byte[] encryptBytes(byte[] plain) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cipherText = cipher.doFinal(plain);
            return ByteBuffer.allocate(iv.length + cipherText.length).put(iv).put(cipherText).array();
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible cifrar el archivo", e);
        }
    }

    public byte[] decryptBytes(byte[] data) {
        try {
            if (data == null || data.length <= IV_LENGTH) {
                throw new IllegalArgumentException("Contenido cifrado inválido");
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, data, 0, IV_LENGTH));
            return cipher.doFinal(data, IV_LENGTH, data.length - IV_LENGTH);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible descifrar el archivo", e);
        }
    }

    public boolean tieneClaveAnterior() {
        return legacyKey != null;
    }

    public boolean isEncrypted(String value) {
        return value != null && (value.startsWith(PREFIX) || value.startsWith(LEGACY_PREFIX));
    }

    private String decryptLegacy(String value) {
        if (legacyKey == null) {
            throw new IllegalStateException(
                    "Hay datos con el formato de cifrado anterior y LEGACY_ENCRYPTION_KEY no está configurada");
        }
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, legacyKey);
            byte[] data = Base64.getDecoder().decode(value.substring(LEGACY_PREFIX.length()));
            return new String(cipher.doFinal(data), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible descifrar un dato con el formato anterior", e);
        }
    }

    private static byte[] sha256(String secret) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
