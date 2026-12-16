//-------------------------- MAIN ----------------------------//
//  Filename	:	LibraryResourceMB.java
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

@Named("libraryMB")
@ViewScoped
public class LibraryResourceMB extends CrudBase<LibraryResource> {
    @EJB private LibraryResourceFacade facade;
    @EJB private BranchFacade branchFacade;

    @Override protected AbstractFacade<LibraryResource> facade() { return facade; }
    @Override protected LibraryResource create() { return new LibraryResource(); }
    @Override protected Object idOf(LibraryResource t) { return t.getResourceID(); }
    @Override protected String idField() { return "resourceID"; }
    @Override protected String[] searchFields() { return new String[]{"title","author","category"}; }

    @Override public List<?> options(String key) {
        if ("branch".equals(key)) return branchFacade.findAll();
        return List.of();
    }
}
