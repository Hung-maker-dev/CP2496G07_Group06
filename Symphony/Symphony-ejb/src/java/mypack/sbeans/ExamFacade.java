//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Exam;

@Stateless
public class ExamFacade extends AbstractFacade<Exam> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ExamFacade() { super(Exam.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM ExamSession e WHERE e.exam.examID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamApplication e WHERE e.exam.examID = :id", id);
        return c;
    }
}
