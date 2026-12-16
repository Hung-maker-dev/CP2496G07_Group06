//-------------------------- MAIN ----------------------------//
//  Filename	:	ResetMB.java
//  Purpose		:	UC02.3 Reset Password: request a token, then set a new password (token valid 30 minutes).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

/** UC02.3 Reset Password: request a token, then set a new password (token valid 30 minutes). */
@Named("resetMB")
@ViewScoped
public class ResetMB implements Serializable {
    @EJB private AppUserFacade users;
    private String Email, token, newPw, confirmPw;
    private boolean step2;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private AppUser byEmail() { return users.findBy("email", Email.trim().toLowerCase()).stream().findFirst().orElse(null); }
    public String request() {
        AppUser u = byEmail();
        if (u != null) { u.setResetToken(UUID.randomUUID().toString().substring(0, 8)); u.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30)); users.edit(u); }
        step2 = true; msg(true, "If Email exist information, Code book again Password Completed is Submit (development environment dev: View column ResetToken in Versiong AppUser)"); return null;
    }
    public String reset() {
        AppUser u = byEmail();
        if (u == null || u.getResetToken() == null || !u.getResetToken().equals(token.trim()) || u.getResetTokenExpiry().isBefore(LocalDateTime.now())) { msg(false, "Code Not Correct or Completed information deadline"); return null; }
        if (!newPw.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { msg(false, "Password New Minimum 8 registration auto, including characters hoa, characters Standard and Number"); return null; }
        if (!newPw.equals(confirmPw)) { msg(false, "Password enter again Not match"); return null; }
        u.setPasswordHash(PasswordUtil.hash(newPw)); u.setResetToken(null); u.setResetTokenExpiry(null); users.edit(u);
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        msg(true, "Completed book again Password, Please Log In"); return "/login?faces-redirect=true";
    }
    public boolean isStep2() { return step2; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getToken() { return token; } public void setToken(String v) { token = v; }
    public String getNewPw() { return newPw; } public void setNewPw(String v) { newPw = v; }
    public String getConfirmPw() { return confirmPw; } public void setConfirmPw(String v) { confirmPw = v; }
}
