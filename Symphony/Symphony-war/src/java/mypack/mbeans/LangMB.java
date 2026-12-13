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
    private String lang = "vi";
    private static final Map<String, String[]> T = Map.ofEntries(
            Map.entry("home", new String[]{"Trang chủ", "Home"}), Map.entry("faq", new String[]{"Câu hỏi thường gặp", "FAQ"}), Map.entry("branches", new String[]{"Chi nhánh", "Branches"}),
            Map.entry("subjects", new String[]{"Môn học", "Courses"}), Map.entry("classes", new String[]{"Lớp đang mở", "Open classes"}), Map.entry("fees", new String[]{"Học phí", "Fees"}),
            Map.entry("result", new String[]{"Tra cứu kết quả", "Check result"}), Map.entry("verify", new String[]{"Xác minh chứng chỉ", "Verify certificate"}), Map.entry("contact", new String[]{"Liên hệ tư vấn", "Contact us"}),
            Map.entry("login", new String[]{"Đăng nhập", "Sign in"}), Map.entry("register", new String[]{"Đăng ký", "Register"}), Map.entry("logout", new String[]{"Đăng xuất", "Sign out"}),
            Map.entry("news", new String[]{"Tin tức", "News"}), Map.entry("search", new String[]{"Tìm kiếm", "Search"}), Map.entry("faqTitle", new String[]{"Câu hỏi thường gặp", "Frequently asked questions"}));
    public String t(String k) { String[] v = T.get(k); return v == null ? k : v[isEnglish() ? 1 : 0]; }
    /** Picks the Vietnamese text when the language is Vietnamese and it exists, otherwise the English one. */
    public String pick(String en, String vi) { return !isEnglish() && vi != null && !vi.isBlank() ? vi : en; }
    public boolean isEnglish() { return "en".equals(lang); }
    public String setVi() { lang = "vi"; return null; }
    public String setEn() { lang = "en"; return null; }
    public String getLang() { return lang; }
}
