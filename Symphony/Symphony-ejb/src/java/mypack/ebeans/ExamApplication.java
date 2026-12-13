//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamApplication.java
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
@Table(name = "ExamApplication")
public class ExamApplication implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ApplicationID")
    private Integer applicationID;

    @NotNull(message = "Vui lòng chọn exam")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ExamID", nullable = false)
    private Exam exam;

    @NotNull(message = "Vui lòng chọn student")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "StudentID", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ClassID", nullable = true)
    private Clazz clazz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ExamSessionID", nullable = true)
    private ExamSession examSession;

    @Size(max = 20, message = "RollNumber tối đa 20 ký tự")
    @Column(name = "RollNumber", nullable = true, length = 20)
    private String rollNumber;

    @Min(value = 1, message = "SeatNumber phải từ 1 trở lên")
    @Column(name = "SeatNumber", nullable = true)
    private Integer seatNumber;

    @Size(max = 15, message = "Status tối đa 15 ký tự")
    @Pattern(regexp = "^(Draft|PendingPayment|Accepted|Rejected|Cancelled)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 15)
    private String status = "Draft";

    @Size(max = 255, message = "RejectReason tối đa 255 ký tự")
    @Column(name = "RejectReason", nullable = true, length = 255)
    private String rejectReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ReviewedBy", nullable = true)
    private AppUser reviewedBy;

    @Size(max = 10, message = "AttendanceStatus tối đa 10 ký tự")
    @Pattern(regexp = "^(Present|Absent)$", message = "AttendanceStatus không hợp lệ")
    @Column(name = "AttendanceStatus", nullable = true, length = 10)
    private String attendanceStatus;

    @Column(name = "AttendanceAt", nullable = true)
    private LocalDateTime attendanceAt;

    @Column(name = "StartedAt", nullable = true)
    private LocalDateTime startedAt;

    @Column(name = "SubmittedAt", nullable = true)
    private LocalDateTime submittedAt;

    @Column(name = "CreatedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "Theta", nullable = true)
    private BigDecimal theta;

    @Column(name = "ThetaSE", nullable = true)
    private BigDecimal thetaSE;

    public ExamApplication() {}

    public Integer getApplicationID() { return applicationID; }
    public void setApplicationID(Integer applicationID) { this.applicationID = applicationID; }
    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public ExamSession getExamSession() { return examSession; }
    public void setExamSession(ExamSession examSession) { this.examSession = examSession; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public AppUser getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(AppUser reviewedBy) { this.reviewedBy = reviewedBy; }
    public String getAttendanceStatus() { return attendanceStatus; }
    public void setAttendanceStatus(String attendanceStatus) { this.attendanceStatus = attendanceStatus; }
    public LocalDateTime getAttendanceAt() { return attendanceAt; }
    public void setAttendanceAt(LocalDateTime attendanceAt) { this.attendanceAt = attendanceAt; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getTheta() { return theta; }
    public void setTheta(BigDecimal theta) { this.theta = theta; }
    public BigDecimal getThetaSE() { return thetaSE; }
    public void setThetaSE(BigDecimal thetaSE) { this.thetaSE = thetaSE; }

    @Override public int hashCode() { return Objects.hash(applicationID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamApplication x)) return false; return Objects.equals(applicationID, x.applicationID); }
    @Override public String toString() { return "ExamApplication[" + applicationID + "]"; }
}
