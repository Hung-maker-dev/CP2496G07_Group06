//-------------------------- MAIN ----------------------------//
//  Filename	:	EntityConverter.java
//  Purpose		:	Converts any entity <-> "EntityName:id" so select menus can bind to entities.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import mypack.util.EntityLookup;

/** Converts any entity <-> "EntityName:id" so select menus can bind to entities. */
@FacesConverter(value = "entityConverter", managed = true)
public class EntityConverter implements Converter<Object> {
    private EntityLookup lookup() {
        try {
            InitialContext ctx = new InitialContext();
            try {
                return (EntityLookup) ctx.lookup("java:global/Symphony/Symphony-ejb/EntityLookup");
            } catch (NamingException ignored) {
                return (EntityLookup) ctx.lookup("java:global/Symphony/Symphony-ejb/EntityLookup!mypack.util.EntityLookup");
            } finally {
                ctx.close();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Cannot resolve EntityLookup EJB", e);
        }
    }

    @Override public Object getAsObject(FacesContext c, UIComponent u, String v) {
        if (v == null || v.isBlank() || !v.contains(":")) return null;
        try { String[] p = v.split(":"); return lookup().find(p[0], Integer.valueOf(p[1])); } catch (Exception e) { return null; }
    }
    @Override public String getAsString(FacesContext c, UIComponent u, Object o) {
        return o == null ? "" : o.getClass().getSimpleName() + ":" + lookup().idOf(o);
    }
}
