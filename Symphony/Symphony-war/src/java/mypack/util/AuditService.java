//-------------------------- MAIN ----------------------------//
//  Filename	:	AuditService.java
//  Purpose		:	Class tiện ích
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import mypack.ebeans.AppUser;
import mypack.ebeans.AuditLog;
import mypack.sbeans.AuditLogFacade;

@Stateless
public class AuditService {
    @EJB private AuditLogFacade facade;
    public void log(AppUser user, String action, String entity, Object id, String note) {
        if (user == null) return;
        AuditLog a = new AuditLog(); a.setUser(user); a.setAction(action); a.setEntityName(entity);
        a.setEntityID(id instanceof Integer i ? i : null); a.setNewValue(note); facade.create(a);
    }
}
