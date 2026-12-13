//-------------------------- MAIN ----------------------------//
//  Filename	:	RoomFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mypack.ebeans.Room;

@Stateless
public class RoomFacade extends AbstractFacade<Room> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public RoomFacade() { super(Room.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        c += cnt("SELECT COUNT(e) FROM Clazz e WHERE e.room.roomID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ClassSession e WHERE e.room.roomID = :id", id);
        c += cnt("SELECT COUNT(e) FROM ExamSession e WHERE e.room.roomID = :id", id);
        c += cnt("SELECT COUNT(e) FROM LabSlot e WHERE e.room.roomID = :id", id);
        return c;
    }
}
