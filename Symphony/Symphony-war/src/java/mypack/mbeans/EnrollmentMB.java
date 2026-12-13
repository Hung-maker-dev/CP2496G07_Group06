//-------------------------- MAIN ----------------------------//
//  Filename	:	EnrollmentMB.java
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

@Named("enrollMB")
@ViewScoped
public class EnrollmentMB extends CrudBase<Enrollment> {
    @EJB private EnrollmentFacade facade;
    @EJB private ClazzFacade clazzFacade;

    @Override protected AbstractFacade<Enrollment> facade() { return facade; }
    @Override protected Enrollment create() { return new Enrollment(); }
    @Override protected Object idOf(Enrollment t) { return t.getEnrollmentID(); }
    @Override protected String idField() { return "enrollmentID"; }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","clazz.classCode","status"}; }

    @Override public List<?> options(String key) {
        if ("clazz".equals(key)) return clazzFacade.findBy("status", "Open");
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private SubjectLevelFacade levels;
    @Override protected void beforeSave(Enrollment e) {
        Clazz c = e.getClazz();
        if (!"Reserved".equals(e.getStatus())) throw new IllegalArgumentException("Chỉ chỉnh được đăng ký đang ở trạng thái giữ chỗ");
        if (!"Open".equals(c.getStatus())) throw new IllegalArgumentException("Chỉ có thể xếp vào lớp đang mở đăng ký");
        long used = facade.findBy("clazz", c).stream().filter(x -> !x.getEnrollmentID().equals(e.getEnrollmentID()) && ("Reserved".equals(x.getStatus()) || "Enrolled".equals(x.getStatus()))).count();
        if (used >= c.getCapacity()) throw new IllegalArgumentException("Lớp đã đủ sĩ số");
        SubjectLevel l = levels.findBy("subject", c.getSubject()).stream().filter(x -> x.getLevel().equals(c.getLevel())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Môn học chưa cấu hình học phí cho cấp độ này"));
        e.setTuitionFee(l.getTuitionFee()); e.setConfirmedBy(auth.getUser());
        e.setPaymentDeadline(c.getStartDate().atStartOfDay().minusDays(1));
    }
    public String cancel(Enrollment e) {
        Enrollment c = facade.find(e.getEnrollmentID());
        if (!"Reserved".equals(c.getStatus())) { msg(false, "Chỉ hủy được đăng ký đang giữ chỗ"); return null; }
        c.setStatus("Cancelled"); facade.edit(c); reload(); return null;
    }
    public String cancelOverdue() {
        int n = 0;
        for (Enrollment e : facade.findBy("status", "Reserved")) if (e.getPaymentDeadline().isBefore(java.time.LocalDateTime.now())) { e.setStatus("Cancelled"); facade.edit(e); n++; }
        msg(true, "Đã giải phóng " + n + " chỗ quá hạn"); reload(); return null;
    }
}
