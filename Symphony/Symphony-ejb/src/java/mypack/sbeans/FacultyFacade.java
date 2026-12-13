//-------------------------- MAIN ----------------------------//
//  Filename	:	FacultyFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Faculty;

@Stateless
public class FacultyFacade extends AbstractFacade<Faculty> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public FacultyFacade() { super(Faculty.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM FacultySubject e WHERE e.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Clazz e WHERE e.faculty.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ClassSession e WHERE e.faculty.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LearningMaterial e WHERE e.uploadedBy.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Assignment e WHERE e.createdBy.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM StudentFeedback e WHERE e.faculty.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamSession e WHERE e.invigilator.facultyID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LabSlot e WHERE e.supervisor.facultyID = :id", id);
        return c;
    }
}
