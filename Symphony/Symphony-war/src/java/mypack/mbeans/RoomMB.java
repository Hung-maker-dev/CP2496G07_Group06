//-------------------------- MAIN ----------------------------//
//  Filename	:	RoomMB.java
//  Purpose		:	Managed bean liên kết with giao diện
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import mypack.ebeans.*;
import mypack.sbeans.*;
import mypack.util.PasswordUtil;

@Named("roomMB")
@ViewScoped
public class RoomMB extends CrudBase<Room> {
    @EJB private RoomFacade facade;
    @EJB private BranchFacade branchFacade;

    @Override protected AbstractFacade<Room> facade() { return facade; }
    @Override protected Room create() { return new Room(); }
    @Override protected Object idOf(Room t) { return t.getRoomID(); }
    @Override protected String idField() { return "roomID"; }
    @Override protected String[] searchFields() { return new String[]{"roomName"}; }

    @Override public List<?> options(String key) {
        if ("branch".equals(key)) return branchFacade.findAll();
        return List.of();
    }
}
