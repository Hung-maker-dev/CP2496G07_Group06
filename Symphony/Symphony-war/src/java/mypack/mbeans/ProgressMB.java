//-------------------------- MAIN ----------------------------//
//  Filename	:	ProgressMB.java
//  Purpose		:	UC14.9 Write Student Comments (Faculty) and UC14.11 Monitor Class Progress (Faculty, Admin).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC14.9 Write Student Comments (Faculty) and UC14.11 Monitor Class Progress (Faculty, Admin). */
@Named("progressMB")
@ViewScoped
public class ProgressMB extends LearningBase {
    @EJB private AttendanceFacade attendance;
    @EJB private AssignmentFacade assignments;
    @EJB private AssignmentSubmissionFacade submissions;
    @EJB private ClassSessionFacade sessions;
    @EJB private StudentFeedbackFacade feedbacks;
    @EJB private SystemParameterFacade params;
    private Student student;
    private String text;
    private List<Object[]> cache; private Clazz cacheCls;

    @Override public List<Clazz> getMyClasses() { return auth.hasRole("Admin") ? classes.findAll() : super.getMyClasses(); }

    /** Row: student, present, absent, late, excused, absence rate %, warning, submitted, total assignments, average grade. */
    public List<Object[]> getRows() {
        if (cls == null || !classOk()) return List.of();
        if (cache != null && cls.equals(cacheCls)) return cache;
        SystemParameter p = params.find("AbsenceWarningRate"); double limit = p == null ? 20 : Double.parseDouble(p.getParamValue());
        long held = sessions.findBy("clazz", cls).stream().filter(x -> !x.getSessionDate().isAfter(java.time.LocalDate.now())).count();
        List<Assignment> as = assignments.findBy("clazz", cls); cache = new ArrayList<>(); cacheCls = cls;
        for (Enrollment e : enrollments.findBy("clazz", cls)) {
            if (!"Enrolled".equals(e.getStatus())) continue;
            Student s = e.getStudent();
            List<Attendance> at = attendance.findBy("student", s).stream().filter(a -> a.getSession().getClazz().equals(cls)).toList();
            long pr = at.stream().filter(a -> "Present".equals(a.getStatus())).count(), ab = at.stream().filter(a -> "Absent".equals(a.getStatus())).count();
            long la = at.stream().filter(a -> "Late".equals(a.getStatus())).count(), ex = at.stream().filter(a -> "Excused".equals(a.getStatus())).count();
            double rate = held == 0 ? 0 : 100.0 * ab / held;
            List<AssignmentSubmission> subs = submissions.findBy("student", s).stream().filter(x -> as.contains(x.getAssignment())).toList();
            double avg = subs.stream().filter(x -> x.getGrade() != null).mapToDouble(x -> x.getGrade().doubleValue()).average().orElse(Double.NaN);
            cache.add(new Object[]{s, pr, ab, la, ex, String.format("%.1f", rate), rate > limit, subs.size(), as.size(), Double.isNaN(avg) ? "-" : String.format("%.2f", avg)});
        }
        return cache;
    }
    public String saveComment() {
        Faculty f = meFaculty();
        if (!auth.hasRole("Faculty") || f == null || !classOk() || student == null) { msg(false, "Please Select Class of You and One Student"); return null; }
        if (getRows().stream().noneMatch(r -> r[0].equals(student))) { msg(false, "Student Not information Class This"); return null; }
        if (text == null || text.trim().length() < 5 || text.length() > 1000) { msg(false, "Feedback must From 5 To 1000 registration auto"); return null; }
        StudentFeedback x = new StudentFeedback(); x.setClazz(cls); x.setStudent(student); x.setFaculty(f); x.setFeedbackType("Comment"); x.setContent(text.trim()); feedbacks.create(x);
        text = null; student = null; msg(true, "Completed Save Feedback"); return null;
    }
    public List<StudentFeedback> getComments() {
        return cls == null || !classOk() ? List.of() : feedbacks.findBy("clazz", cls).stream().filter(f -> "Comment".equals(f.getFeedbackType())).sorted(Comparator.comparing(StudentFeedback::getFeedbackID).reversed()).toList();
    }
    public List<Student> getStudents() { return getRows().stream().map(r -> (Student) r[0]).toList(); }
    public Student getStudent() { return student; } public void setStudent(Student s) { student = s; }
    public String getText() { return text; } public void setText(String t) { text = t; }
}
