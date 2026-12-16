//-------------------------- MAIN ----------------------------//
//  Filename	:	LangMB.java
//  Purpose		:	English / Vietnamese switch for the public website (UC05.1, UC06.1, UC07.1): bilingual content and the main labels.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Map;

/** English / Vietnamese switch for the public website (UC05.1, UC06.1, UC07.1): bilingual content and the main labels. */
@Named("langMB")
@SessionScoped
public class LangMB implements Serializable {
    private String lang = "en";
    private static final Map<String, String[]> T = Map.ofEntries(
            Map.entry("home", new String[]{"Home", "Home"}), Map.entry("faq", new String[]{"Frequently Asked Questions", "FAQ"}), Map.entry("branches", new String[]{"Branch", "Branches"}),
            Map.entry("subjects", new String[]{"Course", "Courses"}), Map.entry("classes", new String[]{"Open Classes", "Open classes"}), Map.entry("fees", new String[]{"Tuition", "Fees"}),
            Map.entry("result", new String[]{"Tra check Results", "Check result"}), Map.entry("verify", new String[]{"Verify Certificate", "Verify certificate"}), Map.entry("contact", new String[]{"Contact system Advising", "Contact us"}),
            Map.entry("login", new String[]{"Log In", "Sign in"}), Map.entry("register", new String[]{"Registration", "Register"}), Map.entry("logout", new String[]{"Log Out", "Sign out"}),
            Map.entry("news", new String[]{"News", "News"}), Map.entry("search", new String[]{"Search", "Search"}), Map.entry("faqTitle", new String[]{"Frequently Asked Questions", "Frequently asked questions"}));
    public String t(String k) { String[] v = T.get(k); return v == null ? k : v[isEnglish() ? 1 : 0]; }
    /** Picks the Vietnamese text when the language is Vietnamese and it exists, otherwise the English one. */
    public String pick(String en, String vi) { return !isEnglish() && vi != null && !vi.isBlank() ? vi : en; }
    public boolean isEnglish() { return "en".equals(lang); }
    public String setVi() { lang = "vi"; return null; }
    public String setEn() { lang = "en"; return null; }
    public String getLang() { return lang; }
}
