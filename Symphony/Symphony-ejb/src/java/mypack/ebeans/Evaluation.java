//-------------------------- MAIN ----------------------------//
//  Filename	:	Evaluation.java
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
@Table(name = "Evaluation")
public class Evaluation implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EvaluationID")
    private Integer evaluationID;

    @NotNull(message = "Vui lòng chọn enrollment")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EnrollmentID", nullable = false)
    private Enrollment enrollment;

    @NotNull(message = "CourseRating không được để trống")
    @Min(value = 1, message = "CourseRating phải từ 1 trở lên")
    @Max(value = 5, message = "CourseRating tối đa 5")
    @Column(name = "CourseRating", nullable = false)
    private Short courseRating;

    @NotNull(message = "FacultyRating không được để trống")
    @Min(value = 1, message = "FacultyRating phải từ 1 trở lên")
    @Max(value = 5, message = "FacultyRating tối đa 5")
    @Column(name = "FacultyRating", nullable = false)
    private Short facultyRating;

    @NotNull(message = "FacilityRating không được để trống")
    @Min(value = 1, message = "FacilityRating phải từ 1 trở lên")
    @Max(value = 5, message = "FacilityRating tối đa 5")
    @Column(name = "FacilityRating", nullable = false)
    private Short facilityRating;

    @Column(name = "Comment", nullable = true)
    private String comment;

    @Column(name = "CreatedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Evaluation() {}

    public Integer getEvaluationID() { return evaluationID; }
    public void setEvaluationID(Integer evaluationID) { this.evaluationID = evaluationID; }
    public Enrollment getEnrollment() { return enrollment; }
    public void setEnrollment(Enrollment enrollment) { this.enrollment = enrollment; }
    public Short getCourseRating() { return courseRating; }
    public void setCourseRating(Short courseRating) { this.courseRating = courseRating; }
    public Short getFacultyRating() { return facultyRating; }
    public void setFacultyRating(Short facultyRating) { this.facultyRating = facultyRating; }
    public Short getFacilityRating() { return facilityRating; }
    public void setFacilityRating(Short facilityRating) { this.facilityRating = facilityRating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override public int hashCode() { return Objects.hash(evaluationID); }
    @Override public boolean equals(Object o) { if (!(o instanceof Evaluation x)) return false; return Objects.equals(evaluationID, x.evaluationID); }
    @Override public String toString() { return "Evaluation[" + evaluationID + "]"; }
}
