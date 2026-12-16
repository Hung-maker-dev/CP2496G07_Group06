//-------------------------- MAIN ----------------------------//
//  Filename	:	ProfileMB.java
//  Purpose		:	UC03.1 Manage Profile (all roles): personal data and password.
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
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.Serializable;
import java.time.*;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;
import mypack.util.FileStore;

/** UC03.1 Manage Profile (all roles): personal data and password. */
@Named("profileMB")
@ViewScoped
public class ProfileMB implements Serializable {
    @EJB private AppUserFacade users;
    @Inject private AuthMB auth;
    private AppUser u;
    private transient Part photoFile;
    private String oldPw, newPw, confirmPw;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    @jakarta.annotation.PostConstruct public void init() { u = users.find(auth.getUser().getUserID()); }
    public String save() {
        if (u.getFullName() == null || u.getFullName().isBlank()) { msg(false, "Last name Name Not is to available"); return null; }
        if (u.getPhone() != null && !u.getPhone().isBlank() && !u.getPhone().matches("^[0-9]{9,11}$")) { msg(false, "Phone Number must including 9-11 characters Number"); return null; }
        if (u.getPhone() != null && u.getPhone().isBlank()) u.setPhone(null);
        String oldPhoto = u.getPhotoUrl(), newPhoto = null;
        try {
            if (photoFile != null && photoFile.getSize() > 0) { newPhoto = FileStore.saveImage(photoFile); u.setPhotoUrl(newPhoto); }
            u = users.edit(u); auth.refresh(u);
        } catch (IOException | RuntimeException ex) {
            FileStore.delete(newPhoto); u.setPhotoUrl(oldPhoto); msg(false, "Not can Update Profile Photo: " + ex.getMessage()); return null;
        }
        if (newPhoto != null && oldPhoto != null && !oldPhoto.equals(newPhoto)) FileStore.delete(oldPhoto);
        photoFile = null; msg(true, "Completed Update Profile"); return null;
    }
    public String changePassword() {
        if (!PasswordUtil.verify(oldPw, u.getPasswordHash())) { msg(false, "Password Current Not Correct"); return null; }
        if (!newPw.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) { msg(false, "Password New Minimum 8 registration auto, including characters hoa, characters Standard and Number"); return null; }
        if (!newPw.equals(confirmPw)) { msg(false, "Password enter again Not match"); return null; }
        u.setPasswordHash(PasswordUtil.hash(newPw)); u = users.edit(u); oldPw = newPw = confirmPw = null; msg(true, "Completed change Password"); return null;
    }
    public AppUser getU() { return u; }
    public Part getPhotoFile() { return photoFile; } public void setPhotoFile(Part v) { photoFile = v; }
    public String getPhotoAccept() { return FileStore.IMAGE_ACCEPT; }
    public String getPhotoSrc() {
        if (u == null || u.getPhotoUrl() == null) return null;
        if (u.getPhotoUrl().startsWith("https://") || u.getPhotoUrl().startsWith("http://")) return u.getPhotoUrl();
        return FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath() + "/user-photo?id=" + u.getUserID();
    }
    public String getOldPw() { return oldPw; } public void setOldPw(String v) { oldPw = v; }
    public String getNewPw() { return newPw; } public void setNewPw(String v) { newPw = v; }
    public String getConfirmPw() { return confirmPw; } public void setConfirmPw(String v) { confirmPw = v; }
}
