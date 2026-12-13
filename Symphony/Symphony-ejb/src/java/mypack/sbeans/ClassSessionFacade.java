//-------------------------- MAIN ----------------------------//
//  Filename	:	ClassSessionFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.ClassSession;

@Stateless
public class ClassSessionFacade extends AbstractFacade<ClassSession> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ClassSessionFacade() { super(ClassSession.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM Attendance e WHERE e.session.sessionID = :id", id);
        return c;
    }
}
