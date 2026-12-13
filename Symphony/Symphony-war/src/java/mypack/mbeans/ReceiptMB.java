//-------------------------- MAIN ----------------------------//
//  Filename	:	ReceiptMB.java
//  Purpose		:	UC30.5 Issue and Reprint Receipts: printable receipt; students can only see their own.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.mbeans;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import mypack.ebeans.*;
import mypack.sbeans.*;

/** UC30.5 Issue and Reprint Receipts: printable receipt; students can only see their own. */
@Named("receiptMB")
@jakarta.enterprise.context.RequestScoped
public class ReceiptMB {
    @EJB private PaymentFacade payments;
    @Inject private AuthMB auth;
    private Integer id;
    public Payment getPayment() {
        if (id == null) return null;
        Payment p = payments.find(id);
        if (p == null || !"Confirmed".equals(p.getStatus())) return null;
        if (auth.hasRole("Student") && !p.getStudent().getUser().equals(auth.getUser())) return null;
        return p;
    }
    public Integer getId() { return id; } public void setId(Integer v) { id = v; }
}
