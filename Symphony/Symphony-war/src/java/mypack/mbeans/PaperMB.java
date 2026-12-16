//-------------------------- MAIN ----------------------------//
//  Filename	:	PaperMB.java
//  Purpose		:	UC19 Exam papers: create by structure (UC19.1), preview (UC19.3), delete (UC19.4), publish (UC19.5, Admin), view (UC19.6, Advisor).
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

/** UC19 Exam papers: create by structure (UC19.1), preview (UC19.3), delete (UC19.4), publish (UC19.5, Admin), view (UC19.6, Advisor). */
@Named("paperMB")
@ViewScoped
public class PaperMB implements Serializable {
    @EJB private ExamPaperFacade papers;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private QuestionOptionFacade options;
    @EJB private SubjectFacade subjects;
    @EJB private ExamTypeFacade types;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    private Subject subject;
    private ExamType type;
    private String title;
    private int nEasy, nMedium, nHard;
    private ExamPaper selected;
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }

    public boolean isCanEdit() { return auth.hasRole("Faculty", "Admin"); }
    public List<Subject> getSubjects() {
        if (!auth.hasRole("Faculty")) return subjects.findAll();
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return subjects.findAll().stream().filter(s -> ids.contains(s.getSubjectID())).toList();
    }
    public List<ExamType> getTypes() { return types.findAll(); }
    public List<ExamPaper> getList() { List<Subject> ok = getSubjects(); return papers.findAll().stream().filter(p -> auth.hasRole("Advisor") || ok.contains(p.getSubject())).sorted(Comparator.comparing(ExamPaper::getPaperID).reversed()).toList(); }

    public String create() {
        if (!isCanEdit() || subject == null || type == null || title == null || title.isBlank() || !getSubjects().contains(subject)) { msg(false, "Please enter Title, Select Course and Exam Type Valid"); return null; }
        if (nEasy < 0 || nMedium < 0 || nHard < 0 || nEasy + nMedium + nHard < 1) { msg(false, "Number Question Each Level difficulty Not is information and Total must From 1"); return null; }
        List<Question> forsen = new ArrayList<>(); Random rnd = new Random();
        String[] lv = {"Easy", "Medium", "Hard"}; int[] need = {nEasy, nMedium, nHard};
        for (int i = 0; i < 3; i++) {
            final String d = lv[i];
            List<Question> pool = new ArrayList<>(questions.findBy("subject", subject).stream().filter(q -> "Active".equals(q.getStatus()) && d.equals(q.getDifficulty())).toList());
            if (pool.size() < need[i]) { msg(false, "Bank only Has " + pool.size() + " Question " + d + " Currently active Activity (need " + need[i] + ")"); return null; }
            Collections.shuffle(pool, rnd); forsen.addAll(pool.subList(0, need[i]));
        }
        ExamPaper p = new ExamPaper(); p.setSubject(subject); p.setExamType(type); p.setTitle(title.trim()); p.setCreatedBy(auth.getUser()); papers.create(p);
        BigDecimal each = type.getMaxScore().divide(BigDecimal.valueOf(forsen.size()), 2, RoundingMode.DOWN), used = BigDecimal.ZERO;
        for (int i = 0; i < forsen.size(); i++) {
            BigDecimal m = i == forsen.size() - 1 ? type.getMaxScore().subtract(used) : each; used = used.add(m);
            ExamPaperQuestion pq = new ExamPaperQuestion(); pq.setPaperID(p.getPaperID()); pq.setQuestionID(forsen.get(i).getQuestionID()); pq.setMark(m); pq.setSortOrder(i + 1); paperQs.create(pq);
        }
        title = null; nEasy = nMedium = nHard = 0; msg(true, "Completed Create Exam Paper with " + forsen.size() + " Question"); return null;
    }
    public String preview(ExamPaper p) { selected = p; return null; }
    public List<Object[]> getPreview() {
        if (selected == null) return List.of();
        return paperQs.findBy("paperID", selected.getPaperID()).stream().sorted(Comparator.comparing(ExamPaperQuestion::getSortOrder)).map(pq -> {
            Question q = questions.find(pq.getQuestionID());
            return new Object[]{pq.getSortOrder(), q.getContent(), pq.getMark(), options.findBy("question", q).stream().sorted(Comparator.comparing(QuestionOption::getSortOrder)).toList()};
        }).toList();
    }
    public String delete(ExamPaper p) {
        if (!isCanEdit()) return null;
        String err = papers.deleteSafely(p.getPaperID()); msg(err == null, err == null ? "Completed Delete Exam Paper" : err.replace("Version ghi contact Overview", "Exam Currently User Paper This")); selected = null; return null;
    }
    public String publish(ExamPaper p) {
        if (!auth.hasRole("Admin")) return null;
        ExamPaper x = papers.find(p.getPaperID()); x.setIsPublished(!Boolean.TRUE.equals(x.getIsPublished())); papers.edit(x); return null;
    }
    public Subject getSubject() { return subject; } public void setSubject(Subject v) { subject = v; }
    public ExamType getType() { return type; } public void setType(ExamType v) { type = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public int getNEasy() { return nEasy; } public void setNEasy(int v) { nEasy = v; }
    public int getNMedium() { return nMedium; } public void setNMedium(int v) { nMedium = v; }
    public int getNHard() { return nHard; } public void setNHard(int v) { nHard = v; }
}
