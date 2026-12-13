//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamSessionMB.java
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

@Named("examSessionMB")
@ViewScoped
public class ExamSessionMB extends CrudBase<ExamSession> {
    @EJB private ExamSessionFacade facade;
    @EJB private ExamFacade examFacade;
    @EJB private RoomFacade roomFacade;
    @EJB private FacultyFacade invigilatorFacade;

    @Override protected AbstractFacade<ExamSession> facade() { return facade; }
    @Override protected ExamSession create() { return new ExamSession(); }
    @Override protected Object idOf(ExamSession t) { return t.getExamSessionID(); }
    @Override protected String idField() { return "examSessionID"; }
    @Override protected String[] searchFields() { return new String[]{"exam.title"}; }

    @Override public List<?> options(String key) {
        if ("exam".equals(key)) return examFacade.findAll();
        if ("room".equals(key)) return roomFacade.findAll();
        if ("invigilator".equals(key)) return invigilatorFacade.findAll();
        return List.of();
    }

    @Override protected void beforeSave(ExamSession s) {
        if (!s.getEndTime().isAfter(s.getStartTime())) throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu");
        if (s.getExamSessionID() == null && s.getSessionDate().isBefore(java.time.LocalDate.now())) throw new IllegalArgumentException("Ngày thi không được ở quá khứ");
        if ("Offline".equals(s.getExam().getMode()) && (s.getRoom() == null || s.getInvigilator() == null)) throw new IllegalArgumentException("Thi Offline phải có phòng thi và giám thị");
        if (s.getRoom() != null && s.getRoom().getCapacity() < s.getCapacity()) throw new IllegalArgumentException("Số thí sinh vượt sức chứa của phòng thi");
        for (ExamSession o : facade.findBy("sessionDate", s.getSessionDate())) {
            if (java.util.Objects.equals(o.getExamSessionID(), s.getExamSessionID())) continue;
            boolean overlap = o.getStartTime().isBefore(s.getEndTime()) && s.getStartTime().isBefore(o.getEndTime());
            if (overlap && s.getRoom() != null && s.getRoom().equals(o.getRoom())) throw new IllegalArgumentException("Phòng thi đã được dùng trong khung giờ này");
            if (overlap && s.getInvigilator() != null && s.getInvigilator().equals(o.getInvigilator())) throw new IllegalArgumentException("Giám thị đã được phân công trong khung giờ này");
        }
    }
}
