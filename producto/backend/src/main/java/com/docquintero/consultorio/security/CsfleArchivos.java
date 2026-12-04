package com.docquintero.consultorio.security;

import com.docquintero.consultorio.config.CsfleConfig;
import com.mongodb.client.model.vault.EncryptOptions;
import com.mongodb.client.vault.ClientEncryption;
import org.bson.BsonBinary;
import org.bson.BsonBinarySubType;
import org.springframework.stereotype.Component;

@Component
public class CsfleArchivos {

    public static final String METADATO = "encryption";
    public static final String VALOR = "csfle";

    private static final String ALGORITMO = "AEAD_AES_256_CBC_HMAC_SHA_512-Random";

    private final ClientEncryption clientEncryption;

    public CsfleArchivos(ClientEncryption clientEncryption) {
        this.clientEncryption = clientEncryption;
    }

    public byte[] cifrar(byte[] contenido) {
        BsonBinary cifrado = clientEncryption.encrypt(new BsonBinary(contenido),
                new EncryptOptions(ALGORITMO).keyAltName(CsfleConfig.KEY_ALT_NAME));
        return cifrado.getData();
    }

    public byte[] descifrar(byte[] cifrado) {
        return clientEncryption.decrypt(new BsonBinary(BsonBinarySubType.ENCRYPTED, cifrado)).asBinary().getData();
    }
}
