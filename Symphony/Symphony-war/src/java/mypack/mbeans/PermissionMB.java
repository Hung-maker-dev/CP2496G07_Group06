//-------------------------- MAIN ----------------------------//
//  Filename	:	PermissionMB.java
//  Purpose		:	UC03.7 Edit Permission Matrix: rights of each role per function group (UC03..UC31).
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

/** UC03.7 Edit Permission Matrix: rights of each role per function group (UC03..UC31). */
@Named("permMB")
@ViewScoped
public class PermissionMB implements Serializable {
    @EJB private RolePermissionFacade facade;
    @Inject private AuthMB auth;
    @Inject private mypack.util.AuditService audit;
    private String role = "Advisor";
    private List<RolePermission> rows;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    @jakarta.annotation.PostConstruct public void load() {
        rows = new ArrayList<>();
        for (int i = 3; i <= 31; i++) {
            String code = String.format("UC%02d", i);
            RolePermission p = facade.find(new RolePermission.Pk(role, code));
            if (p == null) { p = new RolePermission(); p.setRole(role); p.setFunctionCode(code); }
            rows.add(p);
        }
    }
    public void roleChanged(jakarta.faces.event.ValueChangeEvent e) { role = (String) e.getNewValue(); load(); }
    public String save() {
        for (RolePermission p : rows) facade.edit(p);
        audit.log(auth.getUser(), "Update", "RolePermission", null, "Role " + role);
        msg(true, "Completed Save ma matrix Permissions of Role " + role); load(); return null;
    }
    public List<String> getRoles() { return List.of("Student", "Faculty", "Advisor", "Admin"); }
    public List<RolePermission> getRows() { return rows; }
    public String functionName(String code) {
        return switch (code) {
            case "UC03" -> "Management Account and Permissions";
            case "UC04" -> "Profile Student";
            case "UC05" -> "Banner";
            case "UC06" -> "Frequently Asked Questions";
            case "UC07" -> "News";
            case "UC08" -> "Branch";
            case "UC09" -> "Advising";
            case "UC10" -> "Configuration and Backup";
            case "UC11" -> "Course and Level";
            case "UC12" -> "Class";
            case "UC13" -> "Enrollment";
            case "UC14" -> "Learning Activity";
            case "UC15" -> "Results and Certificate";
            case "UC16" -> "Report report Course";
            case "UC17" -> "Question Bank";
            case "UC18" -> "Exam Type";
            case "UC19" -> "Exam Paper";
            case "UC20" -> "Exam and session Exam";
            case "UC21" -> "Exam Registration";
            case "UC22" -> "Exam online online";
            case "UC23" -> "Exam Results and Class Placement";
            case "UC24" -> "Exam Statistics";
            case "UC25" -> "Profile Instructor";
            case "UC26" -> "Assignment teach teach";
            case "UC27" -> "Classroom";
            case "UC28" -> "Timetable";
            case "UC29" -> "Lab and Library";
            case "UC30" -> "Tuition and Payment";
            case "UC31" -> "Report report Total valid";
            default -> code;
        };
    }
    public String getRole() { return role; } public void setRole(String r) { role = r; }
}
