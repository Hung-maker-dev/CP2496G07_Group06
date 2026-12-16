//-------------------------- MAIN ----------------------------//
//  Filename	:	ResultEntryMB.java
//  Purpose		:	UC23.4 Enter Exam Results (Faculty: final exams; Advisor: other exams) with automatic placement suggestion (UC23.5).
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.SheetReader;

/** UC23.4 Enter Exam Results (Faculty: final exams; Advisor: other exams) with automatic placement suggestion (UC23.5). */
@Named("resultEntryMB")
@ViewScoped
public class ResultEntryMB implements Serializable {
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private ExamResultFacade results;
    @EJB private SubjectLevelFacade levels;
    @Inject private AuthMB auth;
    private Exam exam;
    private Map<Integer, String> scores = new HashMap<>();
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public List<Exam> getExams() {
        boolean fac = auth.hasRole("Faculty");
        return exams.findAll().stream().filter(e -> !"Draft".equals(e.getStatus()) && (fac == "Final".equals(e.getExamType().getTypeName()))).sorted(Comparator.comparing(Exam::getTitle)).toList();
    }
    public List<ExamApplication> getRows() {
        if (exam == null) return List.of();
        return apps.findBy("exam", exam).stream().filter(a -> "Accepted".equals(a.getStatus()) && results.findBy("application", a).isEmpty()).toList();
    }
    public String save() {
        if (exam == null || !getExams().contains(exam)) { msg(false, "Please Select Exam"); return null; }
        BigDecimal max = exam.getExamType().getMaxScore(); int n = 0;
        SubjectLevel adv = levels.findBy("subject", exam.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null);
        for (ExamApplication a : getRows()) {
            String v = scores.get(a.getApplicationID()); if (v == null || v.isBlank()) continue;
            BigDecimal sc;
            try { sc = new BigDecimal(v.trim()).setScale(2, RoundingMode.HALF_UP); } catch (NumberFormatException e) { msg(false, "Score of " + a.getStudent().getUser().getFullName() + " Not must is Number"); return null; }
            if (sc.signum() < 0 || sc.compareTo(max) > 0) { msg(false, "Score of " + a.getStudent().getUser().getFullName() + " must From 0 To " + max); return null; }
            ExamResult r = new ExamResult(); r.setApplication(a); r.setScore(sc); r.setEnteredBy(auth.getUser());
            String type = exam.getExamType().getTypeName();
            if ("Entrance".equals(type)) r.setSuggestedLevel(adv != null && sc.compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic");
            if ("Final".equals(type) && exam.getExamType().getPassMark() != null) r.setIsPassed(sc.compareTo(exam.getExamType().getPassMark()) >= 0);
            a.setAttendanceStatus("Present"); apps.edit(a); results.create(r); n++;
        }
        scores.clear(); msg(true, "Completed Save " + n + " Results"); return null;
    }

    private transient jakarta.servlet.http.Part file;
    public jakarta.servlet.http.Part getFile() { return file; } public void setFile(jakarta.servlet.http.Part f) { file = f; }
    public String getAccept() { return ".xlsx,.csv"; }
    /** UC23.4 import: columns RollNumber, Score. Valid rows are saved; unknown roll numbers are reported. */
    public String importFile() throws Exception {
        if (exam == null || !getExams().contains(exam)) { msg(false, "Please Select Exam Before khi enter File"); return null; }
        List<String[]> rows;
        try { rows = SheetReader.read(file); } catch (IllegalArgumentException e) { msg(false, e.getMessage()); return null; } catch (java.io.IOException e) { msg(false, "Not read is File"); return null; }
        Map<String, ExamApplication> byRoll = getRows().stream().collect(Collectors.toMap(a -> a.getRollNumber().toUpperCase(), a -> a)); scores.clear(); int bad = 0;
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i); if (i == 0 && r.length > 0 && r[0].equalsIgnoreCase("RollNumber")) continue;
            ExamApplication a = r.length < 2 ? null : byRoll.get(r[0].trim().toUpperCase());
            if (a == null) { bad++; if (bad <= 5) msg(false, "Information " + (i + 1) + ": Candidate Number Not Has in List book pending enter Score"); continue; }
            scores.put(a.getApplicationID(), r[1].trim());
        }
        if (bad > 0) { msg(false, bad + " information Invalid, No Save Score which. Information Edit File then enter again"); scores.clear(); return null; }
        return save();
    }
    public Exam getExam() { return exam; } public void setExam(Exam e) { exam = e; }
    public Map<Integer, String> getScores() { return scores; }
}
