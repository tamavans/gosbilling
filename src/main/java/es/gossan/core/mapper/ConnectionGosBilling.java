package es.gossan.core.mapper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.apache.log4j.Logger;

import com.mchange.v2.c3p0.AbstractConnectionCustomizer;
import com.mchange.v2.c3p0.ConnectionCustomizer;

/**
 * Personalizamos la conexión para añadir case insensitive
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ConnectionGosBilling extends AbstractConnectionCustomizer {
    private static Logger msLogger = Logger.getLogger(ConnectionCustomizer.class);

    public void onAcquire(Connection c, String pdsIdt) {
        Statement statement = null;
        try {
            statement = c.createStatement();
            // BUSQUEDAS SIN ACENTOS
            statement.addBatch("alter session set nls_comp=linguistic");
            // ORDENACION SIN ACENTOS
            statement.addBatch("alter session set nls_sort=binary_ai");
            statement.addBatch("ALTER SESSION SET CURRENT_SCHEMA=" + c.getMetaData().getUserName());
            statement.addBatch("call DBMS_APPLICATION_INFO.SET_CLIENT_INFO('GosBilling')");
            // c.prepareCall("call DBMS_APPLICATION_INFO.SET_CLIENT_INFO('GosBilling')").execute()
            statement.executeBatch();
        } catch (SQLException e) {
            msLogger.error("###########> Alter session failed!!! <###########", e);
        } finally {
            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                    msLogger.error("###########> Alter session failed in CLOSE !!! <###########", e);
                }

            }
        }
    }

}
