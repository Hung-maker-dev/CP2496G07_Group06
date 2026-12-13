//-------------------------- MAIN ----------------------------//
//  Filename	:	LearningMaterial.java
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
@Table(name = "LearningMaterial")
public class LearningMaterial implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaterialID")
    private Integer materialID;

    @NotNull(message = "Vui lòng chọn class")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ClassID", nullable = false)
    private Clazz clazz;

    @NotBlank(message = "Title không được để trống")
    @Size(max = 150, message = "Title tối đa 150 ký tự")
    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @Size(max = 100, message = "Topic tối đa 100 ký tự")
    @Column(name = "Topic", nullable = true, length = 100)
    private String topic;

    @NotBlank(message = "FileUrl không được để trống")
    @Size(max = 255, message = "FileUrl tối đa 255 ký tự")
    @Column(name = "FileUrl", nullable = false, length = 255)
    private String fileUrl;

    @NotNull(message = "Vui lòng chọn uploadedBy")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UploadedBy", nullable = false)
    private Faculty uploadedBy;

    @Column(name = "UploadedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime uploadedAt;

    public LearningMaterial() {}

    public Integer getMaterialID() { return materialID; }
    public void setMaterialID(Integer materialID) { this.materialID = materialID; }
    public Clazz getClazz() { return clazz; }
    public void setClazz(Clazz clazz) { this.clazz = clazz; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public Faculty getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(Faculty uploadedBy) { this.uploadedBy = uploadedBy; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

    @Override public int hashCode() { return Objects.hash(materialID); }
    @Override public boolean equals(Object o) { if (!(o instanceof LearningMaterial x)) return false; return Objects.equals(materialID, x.materialID); }
    @Override public String toString() { return "LearningMaterial[" + materialID + "]"; }
}
