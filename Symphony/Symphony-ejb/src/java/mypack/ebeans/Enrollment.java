//-------------------------- MAIN ----------------------------//
//  Filename	:	Enrollment.java
//  Purpose		:	Entity ánh xạ bảng cơ sở dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.ebeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.Objects;

@Entity
@Table(name = "Enrollment")
public class Enrollment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EnrollmentID")
    private Integer enrollmentID;

    @NotNull(message = "Vui lòng chọn student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotNull(message = "Vui lòng chọn class")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ClassID", nullable = false)
    private Clazz clazz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApplicationID", nullable = true)
    private ExamApplication application;

    @NotNull(message = "TuitionFee không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "TuitionFee không hợp lệ")
    @Column(name = "TuitionFee", nullable = false)
    private BigDecimal tuitionFee;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Reserved|Enrolled|Cancelled|Completed)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Reserved";

    @Column(name = "ReservedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime reservedAt;

    @NotNull(message = "PaymentDeadline không được để trống")
    @Column(name = "PaymentDeadline", nullable = false)
    private LocalDateTime paymentDeadline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ConfirmedBy", nullable = true)
    private AppUser confirmedBy;

    @Column(name = "EnrolledAt", nullable = true)
    private LocalDateTime enrolledAt;

    @Size(max = 30, message = "CertificateCode tối đa 30 ký tự")
    @Column(name = "CertificateCode", nullable = true, length = 30)
    private String certificateCode;

    @Size(max = 10, message = "CertificateStatus tối đa 10 ký tự")
    @Pattern(regexp = "^(Valid|Revoked)$", message = "CertificateStatus không hợp lệ")
    @Column(name = "CertificateStatus", nullable = true, length = 10)
    private String certificateStatus;

    @Column(name = "CertificateIssuedAt", nullable = true)
    private LocalDate certificateIssuedAt;

    @Size(max = 255, message = "CertificateRevokeReason tối đa 255 ký tự")
    @Column(name = "CertificateRevokeReason", nullable = true, length = 255)
    private String certificateRevokeReason;

    public Enrollment() {}

    public Integer getEnrollmentID() { return enrollmentID; }
    public void setEnrollmentID(Integer enrollmentID) { this.enrollmentID = enrollmentID; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public ExamApplication getApplication() { return application; }
    public void setApplication(ExamApplication application) { this.application = application; }
    public BigDecimal getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getReservedAt() { return reservedAt; }
    public LocalDateTime getPaymentDeadline() { return paymentDeadline; }
    public void setPaymentDeadline(LocalDateTime paymentDeadline) { this.paymentDeadline = paymentDeadline; }
    public AppUser getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(AppUser confirmedBy) { this.confirmedBy = confirmedBy; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
    public void setEnrolledAt(LocalDateTime enrolledAt) { this.enrolledAt = enrolledAt; }
    public String getCertificateCode() { return certificateCode; }
    public void setCertificateCode(String certificateCode) { this.certificateCode = certificateCode; }
    public String getCertificateStatus() { return certificateStatus; }
    public void setCertificateStatus(String certificateStatus) { this.certificateStatus = certificateStatus; }
    public LocalDate getCertificateIssuedAt() { return certificateIssuedAt; }
    public void setCertificateIssuedAt(LocalDate certificateIssuedAt) { this.certificateIssuedAt = certificateIssuedAt; }
    public String getCertificateRevokeReason() { return certificateRevokeReason; }
    public void setCertificateRevokeReason(String certificateRevokeReason) { this.certificateRevokeReason = certificateRevokeReason; }

    @Override public int hashCode() { return Objects.hash(enrollmentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Enrollment x)) return false; return Objects.equals(enrollmentID, x.enrollmentID); }
    @Override public String toString() { return "Enrollment[" + enrollmentID + "]"; }
}
