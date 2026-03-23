package com.safebox.safebox.crypto;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

@Component
public class AesGcmCryptoService {

    private static final String CIPHER_ALGO = "AES/GCM/NoPadding";
    private static final String KDF_ALGO = "PBKDF2WithHmacSHA256";
    private static final int KEY_SIZE_BITS = 128;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int NONCE_LENGTH_BYTES = 12;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int ITERATIONS = 65_536;

    private final String masterKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmCryptoService(
            @Value("${safebox.master-key:defaultSecretKey123}") String masterKey
    ) {
        // Si no se leyó la propiedad, se usa un valor por defecto.
        if (masterKey == null || masterKey.isBlank()) {
            masterKey = "defaultSecretKey123";
        }
        this.masterKey = masterKey;
    }

    public EncryptedData encrypt(String plaintext) {
        try {
            byte[] salt = new byte[SALT_LENGTH_BYTES];
            secureRandom.nextBytes(salt);

            byte[] nonce = new byte[NONCE_LENGTH_BYTES];
            secureRandom.nextBytes(nonce);

            SecretKey key = deriveKey(masterKey.toCharArray(), salt);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH_BITS, nonce);
            cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec);

            byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            String contentEncB64 = Base64.getEncoder().encodeToString(ciphertext);
            String nonceB64      = Base64.getEncoder().encodeToString(nonce);
            String saltB64       = Base64.getEncoder().encodeToString(salt);

            return new EncryptedData(contentEncB64, nonceB64, saltB64);

        } catch (Exception e) {
            throw new RuntimeException("Error cifrando mensaje", e);
        }
    }

    public String decrypt(EncryptedData data) {
        try {
            byte[] ciphertext = Base64.getDecoder().decode(data.getContentEnc());
            byte[] nonce      = Base64.getDecoder().decode(data.getNonce());
            byte[] salt       = Base64.getDecoder().decode(data.getKdfSalt());

            SecretKey key = deriveKey(masterKey.toCharArray(), salt);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH_BITS, nonce);
            cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec);

            byte[] plaintextBytes = cipher.doFinal(ciphertext);
            return new String(plaintextBytes, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Error descifrando mensaje", e);
        }
    }

    private SecretKey deriveKey(char[] masterKeyChars, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGO);
        KeySpec spec = new PBEKeySpec(masterKeyChars, salt, ITERATIONS, KEY_SIZE_BITS);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
