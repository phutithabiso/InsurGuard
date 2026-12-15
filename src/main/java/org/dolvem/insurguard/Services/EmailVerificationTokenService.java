package org.dolvem.insurguard.Services;

import org.dolvem.insurguard.Entity.CustomerCredential;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;



public interface EmailVerificationTokenService {

 void senderVerificationEmail(CustomerCredential customerCredential);
 void  verifyEmail(String rawToken);

}
