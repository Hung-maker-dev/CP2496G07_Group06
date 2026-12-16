//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("examMB")
@ViewScoped
public class ExamMB extends CrudBase<Exam> {
    @EJB private ExamFacade facade;
    @EJB private ExamTypeFacade examTypeFacade;
    @EJB private ExamPaperFacade paperFacade;
    @EJB private BranchFacade branchFacade;
    @EJB private ClazzFacade classAnyFacade;

    @Override protected AbstractFacade<Exam> facade() { return facade; }
    @Override protected Exam create() { return new Exam(); }
    @Override protected Object idOf(Exam t) { return t.getExamID(); }
    @Override protected String idField() { return "examID"; }
    @Override protected String[] searchFields() { return new String[]{"title","status","mode"}; }

    @Override public List<?> options(String key) {
        if ("examType".equals(key)) return examTypeFacade.findAll();
        if ("paper".equals(key)) return paperFacade.findAll();
        if ("branch".equals(key)) return branchFacade.findAll();
        if ("classAny".equals(key)) return classAnyFacade.findAll();
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private ExamClassFacade examClassFacade;
    @EJB private ExamPaperQuestionFacade paperQuestions;
    @EJB private ExamSessionFacade sessionFacade;
    private Clazz linkClass;
    public Clazz getLinkClass() { return linkClass; } public void setLinkClass(Clazz c) { linkClass = c; }
    @Override protected void beforeSave(Exam e) {
        if (e.getRegistrationStart() == null || e.getRegistrationEnd() == null) throw new IllegalArgumentException("must enter Time Open and Close Registration");
        if (!e.getRegistrationEnd().isAfter(e.getRegistrationStart())) throw new IllegalArgumentException("Time Close Registration must After Time Open");
        if (e.getMaxItems() < e.getMinItems()) throw new IllegalArgumentException("Number Question Maximum must information information or using Number Question Minimum");
        if (!e.getPaper().getExamType().equals(e.getExamType())) throw new IllegalArgumentException("Exam Paper Not information Exam Type Completed Select");
        boolean adaptive = Boolean.TRUE.equals(e.getIsAdaptive());
        if (adaptive && "Offline".equals(e.getMode())) throw new IllegalArgumentException("Exam Adaptive application only for for Method Online");
        if (adaptive && paperQuestions.findBy("paperID", e.getPaper().getPaperID()).size() < e.getMaxItems()) throw new IllegalArgumentException("Exam Paper No enough Question for Number Question Maximum");
        if (e.getExamID() == null) e.setCreatedBy(auth.getUser());
    }
    protected void afterSave(Exam e) {
        if (linkClass == null) return;
        if (!"Entrance".equals(e.getExamType().getTypeName())) msg(false, "Only Exam start ando New is assign with Class");
        else if (examClassFacade.find(new ExamClass.Pk(e.getExamID(), linkClass.getClassID())) == null) {
            ExamClass ec = new ExamClass(); ec.setExamID(e.getExamID()); ec.setClassID(linkClass.getClassID()); examClassFacade.create(ec);
        }
        linkClass = null;
    }
    public String toggle(Exam i) {
        Exam e = facade.find(i.getExamID());
        if ("Open".equals(e.getStatus())) e.setStatus("Closed");
        else {
            if (!e.getRegistrationEnd().isAfter(java.time.LocalDateTime.now())) { msg(false, "Time Close Registration Completed qua, information Update Before khi Open"); return null; }
            if ("Offline".equals(e.getMode()) && sessionFacade.findBy("exam", e).isEmpty()) { msg(false, "Exam Offline need Has Few least One session Exam"); return null; }
            e.setStatus("Open");
        }
        facade.edit(e); reload(); return null;
    }
    public String publish(Exam i) {
        Exam e = facade.find(i.getExamID());
        if ("Draft".equals(e.getStatus()) || "Open".equals(e.getStatus())) { msg(false, "Only publish information Results After khi Close Registration"); return null; }
        e.setResultsPublished(true); facade.edit(e); msg(true, "Published Results for candidate Student"); reload(); return null;
    }
}
