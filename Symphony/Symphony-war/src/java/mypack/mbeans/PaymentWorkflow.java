package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import mypack.ebeans.AppUser;
import mypack.ebeans.Enrollment;
import mypack.ebeans.Payment;
import mypack.sbeans.EnrollmentFacade;
import mypack.sbeans.PaymentFacade;

/** Keeps payment confirmation and tuition enrollment in one container transaction. */
@Stateless
public class PaymentWorkflow {
    @EJB private PaymentFacade payments;
    @EJB private EnrollmentFacade enrollments;

    public Payment confirm(Integer paymentId, AppUser actor) {
        Payment payment = payments.find(paymentId);
        if (payment == null || !"Pending".equals(payment.getStatus())) {
            throw new IllegalStateException("Payment Not exist information or Completed is process Management");
        }

        LocalDateTime now = LocalDateTime.now();
        if ("Tuition".equals(payment.getFeeType())) {
            Enrollment enrollment = payment.getEnrollment();
            if (enrollment == null || !"Reserved".equals(enrollment.getStatus())) {
                throw new IllegalStateException("Registration Not information information Status hold seat");
            }
            enrollment.setStatus("Enrolled");
            enrollment.setEnrolledAt(now);
            enrollments.edit(enrollment);
        }

        payment.setStatus("Confirmed");
        payment.setConfirmedBy(actor);
        payment.setConfirmedAt(now);
        payment.setReceiptNo("RC" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%05d", payment.getPaymentID()));
        payment.setReceiptIssuedAt(now);
        return payments.edit(payment);
    }
}
