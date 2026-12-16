//-------------------------- MAIN ----------------------------//
//  Filename	:	BackupMB.java
//  Purpose		:	UC10.2 Back Up and Restore Data (Admin). Restore is only possible from a backup file created here (listed from the audit trail).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import mypack.ebeans.AuditLog;
import mypack.ebeans.SystemParameter;
import mypack.sbeans.AuditLogFacade;
import mypack.sbeans.SystemParameterFacade;
import mypack.util.AuditService;
import mypack.util.BackupService;

/** UC10.2 Back Up and Restore Data (Admin). Restore is only possible from a backup file created here (listed from the audit trail). */
@Named("backupMB")
@ViewScoped
public class BackupMB implements Serializable {
    @EJB private BackupService service;
    @EJB private AuditLogFacade logs;
    @EJB private SystemParameterFacade params;
    @Inject private AuthMB auth;
    @Inject private AuditService audit;
    private String selected, confirm;

    private void msg(boolean ok, String m) { FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null)); }
    private String dir() { SystemParameter p = params.find("BackupDir"); String d = p == null ? "C:\\SymphonyBackup" : p.getParamValue().trim(); return d.endsWith("\\") || d.endsWith("/") ? d.substring(0, d.length() - 1) : d; }
    public String getFolder() { return dir(); }

    public String backup() {
        String name = BackupService.DB + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".bak", path = dir() + "\\" + name;
        try { service.backup(path); audit.log(auth.getUser(), "Backup", "Database", null, path); msg(true, "Completed Backup: " + path); }
        catch (Exception e) { Throwable t = e; while (t.getCause() != null) t = t.getCause(); msg(false, "Not can Backup (check tra Folder and permission of SQL Server): " + t.getMessage()); }
        return null;
    }
    public List<String> getBackups() {
        return logs.findBy("action", "Backup").stream().sorted(Comparator.comparing(AuditLog::getLogID).reversed()).map(AuditLog::getNewValue).filter(Objects::nonNull).limit(30).toList();
    }
    public String restore() {
        if (selected == null || !getBackups().contains(selected)) { msg(false, "Please Select One Version Backup in List book"); return null; }
        if (!"RESTORE".equals(confirm == null ? "" : confirm.trim())) { msg(false, "Enter Correct characters RESTORE to Confirm Restore"); return null; }
        try { service.restore(selected); confirm = null; msg(true, "Completed Restore Data From " + selected + ". Information Log In again."); }
        catch (Exception e) { Throwable t = e; while (t.getCause() != null) t = t.getCause(); msg(false, "Not can Restore: " + t.getMessage()); }
        return null;
    }
    public String getSelected() { return selected; } public void setSelected(String s) { selected = s; }
    public String getConfirm() { return confirm; } public void setConfirm(String c) { confirm = c; }
}
