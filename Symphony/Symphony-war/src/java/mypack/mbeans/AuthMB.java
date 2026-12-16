//-------------------------- MAIN ----------------------------//
//  Filename	:	AuthMB.java
//  Purpose		:	Managed bean liên kết with giao diện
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

    private String Email, password;
    private String regName, regEmail, regPhone, regPassword, regConfirm, verifyCode;
    private boolean awaitingVerify;
    private AppUser user;

    private void error(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, null)); }
    private void info(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, m, null)); }

    private static final java.util.Map<String, long[]> FAILS = new java.util.concurrent.ConcurrentHashMap<>();
    private String next, reason;

    private static String home(String role) { return "/dashboard?faces-redirect=true"; }

    public String login() {
        String key = Email.trim().toLowerCase();
        long now = System.currentTimeMillis();
        long[] f = FAILS.computeIfAbsent(key, k -> new long[2]);
        if (f[1] != 0 && now > f[1]) { f[0] = 0; f[1] = 0; }
        if (f[0] >= 5) { error("Too many failed sign-in attempts. Please try again in 10 minutes."); return null; }
        AppUser u = userFacade.findBy("email", key).stream().findFirst().orElse(null);
        if (u == null || !PasswordUtil.verify(password, u.getPasswordHash())) {
            f[0]++; if (f[0] >= 5) f[1] = now + 600_000;
            error("The email address or password is incorrect."); return null;
        }
        if ("Locked".equals(u.getStatus())) { error("This account is locked."); return null; }
        if (!Boolean.TRUE.equals(u.getIsEmailVerified())) { error("Please verify your email address before signing in."); return null; }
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
        ec.redirect(ec.getRequestContextPath() + "/dashboard.xhtml");
    }
    public String getNext() { return next; } public void setNext(String n) { next = n; }
    public String getReason() { return reason; } public void setReason(String r) { reason = r; }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public String register() {
        String e = regEmail.trim().toLowerCase();
        if (!e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { error("Enter a valid email address."); return null; }
        if (!regPhone.matches("^[0-9]{9,11}$")) { error("Phone number must contain 9 to 11 digits."); return null; }
        if (!regPassword.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { error("Password must be at least 8 characters and include an uppercase letter, a lowercase letter, and a number."); return null; }
        if (!regPassword.equals(regConfirm)) { error("Passwords do not match."); return null; }
        if (userFacade.existsBy("email", e, "userID", null)) { error("An account with this email address already exists."); return null; }
        AppUser u = new AppUser();
        u.setEmail(e); u.setFullName(regName.trim()); u.setPhone(regPhone); u.setRole("Student");
        u.setPasswordHash(PasswordUtil.hash(regPassword)); u.setIsEmailVerified(false);
        u.setVerifyCode(String.format("%06d", new java.security.SecureRandom().nextInt(1_000_000)));
        userFacade.create(u);
        awaitingVerify = true;
        info("A verification code has been generated. In the development environment, find it in the VerifyCode field of the AppUser table.");
        return null;
    }

    public String verify() {
        AppUser u = userFacade.findBy("email", regEmail.trim().toLowerCase()).stream().findFirst().orElse(null);
        if (u == null || u.getVerifyCode() == null || !u.getVerifyCode().equals(verifyCode.trim())) { error("The verification code is invalid."); return null; }
        u.setIsEmailVerified(true); u.setVerifyCode(null); userFacade.edit(u);
        Student s = new Student();
        s.setUser(u);
        s.setStudentCode("SV" + String.format("%06d", u.getUserID()));
        studentFacade.create(s);
        awaitingVerify = false;
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        info("Your email address has been verified. Please sign in.");
        return "/login?faces-redirect=true";
    }

    public boolean isLoggedIn() { return user != null; }
    public boolean hasRole(String... roles) { if (user == null) return false; for (String r : roles) if (r.equals(user.getRole())) return true; return false; }
    public void refresh(AppUser u) { user = u; }
    public AppUser getUser() { return user; }
    public boolean isAwaitingVerify() { return awaitingVerify; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public String getRegName() { return regName; } public void setRegName(String v) { regName = v; }
    public String getRegEmail() { return regEmail; } public void setRegEmail(String v) { regEmail = v; }
    public String getRegPhone() { return regPhone; } public void setRegPhone(String v) { regPhone = v; }
    public String getRegPassword() { return regPassword; } public void setRegPassword(String v) { regPassword = v; }
    public String getRegConfirm() { return regConfirm; } public void setRegConfirm(String v) { regConfirm = v; }
    public String getVerifyCode() { return verifyCode; } public void setVerifyCode(String v) { verifyCode = v; }
}
