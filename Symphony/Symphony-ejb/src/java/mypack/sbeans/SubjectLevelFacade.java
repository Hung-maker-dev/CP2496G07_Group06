//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectLevelFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import mypack.ebeans.SubjectLevel;

@Stateless
public class SubjectLevelFacade extends AbstractFacade<SubjectLevel> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public SubjectLevelFacade() { super(SubjectLevel.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    public List<Object[]> findPublishedBasicSummaries() {
        return em.createQuery(
                "SELECT l.subject.subjectID, l.tuitionFee, l.durationMonths "
                + "FROM SubjectLevel l WHERE l.level = :level AND l.subject.status = :status",
                Object[].class)
                .setParameter("level", "Basic")
                .setParameter("status", "Published")
                .getResultList();
    }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        return c;
    }
}
