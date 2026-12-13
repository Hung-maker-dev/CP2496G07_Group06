//-------------------------- MAIN ----------------------------//
//  Filename	:	AppUserFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.AppUser;

@Stateless
public class AppUserFacade extends AbstractFacade<AppUser> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public AppUserFacade() { super(AppUser.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM AuditLog e WHERE e.user.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Student e WHERE e.user.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Faculty e WHERE e.user.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ContentItem e WHERE e.createdBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Inquiry e WHERE e.assignedTo.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM CounselingAppointment e WHERE e.advisor.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Enrollment e WHERE e.confirmedBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Question e WHERE e.createdBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamPaper e WHERE e.createdBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Exam e WHERE e.createdBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamApplication e WHERE e.reviewedBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamResult e WHERE e.enteredBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LibraryVisit e WHERE e.loggedBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Payment e WHERE e.confirmedBy.userID = :id", id);
        c += cnt("SELECT COUNT(e) FROM DailyReconciliation e WHERE e.createdBy.userID = :id", id);
        return c;
    }
}
