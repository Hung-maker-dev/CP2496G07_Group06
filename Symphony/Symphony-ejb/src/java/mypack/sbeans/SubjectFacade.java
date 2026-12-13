//-------------------------- MAIN ----------------------------//
//  Filename	:	SubjectFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Subject;

@Stateless
public class SubjectFacade extends AbstractFacade<Subject> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public SubjectFacade() { super(Subject.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM FacultySubject e WHERE e.subjectID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Inquiry e WHERE e.subject.subjectID = :id", id);
        c += cnt("SELECT COUNT(e) FROM SubjectLevel e WHERE e.subject.subjectID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Clazz e WHERE e.subject.subjectID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Question e WHERE e.subject.subjectID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamPaper e WHERE e.subject.subjectID = :id", id);
        return c;
    }
}
