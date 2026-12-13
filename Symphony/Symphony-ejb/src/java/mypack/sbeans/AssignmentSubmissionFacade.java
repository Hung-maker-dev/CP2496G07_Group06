//-------------------------- MAIN ----------------------------//
//  Filename	:	AssignmentSubmissionFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.AssignmentSubmission;

@Stateless
public class AssignmentSubmissionFacade extends AbstractFacade<AssignmentSubmission> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public AssignmentSubmissionFacade() { super(AssignmentSubmission.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        return c;
    }
}
