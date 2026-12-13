//-------------------------- MAIN ----------------------------//
//  Filename	:	SystemParameterMB.java
//  Purpose		:	Managed bean liên kết với giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("paramMB")
@ViewScoped
public class SystemParameterMB extends CrudBase<SystemParameter> {
    @EJB private SystemParameterFacade facade;

    @Override protected AbstractFacade<SystemParameter> facade() { return facade; }
    @Override protected SystemParameter create() { return new SystemParameter(); }
    @Override protected Object idOf(SystemParameter t) { return t.getParamKey(); }
    @Override protected String idField() { return "paramKey"; }
    @Override protected String[] searchFields() { return new String[]{"paramKey","description"}; }

    @Override public List<?> options(String key) {
        return List.of();
    }

    @Override protected void beforeSave(SystemParameter p) {
        String v = p.getParamValue().trim(); p.setParamValue(v);
        String k = p.getParamKey();
        if (k.matches("ExamIntervalMonths|PaymentDeadlineDays|AbsenceWarningRate|LabPackageFee.*") && !v.matches("^[1-9][0-9]*(\\.[0-9]+)?$")) throw new IllegalArgumentException("Giá trị của " + k + " phải là số lớn hơn 0");
        if ("AbsenceWarningRate".equals(k) && Integer.parseInt(v.split("\\.")[0]) > 100) throw new IllegalArgumentException("Tỷ lệ vắng cảnh báo tối đa 100%");
        if ("LabClosingTime".equals(k) && !v.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")) throw new IllegalArgumentException("Giờ đóng cửa phải có dạng HH:mm");
    }
}
