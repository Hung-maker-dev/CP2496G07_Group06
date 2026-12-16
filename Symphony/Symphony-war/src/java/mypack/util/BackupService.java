//-------------------------- MAIN ----------------------------//
//  Filename	:	BackupService.java
//  Purpose		:	UC10.2 Back Up and Restore Data. BACKUP/RESTORE cannot run inside a transaction, so Exams bean uses plain JDBC with no transaction.
//  Create date	:	12/12/2026
//  Author		:	Symphony Team (cp2596g07_g06)
//  Version		:	1.0
//  Copyright	:	Symphony Limited

package mypack.util;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;

/** UC10.2 Back Up and Restore Data. BACKUP/RESTORE cannot run inside a transaction, so Exams bean uses plain JDBC with no transaction. */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class BackupService {
    @Resource(lookup = "cp2596g07_g06_datasource") private DataSource ds;
    public static final String DB = "cp2596g07_g06_symphony";

    /** Writes a full backup to a file on the SQL Server machine (the folder must be writable by the SQL Server service). */
    public void backup(String serverPath) throws Exception {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            c.setAutoCommit(true);
            s.execute("BACKUP DATABASE [" + DB + "] TO DISK = N'" + serverPath.replace("'", "''") + "' WITH INIT, CHECKSUM, FORMAT");
        }
    }
    /** Restores the database from a backup file. All other sessions are disconnected during the restore. */
    public void restore(String serverPath) throws Exception {
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            c.setAutoCommit(true);
            s.execute("USE master");
            s.execute("ALTER DATABASE [" + DB + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE");
            try { s.execute("RESTORE DATABASE [" + DB + "] FROM DISK = N'" + serverPath.replace("'", "''") + "' WITH REPLACE"); }
            finally { s.execute("ALTER DATABASE [" + DB + "] SET MULTI_USER"); }
        }
    }
}
