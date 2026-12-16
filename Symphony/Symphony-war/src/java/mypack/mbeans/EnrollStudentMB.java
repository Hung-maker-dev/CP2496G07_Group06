//-------------------------- MAIN ----------------------------//
//  Filename	:	EnrollStudentMB.java
//  Purpose		:	UC13.1 Request Enrollment (includes UC23.2 view result and suggested level) and UC13.3 View Enrollment Status.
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
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC13.1 Request Enrollment (includes UC23.2 view result and suggested level) and UC13.3 View Enrollment Status. */
@Named("enrollStudentMB")
@ViewScoped
public class EnrollStudentMB implements Serializable {
    @EJB private StudentFacade students;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private ClazzFacade classes;
    @EJB private EnrollmentFacade enrollments;
    @EJB private SubjectLevelFacade levels;
    @EJB private SystemParameterFacade params;
    @Inject private AuthMB auth;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private Student me() { return students.findBy("user", auth.getUser()).stream().findFirst().orElse(null); }
    private static boolean active(Enrollment e) { return "Reserved".equals(e.getStatus()) || "Enrolled".equals(e.getStatus()); }
    private static boolean resultAvailable(ExamApplication a) {
        return Boolean.TRUE.equals(a.getExam().getResultsPublished())
                || ("Online".equals(a.getExam().getMode()) && a.getSubmittedAt() != null);
    }

    /** Published results of the logged-in candidate. */
    public List<ExamResult> getResults() {
        Student s = me(); if (s == null) return List.of();
        List<ExamResult> out = new ArrayList<>();
        for (ExamApplication a : apps.findBy("student", s)) {
            if ("Entrance".equals(a.getExam().getExamType().getTypeName()) && resultAvailable(a)) out.addAll(results.findBy("application", a));
        }
        return out;
    }
    public long seats(Clazz c) { return c.getCapacity() - enrollments.findBy("clazz", c).stream().filter(EnrollStudentMB::active).count(); }
    public List<Clazz> eligible(ExamResult r) {
        if (r.getSuggestedLevel() == null) return List.of();
        Subject sub = r.getApplication().getExam().getPaper().getSubject();
        return classes.findBy("status", "Open").stream().filter(c -> c.getSubject().equals(sub) && c.getLevel().equals(r.getSuggestedLevel()) && seats(c) > 0).toList();
    }
    public SubjectLevel fee(Clazz c) { return levels.findBy("subject", c.getSubject()).stream().filter(l -> l.getLevel().equals(c.getLevel())).findFirst().orElse(null); }

    public String request(ExamResult r, Clazz c) {
        if (r == null || c == null || r.getResultID() == null || c.getClassID() == null) { msg(false, "Please Select Results and Class Valid"); return null; }
        Student s = me(); ExamResult result = results.find(r.getResultID()); Clazz cl = classes.find(c.getClassID());
        if (s == null) { msg(false, "Not Found Profile Student"); return null; }
        if (result == null || cl == null || !result.getApplication().getStudent().equals(s)
                || !resultAvailable(result.getApplication())
                || result.getSuggestedLevel() == null
                || !result.getApplication().getExam().getPaper().getSubject().equals(cl.getSubject())
                || !result.getSuggestedLevel().equals(cl.getLevel())) {
            msg(false, "Results Not enough Requirements to Registration Class Completed Select"); return null;
        }
        if (!"Open".equals(cl.getStatus()) || seats(cl) <= 0) { msg(false, "Class Completed Close Registration or information seat"); return null; }
        List<Enrollment> mine = enrollments.findBy("student", s);
        if (mine.stream().anyMatch(e -> active(e) && e.getClazz().getSubject().equals(cl.getSubject()))) { msg(false, "You Completed Has Registration information validity capacity for Course This"); return null; }
        SystemParameter p = params.find("PaymentDeadlineDays");
        int days = p == null ? 1 : Integer.parseInt(p.getParamValue().trim());
        LocalDateTime deadline = cl.getStartDate().atStartOfDay().minusDays(days);
        if (!deadline.isAfter(LocalDateTime.now())) { msg(false, "Completed Over deadline Registration Class This"); return null; }
        SubjectLevel l = fee(cl);
        if (l == null) { msg(false, "Course No Configuration Tuition"); return null; }
        Enrollment e = mine.stream().filter(x -> x.getClazz().equals(cl)).findFirst().orElse(null);
        if (e != null && !"Cancelled".equals(e.getStatus())) { msg(false, "You Completed Registration Class This"); return null; }
        if (e == null) { e = new Enrollment(); e.setStudent(s); e.setClazz(cl); }
        e.setApplication(result.getApplication()); e.setTuitionFee(l.getTuitionFee()); e.setStatus("Reserved"); e.setPaymentDeadline(deadline);
        if (e.getEnrollmentID() == null) enrollments.create(e); else enrollments.edit(e);
        msg(true, "Completed hold seat. Please Close Tuition Before " + deadline.toLocalDate()); return null;
    }
    private String reason;
    /** UC23.3 Request Result Re-check. */
    public String requestRecheck(ExamResult r) {
        ExamResult x = results.find(r.getResultID()); Student s = me();
        if (s == null || !x.getApplication().getStudent().equals(s) || !Boolean.TRUE.equals(x.getApplication().getExam().getResultsPublished())) { msg(false, "Not can Recheck Results This"); return null; }
        if (!"None".equals(x.getRecheckStatus())) { msg(false, "Results This Completed is Submit request request Recheck"); return null; }
        if (reason == null || reason.trim().length() < 10 || reason.length() > 255) { msg(false, "Management do Recheck must From 10 To 255 registration auto"); return null; }
        x.setRecheckStatus("Pending"); x.setRecheckReason(reason.trim()); results.edit(x); reason = null; msg(true, "Completed Submit request request Recheck"); return null;
    }
    public String getReason() { return reason; } public void setReason(String v) { reason = v; }
    public List<Enrollment> getMine() {
        Student s = me(); if (s == null) return List.of();
        return enrollments.findBy("student", s).stream().sorted(Comparator.comparing(Enrollment::getEnrollmentID).reversed()).toList();
    }
}
