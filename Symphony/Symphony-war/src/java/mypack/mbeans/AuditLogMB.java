//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditLogMB.java
//  Purpose		:	UC03.8 View Audit Logs (read only).
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.util.Comparator;
import mypack.ebeans.AuditLog;
import mypack.sbeans.*;
import jakarta.ejb.EJB;

/** UC03.8 View Audit Logs (read only). */
@Named("auditMB")
@ViewScoped
public class AuditLogMB extends CrudBase<AuditLog> {
    @EJB private AuditLogFacade facade;
    @Override protected AbstractFacade<AuditLog> facade() { return facade; }
    @Override protected AuditLog create() { return new AuditLog(); }
    @Override protected Object idOf(AuditLog t) { return t.getLogID(); }
    @Override protected String idField() { return "logID"; }
    @Override protected String[] searchFields() { return new String[]{"action", "entityName", "user.fullName", "newValue"}; }
    @Override public String reload() { super.reload(); list = list.stream().sorted(Comparator.comparing(AuditLog::getLogID).reversed()).toList(); return null; }
}
