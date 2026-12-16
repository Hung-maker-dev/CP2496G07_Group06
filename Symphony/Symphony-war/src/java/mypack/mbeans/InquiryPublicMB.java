//-------------------------- MAIN ----------------------------//
//  Filename	:	InquiryPublicMB.java
//  Purpose		:	UC09.1 Send Inquiry (visitor, no login).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC09.1 Send Inquiry (visitor, no login). */
@Named("inquiryPublicMB")
@ViewScoped
public class InquiryPublicMB implements Serializable {
    @EJB private InquiryFacade inquiryFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private SubjectFacade subjectFacade;
    private String name, Email, phone, message;
    private Branch branch;
    private Subject subject;

    private void err(String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, m, null)); }

    public String send() {
        if (!Email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) { err("Email Invalid"); return null; }
        if (phone != null && !phone.isBlank() && !phone.matches("^[0-9]{9,11}$")) { err("Phone Number must including 9-11 characters Number"); return null; }
        Inquiry q = new Inquiry();
        q.setFullName(name.trim()); q.setEmail(Email.trim()); q.setPhone(phone == null || phone.isBlank() ? null : phone);
        q.setBranch(branch); q.setSubject(subject); q.setMessage(message.trim());
        inquiryFacade.create(q);
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Information information You, information My will contact system information", null));
        name = Email = phone = message = null; branch = null; subject = null;
        return null;
    }
    public List<Branch> getBranches() { return branchFacade.findBy("status", "Active"); }
    public List<Subject> getSubjects() { return subjectFacade.findBy("status", "Published"); }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return Email; } public void setEmail(String v) { Email = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public String getMessage() { return message; } public void setMessage(String v) { message = v; }
    public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch = v; }
    public Subject getSubject() { return subject; } public void setSubject(Subject v) { subject = v; }
}
