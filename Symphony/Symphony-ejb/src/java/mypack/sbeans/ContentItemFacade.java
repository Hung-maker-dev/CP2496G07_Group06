//-------------------------- MAIN ----------------------------//
//  Filename	:	ContentItemFacade.java
//  Purpose		:	Session bean (facade) truy vấn dữ liệu
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.sbeans;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import mypack.ebeans.ContentItem;

@Stateless
public class ContentItemFacade extends AbstractFacade<ContentItem> {

    @PersistenceContext(unitName = "SymphonyPU")
    private EntityManager em;

    public ContentItemFacade() { super(ContentItem.class); }

    @Override protected EntityManager getEntityManager() { return em; }

    public List<ContentItem> findPublishedByType(String type) {
        return em.createQuery(
                "SELECT c FROM ContentItem c WHERE c.contentType = :type AND c.status = :status ORDER BY c.displayOrder",
                ContentItem.class)
                .setParameter("type", type)
                .setParameter("status", "Published")
                .getResultList();
    }

    @Override
    public long countReferences(Object id) {
        long c = 0;
        return c;
    }
}
