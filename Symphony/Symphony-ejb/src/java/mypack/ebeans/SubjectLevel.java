//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectLevel.java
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
@Table(name = "SubjectLevel")
public class SubjectLevel implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SubjectLevelID")
    private Integer subjectLevelID;

    @NotNull(message = "Vui lòng chọn subject")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SubjectID", nullable = false)
    private Subject subject;

    @NotBlank(message = "Level không được để trống")
    @Size(max = 10, message = "Level tối đa 10 ký tự")
    @Pattern(regexp = "^(Basic|Advanced)$", message = "Level không hợp lệ")
    @Column(name = "Level", nullable = false, length = 10)
    private String level;

    @NotNull(message = "TuitionFee không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "TuitionFee không hợp lệ")
    @Column(name = "TuitionFee", nullable = false)
    private BigDecimal tuitionFee;

    @NotNull(message = "DurationMonths không được để trống")
    @Min(value = 1, message = "DurationMonths phải từ 1 trở lên")
    @Column(name = "DurationMonths", nullable = false)
    private Integer durationMonths;

    @DecimalMin(value = "0", inclusive = true, message = "MinPlacementScore không hợp lệ")
    @Column(name = "MinPlacementScore", nullable = false)
    private BigDecimal minPlacementScore = new BigDecimal("0");

    @NotNull(message = "EffectiveDate không được để trống")
    @Column(name = "EffectiveDate", nullable = false)
    private LocalDate effectiveDate;

    public SubjectLevel() {}

    public Integer getSubjectLevelID() { return subjectLevelID; }
    public void setSubjectLevelID(Integer subjectLevelID) { this.subjectLevelID = subjectLevelID; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public BigDecimal getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    public BigDecimal getMinPlacementScore() { return minPlacementScore; }
    public void setMinPlacementScore(BigDecimal minPlacementScore) { this.minPlacementScore = minPlacementScore; }
    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; }

    @Override public int hashCode() { return Objects.hash(subjectLevelID); }
    @Override public boolean equals(Object o) { if (!(o instanceof SubjectLevel x)) return false; return Objects.equals(subjectLevelID, x.subjectLevelID); }
    @Override public String toString() { return "SubjectLevel[" + subjectLevelID + "]"; }
}
