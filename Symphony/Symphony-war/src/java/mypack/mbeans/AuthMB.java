//-------------------------- MAIN ----------------------------//
//  Filename	:	AuthMB.java
//  Purpose		:	Managed bean liên kết với giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import mypack.ebeans.AppUser;
import mypack.ebeans.Student;
import mypack.sbeans.AppUserFacade;
import mypack.sbeans.StudentFacade;
import mypack.util.PasswordUtil;

@Named("authMB")
@SessionScoped
public class AuthMB implements Serializable {
    @EJB private AppUserFacade userFacade;
    @EJB private StudentFacade studentFacade;

    private String email, password;
    private String regName, regEmail, regPhone, regPassword, regConfirm, verifyCode;
    private boolean awaitingVerify;
    private AppUser user;

    private void error(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, null)); }
    private void info(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, m, null)); }

    private static final java.util.Map<String, long[]> FAILS = new java.util.concurrent.ConcurrentHashMap<>();
    private String next, reason;

    private static String home(String role) { return "Admin".equals(role) ? "/admin/content?faces-redirect=true&type=Banner" : "/index?faces-redirect=true"; }

    public String login() {
        String key = email.trim().toLowerCase();
        long now = System.currentTimeMillis();
        long[] f = FAILS.computeIfAbsent(key, k -> new long[2]);
        if (f[1] != 0 && now > f[1]) { f[0] = 0; f[1] = 0; }
        if (f[0] >= 5) { error("Đăng nhập sai quá nhiều lần, vui lòng thử lại sau 10 phút"); return null; }
        AppUser u = userFacade.findBy("email", key).stream().findFirst().orElse(null);
        if (u == null || !PasswordUtil.verify(password, u.getPasswordHash())) {
            f[0]++; if (f[0] >= 5) f[1] = now + 600_000;
            error("Email hoặc mật khẩu không đúng"); return null;
        }
        if ("Locked".equals(u.getStatus())) { error("Tài khoản đã bị khóa"); return null; }
        if (!Boolean.TRUE.equals(u.getIsEmailVerified())) { error("Email chưa được xác nhận"); return null; }
        FAILS.remove(key);
        user = u; password = null;
        jakarta.faces.context.ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ((jakarta.servlet.http.HttpServletRequest) ec.getRequest()).changeSessionId();   // prevents session fixation
        HttpSession hs = (HttpSession) ec.getSession(true);
        hs.setAttribute("loginRole", u.getRole()); hs.setAttribute("loginUserId", u.getUserID());
        String n = next; next = null;
        if (n != null && (n.equals("/profile.xhtml") || n.matches("^/(admin|staff|advisor|faculty|student)/[\\w/.-]+\\.xhtml(\\?[\\w=&.%-]*)?$"))) {
            String area = n.split("/")[1];
            if (n.startsWith("/profile") || ("staff".equals(area) ? ("Admin".equals(u.getRole()) || "Advisor".equals(u.getRole())) : area.equalsIgnoreCase(u.getRole()))) {
                try { ec.redirect(ec.getRequestContextPath() + n); } catch (java.io.IOException e) { return home(u.getRole()); }
                return null;
            }
        }
        return home(u.getRole());
    }

    /** Called before the login page renders: a logged-in user goes straight to the home page of the role. */
    public void redirectIfLoggedIn() throws java.io.IOException {
        if (user == null) return;
        jakarta.faces.context.ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ec.redirect(ec.getRequestContextPath() + ("Admin".equals(user.getRole()) ? "/admin/content.xhtml?type=Banner" : "/index.xhtml"));
    }
    public String getNext() { return next; } public void setNext(String n) { next = n; }
    public String getReason() { return reason; } public void setReason(String r) { reason = r; }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public String register() {
        String e = regEmail.trim().toLowerCase();
        if (!e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { error("Email không hợp lệ"); return null; }
        if (!regPhone.matches("^[0-9]{9,11}$")) { error("Số điện thoại phải gồm 9-11 chữ số"); return null; }
        if (!regPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { error("Mật khẩu tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và số"); return null; }
        if (!regPassword.equals(regConfirm)) { error("Mật khẩu nhập lại không khớp"); return null; }
        if (userFacade.existsBy("email", e, "userID", null)) { error("Email đã được đăng ký"); return null; }
        AppUser u = new AppUser();
        u.setEmail(e); u.setFullName(regName.trim()); u.setPhone(regPhone); u.setRole("Student");
        u.setPasswordHash(PasswordUtil.hash(regPassword)); u.setIsEmailVerified(false);
        u.setVerifyCode(String.format("%06d", new java.security.SecureRandom().nextInt(1_000_000)));
        userFacade.create(u);
        awaitingVerify = true;
        info("Mã xác nhận đã được gửi tới email (môi trường dev: xem cột VerifyCode trong bảng AppUser)");
        return null;
    }

    public String verify() {
        AppUser u = userFacade.findBy("email", regEmail.trim().toLowerCase()).stream().findFirst().orElse(null);
        if (u == null || u.getVerifyCode() == null || !u.getVerifyCode().equals(verifyCode.trim())) { error("Mã xác nhận không đúng"); return null; }
        u.setIsEmailVerified(true); u.setVerifyCode(null); userFacade.edit(u);
        Student s = new Student();
        s.setUser(u);
        s.setStudentCode("SV" + String.format("%06d", u.getUserID()));
        studentFacade.create(s);
        awaitingVerify = false;
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        info("Xác nhận thành công, vui lòng đăng nhập");
        return "/login?faces-redirect=true";
    }

    public boolean isLoggedIn() { return user != null; }
    public boolean hasRole(String... roles) { if (user == null) return false; for (String r : roles) if (r.equals(user.getRole())) return true; return false; }
    public void refresh(AppUser u) { user = u; }
    public AppUser getUser() { return user; }
    public boolean isAwaitingVerify() { return awaitingVerify; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public String getRegName() { return regName; } public void setRegName(String v) { regName = v; }
    public String getRegEmail() { return regEmail; } public void setRegEmail(String v) { regEmail = v; }
    public String getRegPhone() { return regPhone; } public void setRegPhone(String v) { regPhone = v; }
    public String getRegPassword() { return regPassword; } public void setRegPassword(String v) { regPassword = v; }
    public String getRegConfirm() { return regConfirm; } public void setRegConfirm(String v) { regConfirm = v; }
    public String getVerifyCode() { return verifyCode; } public void setVerifyCode(String v) { verifyCode = v; }
}
