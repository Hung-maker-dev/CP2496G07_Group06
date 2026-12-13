//-------------------------- MAIN ----------------------------//
//  Filename	:	EntityLookup.java
//  Purpose		:	Lớp hỗ trợ
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Stateless
public class EntityLookup {
    @PersistenceContext(unitName = "SymphonyPU") private EntityManager em;
    public Object find(String simpleName, Integer id) throws ClassNotFoundException { return em.find(Class.forName("mypack.ebeans." + simpleName), id); }
    public Object idOf(Object e) { return em.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(e); }
}
