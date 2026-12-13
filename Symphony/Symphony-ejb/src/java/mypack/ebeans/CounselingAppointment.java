//-------------------------- MAIN ----------------------------//
//  Filename	:	CounselingAppointment.java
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
@Table(name = "CounselingAppointment")
public class CounselingAppointment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AppointmentID")
    private Integer appointmentID;

    @NotNull(message = "Vui lòng chọn branch")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BranchID", nullable = false)
    private Branch branch;

    @NotNull(message = "Vui lòng chọn advisor")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "AdvisorID", nullable = false)
    private AppUser advisor;

    @NotNull(message = "StartTime không được để trống")
    @Column(name = "StartTime", nullable = false)
    private LocalDateTime startTime;

    @NotNull(message = "EndTime không được để trống")
    @Column(name = "EndTime", nullable = false)
    private LocalDateTime endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "StudentID", nullable = true)
    private Student student;

    @Size(max = 10, message = "Status tối đa 10 ký tự")
    @Pattern(regexp = "^(Open|Booked|Done|Cancelled)$", message = "Status không hợp lệ")
    @Column(name = "Status", nullable = false, length = 10)
    private String status = "Open";

    @Column(name = "CounselingNote", nullable = true)
    private String counselingNote;

    public CounselingAppointment() {}

    public Integer getAppointmentID() { return appointmentID; }
    public void setAppointmentID(Integer appointmentID) { this.appointmentID = appointmentID; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public AppUser getAdvisor() { return advisor; }
    public void setAdvisor(AppUser advisor) { this.advisor = advisor; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCounselingNote() { return counselingNote; }
    public void setCounselingNote(String counselingNote) { this.counselingNote = counselingNote; }

    @Override public int hashCode() { return Objects.hash(appointmentID); }
    @Override public boolean equals(Object o) { if (!(o instanceof CounselingAppointment x)) return false; return Objects.equals(appointmentID, x.appointmentID); }
    @Override public String toString() { return "CounselingAppointment[" + appointmentID + "]"; }
}
