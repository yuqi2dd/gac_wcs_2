package com.worldline.wcs.web.system.base.service;

import com.worldline.wcs.web.system.base.dto.LoginPublicKeyDto;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import org.springframework.stereotype.Service;

/**
 * 登录凭据加解密服务，提供前端登录公钥并解密带前缀的 RSA 密文。
 */
@Service
public class LoginCredentialCryptoService {

    private static final String CIPHER_TEXT_PREFIX = "RSA:";
    private final KeyPair keyPair;

    public LoginCredentialCryptoService() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            this.keyPair = generator.generateKeyPair();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to initialize login RSA key pair", ex);
        }
    }

    public LoginPublicKeyDto getPublicKeyDto() {
        String publicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        return new LoginPublicKeyDto("RSA-OAEP-SHA256", publicKey, CIPHER_TEXT_PREFIX);
    }

    public String decryptIfEncrypted(String value) {
        if (value == null || !value.startsWith(CIPHER_TEXT_PREFIX)) {
            return value;
        }
        try {
            byte[] encrypted = Base64.getDecoder().decode(value.substring(CIPHER_TEXT_PREFIX.length()));
            Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
            PrivateKey privateKey = keyPair.getPrivate();
            cipher.init(Cipher.DECRYPT_MODE, privateKey, new OAEPParameterSpec(
                    "SHA-256",
                    "MGF1",
                    MGF1ParameterSpec.SHA256,
                    PSource.PSpecified.DEFAULT));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid encrypted login credential", ex);
        }
    }
}
