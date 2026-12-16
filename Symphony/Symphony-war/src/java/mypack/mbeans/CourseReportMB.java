//-------------------------- MAIN ----------------------------//
//  Filename	:	CourseReportMB.java
//  Purpose		:	UC16.1-16.4 Course reports by role: Advisor (enrollment), Faculty (own classes: attendance, final), Admin (all, plus evaluations and export).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC16.1-16.4 Course reports by role: Advisor (enrollment), Faculty (own classes: attendance, final), Admin (all, plus evaluations and export). */
@Named("courseReportMB")
@ViewScoped
public class CourseReportMB implements java.io.Serializable {
    @EJB private CourseReportService service;
    @EJB private FacultyFacade faculties;
    @Inject private AuthMB auth;
    private String type = "enroll";

    public List<SelectItem> getTypes() {
        List<SelectItem> l = new ArrayList<>();
        if (auth.hasRole("Admin", "Advisor")) l.add(new SelectItem("enroll", "Statistics Enrollment"));
        if (auth.hasRole("Admin", "Faculty")) { l.add(new SelectItem("att", "Statistics Attendance")); l.add(new SelectItem("final", "Information tAction and Final Score")); }
        if (auth.hasRole("Admin")) l.add(new SelectItem("eval", "Evaluation Instructor"));
        return l;
    }
    public List<String[]> getRows() {
        if (getTypes().stream().noneMatch(s -> s.getValue().equals(type))) return List.of();
        Faculty only = auth.hasRole("Faculty") ? faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null) : null;
        if (auth.hasRole("Faculty") && only == null) return List.of();
        return service.report(type, only);
    }
    public String show() { return null; }
    public String getType() { return type; } public void setType(String t) { type = t; }
}
