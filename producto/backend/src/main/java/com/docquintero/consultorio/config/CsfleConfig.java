package com.docquintero.consultorio.config;

import com.mongodb.ClientEncryptionSettings;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.vault.DataKeyOptions;
import com.mongodb.client.vault.ClientEncryption;
import com.mongodb.client.vault.ClientEncryptions;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.PropertyValueConverterFactory;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.encryption.EncryptionKeyResolver;
import org.springframework.data.mongodb.core.encryption.MongoClientEncryption;
import org.springframework.data.mongodb.core.convert.encryption.MongoEncryptionConverter;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;

@Configuration
public class CsfleConfig {

    public static final String KEY_ALT_NAME = "docquintero-clinico";
    public static final String KEY_VAULT_COLL = "__keyVault";

    @Bean(destroyMethod = "close")
    public ClientEncryption clientEncryption(@Value("${spring.data.mongodb.uri}") String uri,
                                             @Value("${app.security.encryption.key}") String secret,
                                             MongoClient mongoClient,
                                             org.springframework.data.mongodb.MongoDatabaseFactory databaseFactory) {

        String db = databaseFactory.getMongoDatabase().getName();
        MongoCollection<Document> vault = mongoClient.getDatabase(db).getCollection(KEY_VAULT_COLL);
        prepararKeyVault(vault);
        ClientEncryptionSettings settings = ClientEncryptionSettings.builder()
                .keyVaultMongoClientSettings(MongoClientSettings.builder()
                        .applyConnectionString(new ConnectionString(uri)).build())
                .keyVaultNamespace(db + "." + KEY_VAULT_COLL)
                .kmsProviders(Map.of("local", Map.of("key", claveMaestraLocal(secret))))
                .build();
        ClientEncryption ce = ClientEncryptions.create(settings);
        asegurarClaveDeDatos(ce, vault);
        return ce;
    }

    @Bean
    public MongoEncryptionConverter mongoEncryptionConverter(ClientEncryption clientEncryption) {
        return new MongoEncryptionConverter(MongoClientEncryption.just(clientEncryption),
                EncryptionKeyResolver.annotated(ctx -> {
                    throw new IllegalStateException("Campo cifrado sin keyAltName: " + ctx.getProperty().getName());
                }));
    }

    @Bean
    public MongoCustomConversions mongoCustomConversions(ApplicationContext context) {
        return MongoCustomConversions.create(adapter ->
                adapter.registerPropertyValueConverterFactory(PropertyValueConverterFactory.beanFactoryAware(context)));
    }

    static byte[] claveMaestraLocal(String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("ENCRYPTION_KEY no está configurada o tiene menos de 32 caracteres");
        }
        try {
            byte[] a = MessageDigest.getInstance("SHA-512")
                    .digest(("docquintero-csfle-cmk-1|" + secret).getBytes(StandardCharsets.UTF_8));
            byte[] b = MessageDigest.getInstance("SHA-256")
                    .digest(("docquintero-csfle-cmk-2|" + secret).getBytes(StandardCharsets.UTF_8));
            byte[] key = new byte[96];
            System.arraycopy(a, 0, key, 0, 64);
            System.arraycopy(b, 0, key, 64, 32);
            return key;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void prepararKeyVault(MongoCollection<Document> vault) {
        vault.createIndex(
                new Document("keyAltNames", 1),
                new IndexOptions().unique(true)
                        .partialFilterExpression(Filters.exists("keyAltNames")));
    }

    private static void asegurarClaveDeDatos(ClientEncryption ce, MongoCollection<Document> vault) {
        if (vault.find(Filters.eq("keyAltNames", KEY_ALT_NAME)).first() == null) {
            ce.createDataKey("local", new DataKeyOptions().keyAltNames(List.of(KEY_ALT_NAME)));
        }
    }
}
