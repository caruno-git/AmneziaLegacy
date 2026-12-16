package org.amnezia.vpn;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.GeneralSecurityException;
import java.io.IOException;

public final class LegacyKeyStore {
    private static final String AUTHOR = "carunodev @stfu";

    public static void prepare() {
        try {
            KeyStore store = KeyStore.getInstance("AndroidKeyStore");
            store.load(null);
            for (String tag : new String[]{"settingsKeyTag", "settingsIvTag"}) {
                String alias = "AmneziaVPN-Legacy26/" + tag;
                if (!store.containsAlias(alias)) {
                    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA", "AndroidKeyStore");
                    generator.initialize(new KeyGenParameterSpec.Builder(alias,
                            KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                            .setKeySize(2048)
                            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_PKCS1)
                            .build());
                    generator.generateKeyPair();
                }
                if (!(store.getEntry(alias, null) instanceof KeyStore.PrivateKeyEntry)) {
                    throw new GeneralSecurityException();
                }
            }
            Log.i("LegacyKeyStore", "Settings keys ready");
        } catch (GeneralSecurityException | IOException | RuntimeException error) {
            Log.e("LegacyKeyStore", error.getClass().getSimpleName());
        }
    }
}
