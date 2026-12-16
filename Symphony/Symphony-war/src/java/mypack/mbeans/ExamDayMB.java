//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamDayMB.java
//  Purpose		:	UC20.9 Allocate Rooms and Seats, UC20.12 Record Exam Attendance (QR), UC20.11 View Invigilation Assignment (Faculty) for offline exams.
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
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC20.9 Allocate Rooms and Seats, UC20.12 Record Exam Attendance (QR), UC20.11 View Invigilation Assignment (Faculty) for offline exams. */
@Named("examDayMB")
@ViewScoped
public class ExamDayMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamSessionFacade sessions;
    @EJB private ExamApplicationFacade apps;
    @EJB private FacultyFacade faculties;
    @Inject private AuthMB auth;
    private Exam exam;
    private ExamSession session;
    private String roll;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    private static LocalDateTime st(ExamSession s) { return s.getSessionDate().atTime(s.getStartTime()); }
    private static LocalDateTime en(ExamSession s) { return s.getSessionDate().atTime(s.getEndTime()); }
    public List<Exam> getExams() { return exams.findAll().stream().filter(e -> "Offline".equals(e.getMode()) && !"Draft".equals(e.getStatus())).sorted(Comparator.comparing(Exam::getTitle)).toList(); }
    public List<ExamSession> getSessions() { return exam == null ? List.of() : sessions.findBy("exam", exam).stream().sorted(Comparator.comparing(ExamDayMB::st)).toList(); }
    public String pick(ExamSession s) { session = s; return null; }
    public List<ExamApplication> getRows() { return session == null ? List.of() : apps.findBy("examSession", session).stream().filter(a -> "Accepted".equals(a.getStatus())).sorted(Comparator.comparing(a -> a.getSeatNumber() == null ? 9999 : a.getSeatNumber())).toList(); }
    private int cap(ExamSession s) { return s.getRoom() == null ? s.getCapacity() : Math.min(s.getCapacity(), s.getRoom().getCapacity()); }

    public String allocate() {
        if (exam == null || !auth.hasRole("Admin", "Advisor")) { msg(false, "Please Select Exam Offline"); return null; }
        List<ExamSession> ss = getSessions();
        if (ss.isEmpty() || ss.stream().anyMatch(s -> s.getRoom() == null)) { msg(false, "All session Exam must Has Exam Room Before khi Seat Allocation"); return null; }
        List<ExamApplication> acc = apps.findBy("exam", exam).stream().filter(a -> "Accepted".equals(a.getStatus())).toList();
        Map<Integer, List<ExamApplication>> by = new LinkedHashMap<>(); ss.forEach(s -> by.put(s.getExamSessionID(), new ArrayList<>()));
        List<ExamApplication> left = new ArrayList<>();
        for (ExamApplication a : acc) { if (a.getExamSession() != null && by.containsKey(a.getExamSession().getExamSessionID())) by.get(a.getExamSession().getExamSessionID()).add(a); else left.add(a); }
        left.sort(Comparator.comparing(ExamApplication::getRollNumber)); int unplaced = 0;
        for (ExamApplication a : left) {
            ExamSession target = ss.stream().filter(s -> by.get(s.getExamSessionID()).size() < cap(s)).findFirst().orElse(null);
            if (target == null) { unplaced++; continue; } a.setExamSession(target); by.get(target.getExamSessionID()).add(a);
        }
        by.values().forEach(l -> { l.sort(Comparator.comparing(ExamApplication::getRollNumber)); int seat = 1; for (ExamApplication a : l) { a.setSeatNumber(seat++); apps.edit(a); } });
        msg(unplaced == 0, unplaced == 0 ? "Completed arrange session Exam, Room and Number seat for " + acc.size() + " candidate Student" : "Completed Seat Allocation information information " + unplaced + " candidate Student No seat (information Capacity All session), information Add session Exam"); return null;
    }
    public String present() {
        if (!auth.hasRole("Advisor") || session == null) { msg(false, "Only Advisor Attendance and must Select session Exam"); return null; }
        if (roll == null || !roll.trim().matches("^[A-Za-z0-9]{3,20}$")) { msg(false, "Candidate Number (QR) Invalid"); return null; }
        ExamApplication a = apps.findBy("rollNumber", roll.trim().toUpperCase()).stream().findFirst().orElse(null);
        if (a == null || !"Accepted".equals(a.getStatus()) || a.getExamSession() == null || !a.getExamSession().equals(session)) { msg(false, "Candidate Student Not information session Exam This"); return null; }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(st(session).minusMinutes(60)) || now.isAfter(en(session))) { msg(false, "Only Attendance From 60 minutes Before Time Exam To information session Exam"); return null; }
        if ("Present".equals(a.getAttendanceStatus())) { msg(false, "Candidate Student Completed is Attendance"); return null; }
        a.setAttendanceStatus("Present"); a.setAttendanceAt(now); apps.edit(a); roll = null; msg(true, "Completed Attendance " + a.getStudent().getUser().getFullName() + " (seat " + a.getSeatNumber() + ")"); return null;
    }
    public String absent() {
        if (!auth.hasRole("Advisor") || session == null) return null;
        if (en(session).isAfter(LocalDateTime.now())) { msg(false, "Only ghi Receive Absent After khi session Exam End"); return null; }
        int n = 0; for (ExamApplication a : getRows()) if (a.getAttendanceStatus() == null) { a.setAttendanceStatus("Absent"); apps.edit(a); n++; }
        msg(true, "Completed ghi Receive " + n + " candidate Student Absent"); return null;
    }
    /** UC20.11: invigilation sessions of the logged-in faculty member. Row: session, candidates. */
    public List<Object[]> getInvigilation() {
        Faculty f = faculties.findBy("user", auth.getUser()).stream().findFirst().orElse(null); if (f == null) return List.of();
        return sessions.findBy("invigilator", f).stream().sorted(Comparator.comparing(ExamDayMB::st)).map(s -> new Object[]{s, apps.findBy("examSession", s).stream().filter(a -> "Accepted".equals(a.getStatus())).count()}).toList();
    }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; }
    public ExamSession getSession() { return session; }
    public String getRoll() { return roll; } public void setRoll(String r) { roll = r; }
}
