//-------------------------- MAIN ----------------------------//
//  Filename	:	Payment.java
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
@Table(name = "Payment")
public class Payment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PaymentID")
    private Integer paymentID;

    @NotNull(message = "Vui lòng chọn student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @NotNull(message = "Vui lòng chọn branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotBlank(message = "FeeType không được để trống")
    @Size(max = 12, message = "FeeType tối đa 12 ký tự")
    @Pattern(regexp = "^(ExamFee|Tuition|LabPackage)$", message = "FeeType không hợp lệ")
    @Column(name = "FeeType", nullable = false, length = 12)
    private String feeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ApplicationID", nullable = true)
    private ExamApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "EnrollmentID", nullable = true)
    private Enrollment enrollment;

    @NotNull(message = "Amount không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "Amount không hợp lệ")
    @Column(name = "Amount", nullable = false)
    private BigDecimal amount;

    @NotBlank(message = "Method không được để trống")
    @Size(max = 10, message = "Method tối đa 10 ký tự")
    @Pattern(regexp = "^(Cash|DD|Cheque)$", message = "Method không hợp lệ")
    @Column(name = "Method", nullable = false, length = 10)
    private String method;

    @Size(max = 50, message = "ReferenceNo tối đa 50 ký tự")
    @Column(name = "ReferenceNo", nullable = true, length = 50)
    private String referenceNo;

    @Size(max = 100, message = "BankName tối đa 100 ký tự")
    @Column(name = "BankName", nullable = true, length = 100)
    private String bankName;

    @Size(max = 255, message = "ProofUrl tối đa 255 ký tự")
    @Column(name = "ProofUrl", nullable = true, length = 255)
    private String proofUrl;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Pending|Confirmed|Rejected)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Pending";

    @Size(max = 255, message = "RejectReason tối đa 255 ký tự")
    @Column(name = "RejectReason", nullable = true, length = 255)
    private String rejectReason;

    @Column(name = "SubmittedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime submittedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ConfirmedBy", nullable = true)
    private AppUser confirmedBy;

    @Column(name = "ConfirmedAt", nullable = true)
    private LocalDateTime confirmedAt;

    @Size(max = 30, message = "ReceiptNo tối đa 30 ký tự")
    @Column(name = "ReceiptNo", nullable = true, length = 30)
    private String receiptNo;

    @Column(name = "ReceiptIssuedAt", nullable = true)
    private LocalDateTime receiptIssuedAt;

    public Payment() {}

    public Integer getPaymentID() { return paymentID; }
    public void setPaymentID(Integer paymentID) { this.paymentID = paymentID; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public String getFeeType() { return feeType; }
    public void setFeeType(String feeType) { this.feeType = feeType; }
    public ExamApplication getApplication() { return application; }
    public void setApplication(ExamApplication application) { this.application = application; }
    public Enrollment getEnrollment() { return enrollment; }
    public void setEnrollment(Enrollment enrollment) { this.enrollment = enrollment; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getProofUrl() { return proofUrl; }
    public void setProofUrl(String proofUrl) { this.proofUrl = proofUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public AppUser getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(AppUser confirmedBy) { this.confirmedBy = confirmedBy; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public LocalDateTime getReceiptIssuedAt() { return receiptIssuedAt; }
    public void setReceiptIssuedAt(LocalDateTime receiptIssuedAt) { this.receiptIssuedAt = receiptIssuedAt; }

    @Override public int hashCode() { return Objects.hash(paymentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Payment x)) return false; return Objects.equals(paymentID, x.paymentID); }
    @Override public String toString() { return "Payment[" + paymentID + "]"; }
}
