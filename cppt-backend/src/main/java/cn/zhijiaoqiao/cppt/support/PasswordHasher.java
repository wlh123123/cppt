package cn.zhijiaoqiao.cppt.support;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHasher {
  private static final SecureRandom RND = new SecureRandom();

  public static HashedPassword hash(String password) {
    try {
      byte[] salt = new byte[16];
      RND.nextBytes(salt);
      byte[] hash = pbkdf2(password, salt, 20000, 32);
      HashedPassword out = new HashedPassword();
      out.saltB64 = Base64.getEncoder().encodeToString(salt);
      out.hashB64 = Base64.getEncoder().encodeToString(hash);
      return out;
    } catch (Exception e) {
      throw new IllegalStateException("hash failed");
    }
  }

  public static boolean verify(String password, String saltB64, String hashB64) {
    try {
      byte[] salt = Base64.getDecoder().decode(saltB64);
      byte[] expected = Base64.getDecoder().decode(hashB64);
      byte[] actual = pbkdf2(password, salt, 20000, expected.length);
      return constantTimeEquals(expected, actual);
    } catch (Exception e) {
      return false;
    }
  }

  private static byte[] pbkdf2(String password, byte[] salt, int iterations, int keyLen) throws Exception {
    PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyLen * 8);
    SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    return skf.generateSecret(spec).getEncoded();
  }

  private static boolean constantTimeEquals(byte[] a, byte[] b) {
    if (a == null || b == null) return false;
    if (a.length != b.length) return false;
    int r = 0;
    for (int i = 0; i < a.length; i++) {
      r |= (a[i] ^ b[i]);
    }
    return r == 0;
  }

  public static class HashedPassword {
    public String saltB64;
    public String hashB64;
  }
}

