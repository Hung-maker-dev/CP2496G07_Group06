//-------------------------- MAIN ----------------------------//
//  Filename	:	AssignmentMB.java
//  Purpose		:	UC14.4 Create, UC14.5 Update, UC14.6 Delete Assignment and UC14.7 Grade Submission (Faculty).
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
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.FileStore;

/** UC14.4 Create, UC14.5 Update, UC14.6 Delete Assignment and UC14.7 Grade Submission (Faculty). */
@Named("assignmentMB")
@ViewScoped
public class AssignmentMB extends LearningBase {
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    private Assignment a = new Assignment();
    private Assignment graded;
    private transient Part file;
    private Map<Integer, String> grades = new HashMap<>(), feedbacks = new HashMap<>();

    public List<Assignment> getList() { return cls == null || !classOk() ? List.of() : assignments.findBy("clazz", cls).stream().sorted(Comparator.comparing(Assignment::getDueDate)).toList(); }
    public String save() {
        if (!classOk()) { msg(false, "Please Select One Class You Currently teach teach"); return null; }
        if (a.getTitle() == null || a.getTitle().isBlank() || a.getTitle().length() > 150) { msg(false, "Title start required and Maximum 150 registration auto"); return null; }
        if (a.getDueDate() == null) { msg(false, "Please enter Due Date (yyyy-MM-dd HH:mm)"); return null; }
        if (a.getAssignmentID() == null && !a.getDueDate().isAfter(LocalDateTime.now())) { msg(false, "Due Date must information future lai"); return null; }
        try {
            if (file != null && file.getSize() > 0) { FileStore.delete(a.getAttachmentUrl()); a.setAttachmentUrl(FileStore.save(file)); }
            if (a.getAssignmentID() == null) { a.setClazz(cls); a.setCreatedBy(meFaculty()); assignments.create(a); } else assignments.edit(a);
            a = new Assignment(); msg(true, "Completed Save Assignment");
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (java.io.IOException e) { msg(false, "Not can Save File, Please information again"); }
        return null;
    }
    public String edit(Assignment x) { a = assignments.find(x.getAssignmentID()); return null; }
    public String reset() { a = new Assignment(); return null; }
    public String delete(Assignment x) {
        if (!submissions.findBy("assignment", x).isEmpty()) { msg(false, "Not can Delete Assignment Completed Has Assignment submit"); return null; }
        Assignment y = assignments.find(x.getAssignmentID()); assignments.remove(y); FileStore.delete(y.getAttachmentUrl()); msg(true, "Completed Delete Assignment"); return null;
    }
    public String select(Assignment x) { graded = x; grades.clear(); feedbacks.clear(); return null; }
    public List<AssignmentSubmission> getSubs() { return graded == null ? List.of() : submissions.findBy("assignment", graded).stream().sorted(Comparator.comparing(s -> s.getStudent().getStudentCode())).toList(); }
    public String saveGrades() {
        int n = 0;
        for (AssignmentSubmission s : getSubs()) {
            String g = grades.get(s.getSubmissionID()); if (g == null || g.isBlank()) continue;
            BigDecimal v;
            try { v = new BigDecimal(g.trim()); } catch (NumberFormatException e) { msg(false, "Score of " + s.getStudent().getUser().getFullName() + " Not must is Number"); return null; }
            if (v.signum() < 0 || v.compareTo(BigDecimal.TEN) > 0) { msg(false, "Score must From 0 To 10 (" + s.getStudent().getUser().getFullName() + ")"); return null; }
            s.setGrade(v); s.setFeedback(feedbacks.get(s.getSubmissionID())); s.setGradedAt(LocalDateTime.now()); submissions.edit(s); n++;
        }
        msg(true, "Completed grade " + n + " Assignment"); grades.clear(); feedbacks.clear(); return null;
    }
    public String name(String stored) { return FileStore.displayName(stored); }
    public Assignment getA() { return a; } public Assignment getGraded() { return graded; }
    public Part getFile() { return file; } public void setFile(Part p) { file = p; }
    public Map<Integer, String> getGrades() { return grades; } public Map<Integer, String> getFeedbacks() { return feedbacks; }
}
