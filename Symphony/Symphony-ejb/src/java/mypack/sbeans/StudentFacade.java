//-------------------------- MAIN ----------------------------//
//  Filename	:	StudentFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Student;

@Stateless
public class StudentFacade extends AbstractFacade<Student> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public StudentFacade() { super(Student.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM Inquiry e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM CounselingAppointment e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Enrollment e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Attendance e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM AssignmentSubmission e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM StudentFeedback e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamApplication e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LabBooking e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LibraryVisit e WHERE e.student.studentID = :id", id);
        c += cnt("SELECT COUNT(e) FROM Payment e WHERE e.student.studentID = :id", id);
        return c;
    }
}
