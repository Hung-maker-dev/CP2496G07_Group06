//-------------------------- MAIN ----------------------------//
//  Filename	:	AttendanceMB.java
//  Purpose		:	UC14.1 Take Attendance (Faculty, with absence warning) and UC14.10 View Attendance and Comments (Student).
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

/** UC14.1 Take Attendance (Faculty, with absence warning) and UC14.10 View Attendance and Comments (Student). */
@Named("attendanceMB")
@ViewScoped
public class AttendanceMB extends LearningBase {
    @EJB private ClassSessionFacade sessions;
    @EJB private AttendanceFacade attendance;
    @EJB private StudentFeedbackFacade feedbacks;
    @EJB private SystemParameterFacade params;
    private ClassSession session;
    private Map<Integer, String> status = new HashMap<>(), note = new HashMap<>();

    public List<ClassSession> getSessions() { return cls == null || !classOk() ? List.of() : sessions.findBy("clazz", cls).stream().sorted(Comparator.comparing(ClassSession::getSessionDate)).toList(); }
    public List<Student> getRows() {
        return cls == null || !classOk() ? List.of() : enrollments.findBy("clazz", cls).stream().filter(e -> "Enrolled".equals(e.getStatus())).map(Enrollment::getStudent).sorted(Comparator.comparing(Student::getStudentCode)).toList();
    }
    public String select(ClassSession s) {
        session = s; status.clear(); note.clear();
        for (Attendance a : attendance.findBy("session", s)) { status.put(a.getStudent().getStudentID(), a.getStatus()); note.put(a.getStudent().getStudentID(), a.getNote()); }
        return null;
    }
    public String save() {
        if (!auth.hasRole("Faculty") || session == null || !classOk() || !session.getClazz().equals(cls)) { msg(false, "Please Select session Learning of Class You Currently teach"); return null; }
        if (session.getSessionDate().isAfter(LocalDate.now())) { msg(false, "Not can Attendance session Learning No information ra"); return null; }
        List<Student> rows = getRows(); Set<String> ok = Set.of("Present", "Absent", "Late", "Excused");
        for (Student s : rows) {
            String st = status.get(s.getStudentID());
            if (st == null || !ok.contains(st)) { msg(false, "No Select Status for " + s.getUser().getFullName()); return null; }
            String n = note.get(s.getStudentID()); if (n != null && n.length() > 255) { msg(false, "Notes of " + s.getUser().getFullName() + " Maximum 255 registration auto"); return null; }
        }
        Map<Integer, Attendance> old = attendance.findBy("session", session).stream().collect(Collectors.toMap(a -> a.getStudent().getStudentID(), a -> a));
        for (Student s : rows) {
            Attendance a = old.get(s.getStudentID()); boolean isNew = a == null;
            if (isNew) { a = new Attendance(); a.setSession(session); a.setStudent(s); }
            a.setStatus(status.get(s.getStudentID())); String n = note.get(s.getStudentID()); a.setNote(n == null || n.isBlank() ? null : n.trim());
            if (isNew) attendance.create(a); else attendance.edit(a);
        }
        ClassSession cs = sessions.find(session.getSessionID()); cs.setStatus("Done"); sessions.edit(cs);
        SystemParameter p = params.find("AbsenceWarningRate"); double limit = p == null ? 20 : Double.parseDouble(p.getParamValue());
        long held = sessions.findBy("clazz", cls).stream().filter(x -> !x.getSessionDate().isAfter(LocalDate.now())).count();
        List<String> warn = new ArrayList<>();
        for (Student s : rows) {
            long abs = attendance.findBy("student", s).stream().filter(a -> a.getSession().getClazz().equals(cls) && "Absent".equals(a.getStatus())).count();
            if (held > 0 && 100.0 * abs / held > limit) warn.add(s.getUser().getFullName() + " (" + abs + "/" + held + ")");
        }
        msg(true, "Completed Save Attendance" + (warn.isEmpty() ? "" : ". CImage Report Absent Over " + (int) limit + "%: " + String.join(", ", warn)));
        return null;
    }
    /** Student view: own attendance per session. */
    public List<Object[]> getMine() {
        Student s = meStudent(); if (s == null || cls == null || !classOk()) return List.of();
        Map<Integer, Attendance> m = attendance.findBy("student", s).stream().filter(a -> a.getSession().getClazz().equals(cls)).collect(Collectors.toMap(a -> a.getSession().getSessionID(), a -> a));
        return getSessions().stream().map(x -> new Object[]{x, m.get(x.getSessionID())}).toList();
    }
    public List<StudentFeedback> getMyComments() {
        Student s = meStudent(); if (s == null || cls == null || !classOk()) return List.of();
        return feedbacks.findBy("student", s).stream().filter(f -> f.getClazz().equals(cls) && "Comment".equals(f.getFeedbackType())).sorted(Comparator.comparing(StudentFeedback::getFeedbackID).reversed()).toList();
    }
    public ClassSession getSession() { return session; }
    public Map<Integer, String> getStatus() { return status; } public Map<Integer, String> getNote() { return note; }
}
