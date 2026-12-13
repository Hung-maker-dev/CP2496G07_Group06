//-------------------------- MAIN ----------------------------//
//  Filename	:	PasswordUtil.java
//  Purpose		:	Format: pbkdf2$iterations$saltHex$hashHex (same as the seed data).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Format: pbkdf2$iterations$saltHex$hashHex (same as the seed data). */
public final class PasswordUtil {
    private PasswordUtil() {}
    private static String hex(byte[] b) { StringBuilder s = new StringBuilder(); for (byte x : b) s.append(String.format("%02x", x)); return s.toString(); }
    private static byte[] unhex(String h) { byte[] b = new byte[h.length() / 2]; for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(h.substring(2 * i, 2 * i + 2), 16); return b; }
    private static byte[] derive(char[] pw, byte[] salt, int it) throws Exception {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(pw, salt, it, 256)).getEncoded();
    }
    public static String hash(String password) {
        try { byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
            return "pbkdf2$65536$" + hex(salt) + "$" + hex(derive(password.toCharArray(), salt, 65536));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    public static boolean verify(String password, String stored) {
        try { String[] p = stored.split("\\$"); if (p.length != 4) return false;
            byte[] h = derive(password.toCharArray(), unhex(p[2]), Integer.parseInt(p[1]));
            return java.security.MessageDigest.isEqual(h, unhex(p[3]));
        } catch (Exception e) { return false; }
    }
}
