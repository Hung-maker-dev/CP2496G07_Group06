//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamApplicationMB.java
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

@Named("appReviewMB")
@ViewScoped
public class ExamApplicationMB extends CrudBase<ExamApplication> {
    @EJB private ExamApplicationFacade facade;

    @Override protected AbstractFacade<ExamApplication> facade() { return facade; }
    @Override protected ExamApplication create() { return new ExamApplication(); }
    @Override protected Object idOf(ExamApplication t) { return t.getApplicationID(); }
    @Override protected String idField() { return "applicationID"; }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","exam.title","rollNumber","status"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private PaymentFacade payments;
    @Override protected void beforeSave(ExamApplication a) {
        if (!"PendingPayment".equals(a.getStatus())) throw new IllegalArgumentException("Chỉ xử lý được đơn đang chờ thanh toán");
        if (a.getRejectReason() == null || a.getRejectReason().isBlank()) throw new IllegalArgumentException("Vui lòng nhập lý do từ chối");
        a.setStatus("Rejected"); a.setReviewedBy(auth.getUser());
    }
    public String accept(ExamApplication i) {
        ExamApplication a = facade.find(i.getApplicationID());
        if (!"PendingPayment".equals(a.getStatus())) { msg(false, "Đơn không ở trạng thái chờ thanh toán"); return null; }
        if (a.getExam().getExamType().getExamFee().signum() > 0 && payments.findBy("application", a).stream().noneMatch(p -> "Confirmed".equals(p.getStatus()))) {
            msg(false, "Chưa có thanh toán lệ phí thi được xác nhận (xác nhận ở mục Xác nhận thanh toán)"); return null;
        }
        a.setStatus("Accepted"); a.setReviewedBy(auth.getUser()); a.setRollNumber(String.format("R%03d%05d", a.getExam().getExamID(), a.getApplicationID()));
        if (a.getExamSession() != null) a.setSeatNumber((int) facade.findBy("examSession", a.getExamSession()).stream().filter(x -> "Accepted".equals(x.getStatus())).count() + 1);
        facade.edit(a); msg(true, "Đã chấp nhận, số báo danh " + a.getRollNumber()); reload(); return null;
    }
}
