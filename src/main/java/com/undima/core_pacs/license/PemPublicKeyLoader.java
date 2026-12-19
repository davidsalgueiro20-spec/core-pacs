package com.undima.core_pacs.license;

import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.PublicKey;

@Component
public class PemPublicKeyLoader {

    public PublicKey loadPublicKey() throws Exception {
        InputStream is = PemPublicKeyLoader.class.getClassLoader().getResourceAsStream("keys/license-public.pem");
        if (is == null) {
            throw new IllegalStateException("Chave pública 'keys/license-public.pem' não foi encontrada nos recursos!");
        }

        try (PEMParser parser = new PEMParser(new InputStreamReader(is))) {
            Object object = parser.readObject();
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter();

            if (object instanceof SubjectPublicKeyInfo) {
                return converter.getPublicKey((SubjectPublicKeyInfo) object);
            }
            throw new IllegalArgumentException("Formato de chave pública PEM inválido.");
        }
    }
}
