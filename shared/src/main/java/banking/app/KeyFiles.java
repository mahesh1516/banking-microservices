package banking.app;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

final class KeyFiles {
    private KeyFiles() {}

    private static byte[] decode(String file, String label) throws Exception {
        String pem = Files.readString(Path.of(file));
        return Base64.getDecoder().decode(pem.replace("-----BEGIN " + label + "-----", "")
            .replace("-----END " + label + "-----", "").replaceAll("\\s", ""));
    }

    static RSAPublicKey publicKey(String file) throws Exception {
        return (RSAPublicKey) KeyFactory.getInstance("RSA")
            .generatePublic(new X509EncodedKeySpec(decode(file, "PUBLIC KEY")));
    }

    static RSAPrivateKey privateKey(String file) throws Exception {
        return (RSAPrivateKey) KeyFactory.getInstance("RSA")
            .generatePrivate(new PKCS8EncodedKeySpec(decode(file, "PRIVATE KEY")));
    }
}
