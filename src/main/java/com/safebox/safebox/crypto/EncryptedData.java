package com.safebox.safebox.crypto;

public class EncryptedData {

    private final String contentEnc;
    private final String nonce;
    private final String kdfSalt;

    public EncryptedData(String contentEnc, String nonce, String kdfSalt) {
        this.contentEnc = contentEnc;
        this.nonce = nonce;
        this.kdfSalt = kdfSalt;
    }

    public String getContentEnc() {
        return contentEnc;
    }

    public String getNonce() {
        return nonce;
    }

    public String getKdfSalt() {
        return kdfSalt;
    }
}
