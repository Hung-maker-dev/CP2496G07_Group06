//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamApplicationFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.ExamApplication;

@Stateless
public class ExamApplicationFacade extends AbstractFacade<ExamApplication> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ExamApplicationFacade() { super(ExamApplication.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM Enrollment e WHERE e.application.applicationID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamAnswer e WHERE e.applicationID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamResult e WHERE e.application.applicationID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Payment e WHERE e.application.applicationID = :id", id);
        return c;
    }
}
