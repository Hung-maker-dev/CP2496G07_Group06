//-------------------------- MAIN ----------------------------//
//  Filename	:	CrudBase.java
//  Purpose		:	Generic list / search / create / update / delete used by the simple management pages.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.util.List;
import mypack.sbeans.AbstractFacade;

/** Generic list / search / create / update / delete used by the simple management pages. */
public abstract class CrudBase<T> implements Serializable {
    protected T item;
    protected List<T> list;
    protected String keyword, initialPassword;

    protected abstract AbstractFacade<T> facade();
    protected abstract T create();
    protected abstract Object idOf(T t);
    protected abstract String idField();
    protected abstract String[] searchFields();
    protected String[] uniqueField() { return null; }          // {property, label}
    protected Object uniqueValue(T t) { return null; }
    protected void beforeSave(T t) { }
    public List<?> options(String key) { return List.of(); }

    @PostConstruct public void init() { item = create(); reload(); }

    protected void msg(boolean ok, String m) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(ok ? FacesMessage.SEVERITY_INFO : FacesMessage.SEVERITY_ERROR, m, null));
    }

    public String reload() { list = facade().search(keyword, 0, 500, searchFields()); return null; }

    public String save() {
        try {
            String[] u = uniqueField();
            Object v = u == null ? null : uniqueValue(item);
            if (u != null && v != null && facade().existsBy(u[0], v, idField(), idOf(item))) { msg(false, u[1] + " Completed exist information"); return null; }
            beforeSave(item);
            if (idOf(item) == null) facade().create(item); else facade().edit(item);
            msg(true, "Completed Save"); item = create(); initialPassword = null; reload();
        } catch (IllegalArgumentException e) { msg(false, e.getMessage());
        } catch (Exception e) { Throwable c = e; while (c.getCause() != null) c = c.getCause(); msg(false, "Not can Save: " + c.getMessage()); }
        return null;
    }

    public String edit(T t) { item = facade().find(idOf(t)); return null; }
    public String reset() { item = create(); initialPassword = null; return null; }
    public String delete(T t) { String err = facade().deleteSafely(idOf(t)); msg(err == null, err == null ? "Completed Delete" : err); reload(); return null; }

    public T getItem() { return item; }
    public List<T> getList() { return list; }
    public String getKeyword() { return keyword; } public void setKeyword(String k) { keyword = k; }
    public String getInitialPassword() { return initialPassword; } public void setInitialPassword(String p) { initialPassword = p; }
}
