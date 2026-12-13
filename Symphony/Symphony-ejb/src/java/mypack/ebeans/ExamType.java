//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamType.java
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
@Table(name = "ExamType")
public class ExamType implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ExamTypeID")
    private Integer examTypeID;

    @NotBlank(message = "TypeName không được để trống")
    @Size(max = 20, message = "TypeName tối đa 20 ký tự")
    @Column(name = "TypeName", nullable = false, length = 20)
    private String typeName;

    @NotNull(message = "DurationMinutes không được để trống")
    @Min(value = 1, message = "DurationMinutes phải từ 1 trở lên")
    @Column(name = "DurationMinutes", nullable = false)
    private Integer durationMinutes;

    @NotNull(message = "MaxScore không được để trống")
    @DecimalMin(value = "1", inclusive = true, message = "MaxScore không hợp lệ")
    @Column(name = "MaxScore", nullable = false)
    private BigDecimal maxScore;

    @DecimalMin(value = "0", inclusive = true, message = "PassMark không hợp lệ")
    @Column(name = "PassMark", nullable = true)
    private BigDecimal passMark;

    @DecimalMin(value = "0", inclusive = true, message = "ExamFee không hợp lệ")
    @Column(name = "ExamFee", nullable = false)
    private BigDecimal examFee = new BigDecimal("0");

    public ExamType() {}

    public Integer getExamTypeID() { return examTypeID; }
    public void setExamTypeID(Integer examTypeID) { this.examTypeID = examTypeID; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }
    public BigDecimal getPassMark() { return passMark; }
    public void setPassMark(BigDecimal passMark) { this.passMark = passMark; }
    public BigDecimal getExamFee() { return examFee; }
    public void setExamFee(BigDecimal examFee) { this.examFee = examFee; }

    @Override public int hashCode() { return Objects.hash(examTypeID); }
    @Override public boolean equals(Object o) { if (!(o instanceof ExamType x)) return false; return Objects.equals(examTypeID, x.examTypeID); }
    @Override public String toString() { return "ExamType[" + examTypeID + "]"; }
}
