//-------------------------- MAIN ----------------------------//
//  Filename	:	ExamTypeFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.ExamType;

@Stateless
public class ExamTypeFacade extends AbstractFacade<ExamType> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ExamTypeFacade() { super(ExamType.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM ExamPaper e WHERE e.examType.examTypeID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Exam e WHERE e.examType.examTypeID = :id", id);
        return c;
    }
}
