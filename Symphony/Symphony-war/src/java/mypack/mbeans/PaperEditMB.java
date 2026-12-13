//-------------------------- MAIN ----------------------------//
//  Filename	:	PaperEditMB.java
//  Purpose		:	UC19.2 Update Exam Paper (Faculty: own subjects, Admin): change questions, order and marks. Locked once candidates registered for an exam using the paper.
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
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.*;

/** UC19.2 Update Exam Paper (Faculty: own subjects, Admin): change questions, order and marks. Locked once candidates registered for an exam using the paper. */
@Named("paperEditMB")
@ViewScoped
public class PaperEditMB implements Serializable {
    @EJB private ExamPaperFacade papers;
    @EJB private ExamPaperQuestionFacade paperQs;
    @EJB private QuestionFacade questions;
    @EJB private ExamFacade exams;
    @EJB private ExamApplicationFacade apps;
    @EJB private SubjectFacade subjects;
    @EJB private FacultyFacade faculties;
    @EJB private FacultySubjectFacade teach;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private ExamPaper paper;
    private Question addQ;
    private Map<Integer, String> marks = new HashMap<>(), orders = new HashMap<>();
    private Map<Integer, Boolean> removes = new HashMap<>();
    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    public List<Subject> getSubjects() {
        if (!auth.hasRole("Faculty")) return subjects.findAll();
        Set<Integer> ids = faculties.findBy("user", auth.getUser()).stream().findFirst().map(f -> teach.findBy("facultyID", f.getFacultyID()).stream().map(FacultySubject::getSubjectID).collect(Collectors.toSet())).orElse(Set.of());
        return subjects.findAll().stream().filter(s -> ids.contains(s.getSubjectID())).toList();
    }

    public List<ExamPaper> getPapers() { List<Subject> ok = getSubjects(); return papers.findAll().stream().filter(p -> ok.contains(p.getSubject())).sorted(Comparator.comparing(ExamPaper::getTitle)).toList(); }
    public String select(ExamPaper p) { paper = p; load(); return null; }
    private void load() { marks.clear(); orders.clear(); removes.clear(); for (ExamPaperQuestion q : paperQs.findBy("paperID", paper.getPaperID())) { marks.put(q.getQuestionID(), q.getMark().toPlainString()); orders.put(q.getQuestionID(), String.valueOf(q.getSortOrder())); } }
    public boolean isLocked() { return paper != null && exams.findBy("paper", paper).stream().anyMatch(e -> !apps.findBy("exam", e).isEmpty()); }
    public List<Object[]> getRows() { return paper == null ? List.of() : paperQs.findBy("paperID", paper.getPaperID()).stream().sorted(Comparator.comparing(q -> Integer.parseInt(orders.getOrDefault(q.getQuestionID(), String.valueOf(q.getSortOrder()))))).map(q -> new Object[]{q, questions.find(q.getQuestionID())}).toList(); }
    public List<Question> getBank() {
        if (paper == null) return List.of(); Set<Integer> in = paperQs.findBy("paperID", paper.getPaperID()).stream().map(ExamPaperQuestion::getQuestionID).collect(Collectors.toSet());
        return questions.findBy("subject", paper.getSubject()).stream().filter(q -> "Active".equals(q.getStatus()) && !in.contains(q.getQuestionID())).toList();
    }
    public String add() {
        if (paper == null || addQ == null) { msg(false, "Vui lòng chọn đề thi và câu hỏi"); return null; }
        if (isLocked()) { msg(false, "Đề thi đã được dùng trong kỳ thi có thí sinh đăng ký, không thể sửa"); return null; }
        if (!getBank().contains(addQ)) { msg(false, "Câu hỏi không hợp lệ hoặc đã có trong đề"); return null; }
        ExamPaperQuestion q = new ExamPaperQuestion(); q.setPaperID(paper.getPaperID()); q.setQuestionID(addQ.getQuestionID()); q.setMark(BigDecimal.ONE);
        q.setSortOrder(paperQs.findBy("paperID", paper.getPaperID()).stream().mapToInt(ExamPaperQuestion::getSortOrder).max().orElse(0) + 1); paperQs.create(q); addQ = null; load(); msg(true, "Đã thêm câu hỏi, hãy chỉnh điểm rồi lưu"); return null;
    }
    public String save() {
        if (paper == null) return null;
        if (isLocked()) { msg(false, "Đề thi đã được dùng trong kỳ thi có thí sinh đăng ký, không thể sửa"); return null; }
        List<ExamPaperQuestion> all = paperQs.findBy("paperID", paper.getPaperID()), keep = new ArrayList<>(); Map<Integer, BigDecimal> m = new HashMap<>(); Map<Integer, Integer> o = new HashMap<>(); Set<Integer> used = new HashSet<>(); BigDecimal sum = BigDecimal.ZERO;
        for (ExamPaperQuestion q : all) {
            if (Boolean.TRUE.equals(removes.get(q.getQuestionID()))) continue;
            BigDecimal mk; int od;
            try { mk = new BigDecimal(marks.get(q.getQuestionID()).trim()); od = Integer.parseInt(orders.get(q.getQuestionID()).trim()); } catch (RuntimeException e) { msg(false, "Điểm và thứ tự phải là số hợp lệ"); return null; }
            if (mk.signum() <= 0 || od < 1 || !used.add(od)) { msg(false, "Điểm phải lớn hơn 0; thứ tự phải từ 1 và không trùng nhau"); return null; }
            keep.add(q); m.put(q.getQuestionID(), mk); o.put(q.getQuestionID(), od); sum = sum.add(mk);
        }
        if (keep.isEmpty()) { msg(false, "Đề thi phải còn ít nhất một câu hỏi"); return null; }
        BigDecimal max = paper.getExamType().getMaxScore();
        if (sum.compareTo(max) != 0) { msg(false, "Tổng điểm phải bằng thang điểm " + max + " (hiện là " + sum + ")"); return null; }
        for (Exam e : exams.findBy("paper", paper)) if (Boolean.TRUE.equals(e.getIsAdaptive()) && keep.size() < e.getMaxItems()) { msg(false, "Kỳ thi thích ứng \"" + e.getTitle() + "\" cần ít nhất " + e.getMaxItems() + " câu"); return null; }
        for (ExamPaperQuestion q : all) if (!keep.contains(q)) paperQs.remove(q);
        for (ExamPaperQuestion q : keep) { q.setMark(m.get(q.getQuestionID())); q.setSortOrder(o.get(q.getQuestionID())); paperQs.edit(q); }
        audit.log(auth.getUser(), "Update", "ExamPaper", paper.getPaperID(), "Tổng điểm " + sum); msg(true, "Đã lưu đề thi"); load(); return null;
    }
    public ExamPaper getPaper() { return paper; }
    public Question getAddQ() { return addQ; } public void setAddQ(Question q) { addQ = q; }
    public Map<Integer, String> getMarks() { return marks; } public Map<Integer, String> getOrders() { return orders; } public Map<Integer, Boolean> getRemoves() { return removes; }
}
