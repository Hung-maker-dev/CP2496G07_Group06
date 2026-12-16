//-------------------------- MAIN ----------------------------//
//  Filename	:	PaymentMB.java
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
    @EJB private PaymentWorkflow workflow;
    @Override protected void beforeSave(Payment p) {
        if (!"Pending".equals(p.getStatus())) throw new IllegalArgumentException("Only process Management is Payment Currently pending Confirm");
        if (p.getRejectReason() == null || p.getRejectReason().isBlank()) throw new IllegalArgumentException("Please enter Rejection Reason");
        p.setStatus("Rejected"); p.setConfirmedBy(auth.getUser()); p.setConfirmedAt(java.time.LocalDateTime.now());
    }
    public String confirm(Payment i) {
        try {
            Payment p = workflow.confirm(i.getPaymentID(), auth.getUser());
            msg(true, "Confirmed, Number receipt lai " + p.getReceiptNo());
        } catch (Exception ex) { msg(false, "Not can Confirm: " + ex.getMessage()); }
        reload(); return null;
    }
}
