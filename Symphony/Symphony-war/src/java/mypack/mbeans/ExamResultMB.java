//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamResultMB.java
//  Purpose		:	Managed bean liên kết với giao diện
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

@Named("recheckMB")
@ViewScoped
public class ExamResultMB extends CrudBase<ExamResult> {
    @EJB private ExamResultFacade facade;

    @Override protected AbstractFacade<ExamResult> facade() { return facade; }
    @Override protected ExamResult create() { return new ExamResult(); }
    @Override protected Object idOf(ExamResult t) { return t.getResultID(); }
    @Override protected String idField() { return "resultID"; }
    @Override protected String[] searchFields() { return new String[]{"application.student.user.fullName","application.exam.title","recheckStatus"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private SubjectLevelFacade levels;
    @Override protected void beforeSave(ExamResult r) {
        ExamResult old = facade.find(r.getResultID());
        if (!"Pending".equals(old.getRecheckStatus())) throw new IllegalArgumentException("Chỉ xử lý được yêu cầu phúc khảo đang chờ");
        if (r.getRecheckNote() == null || r.getRecheckNote().isBlank()) throw new IllegalArgumentException("Vui lòng nhập lý do");
        Exam ex = r.getApplication().getExam();
        if (r.getScore().compareTo(ex.getExamType().getMaxScore()) > 0) throw new IllegalArgumentException("Điểm vượt thang điểm tối đa");
        if ("Rejected".equals(r.getRecheckStatus())) { r.setScore(old.getScore()); return; }
        if (!"Updated".equals(r.getRecheckStatus())) throw new IllegalArgumentException("Chọn quyết định xử lý");
        r.setOldScore(old.getScore());
        if ("Entrance".equals(ex.getExamType().getTypeName())) {
            SubjectLevel adv = levels.findBy("subject", ex.getPaper().getSubject()).stream().filter(l -> "Advanced".equals(l.getLevel())).findFirst().orElse(null);
            r.setSuggestedLevel(adv != null && r.getScore().compareTo(adv.getMinPlacementScore()) >= 0 ? "Advanced" : "Basic");
        }
        r.setEnteredBy(auth.getUser());
    }
}
