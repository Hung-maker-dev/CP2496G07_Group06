//-------------------------- MAIN ----------------------------//
//  Filename	:	PaymentMB.java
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

@Named("payMB")
@ViewScoped
public class PaymentMB extends CrudBase<Payment> {
    @EJB private PaymentFacade facade;

    @Override protected AbstractFacade<Payment> facade() { return facade; }
    @Override protected Payment create() { return new Payment(); }
    @Override protected Object idOf(Payment t) { return t.getPaymentID(); }
    @Override protected String idField() { return "paymentID"; }
    @Override protected String[] searchFields() { return new String[]{"student.user.fullName","feeType","status","receiptNo","referenceNo"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Inject private AuthMB auth;
    @EJB private EnrollmentFacade enrollments;
    @Override protected void beforeSave(Payment p) {
        if (!"Pending".equals(p.getStatus())) throw new IllegalArgumentException("Chỉ xử lý được thanh toán đang chờ xác nhận");
        if (p.getRejectReason() == null || p.getRejectReason().isBlank()) throw new IllegalArgumentException("Vui lòng nhập lý do từ chối");
        p.setStatus("Rejected"); p.setConfirmedBy(auth.getUser()); p.setConfirmedAt(java.time.LocalDateTime.now());
    }
    public String confirm(Payment i) {
        try {
            Payment p = facade.find(i.getPaymentID());
            if (!"Pending".equals(p.getStatus())) { msg(false, "Thanh toán đã được xử lý"); return null; }
            if ("Tuition".equals(p.getFeeType())) {
                Enrollment e = p.getEnrollment();
                if (e == null || !"Reserved".equals(e.getStatus())) { msg(false, "Đăng ký không còn ở trạng thái giữ chỗ (có thể đã bị hủy)"); return null; }
                e.setStatus("Enrolled"); e.setEnrolledAt(java.time.LocalDateTime.now()); enrollments.edit(e);
            }
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            p.setStatus("Confirmed"); p.setConfirmedBy(auth.getUser()); p.setConfirmedAt(now);
            p.setReceiptNo("RC" + now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%05d", p.getPaymentID())); p.setReceiptIssuedAt(now);
            facade.edit(p); msg(true, "Đã xác nhận, số biên lai " + p.getReceiptNo());
        } catch (Exception ex) { msg(false, "Không thể xác nhận: " + ex.getMessage()); }
        reload(); return null;
    }
}
