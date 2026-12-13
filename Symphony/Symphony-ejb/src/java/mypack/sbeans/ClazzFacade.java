//-------------------------- MAIN ----------------------------//
//  Filename	:	ClazzFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Clazz;

@Stateless
public class ClazzFacade extends AbstractFacade<Clazz> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ClazzFacade() { super(Clazz.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM Enrollment e WHERE e.clazz.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ClassSession e WHERE e.clazz.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LearningMaterial e WHERE e.clazz.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Assignment e WHERE e.clazz.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM StudentFeedback e WHERE e.clazz.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamClass e WHERE e.classID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamApplication e WHERE e.clazz.classID = :id", id);
        return c;
    }
}
