//-------------------------- MAIN ----------------------------//
//  Filename	:	AnalyticsMB.java
//  Purpose		:	UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.model.SelectItem;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import mypack.util.AnalyticsService;

/** UC31.1-31.3 analytics dashboard and reports (Admin); UC31.4 export is the CSV link. */
@Named("analyticsMB")
@ViewScoped
public class AnalyticsMB implements Serializable {
    @EJB private AnalyticsService service;
    private String type = "funnel";
    public List<SelectItem> getTypes() {
        return List.of(new SelectItem("funnel", "Phễu tuyển sinh: tư vấn → thi → ghi danh → chứng chỉ"), new SelectItem("revenue", "Doanh thu theo tháng"), new SelectItem("classes", "Độ phổ biến của lớp học"),
                new SelectItem("rooms", "Sử dụng phòng học"), new SelectItem("labs", "Sử dụng lab"), new SelectItem("faculty", "Khối lượng giảng dạy của giảng viên"));
    }
    public List<String[]> getRows() { return service.report(type); }
    public String show() { return null; }
    public String getType() { return type; } public void setType(String t) { type = t; }
}
