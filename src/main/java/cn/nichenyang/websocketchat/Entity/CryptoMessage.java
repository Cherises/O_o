package cn.nichenyang.websocketchat.Entity;


import lombok.Data;

@Data
public class CryptoMessage {
    private Integer type;
    private Integer length;
    private String cleartext;
    private String ciphertext;
    private String aeskey;
    private String rsapubkey;
    private String rsaprikey;


    //1 NewAESKey; 2 NewRSAKey;
    //3 AESEncrypt  4 AESDecrypt
    //5 RSAEncrypt  6 RSADecrypt
    //7 Base64Encrypt   8 Base64Decrypt
    //0 Error
}
