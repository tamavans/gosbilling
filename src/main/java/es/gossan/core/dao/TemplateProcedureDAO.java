/**
 * 
 */
package es.gossan.core.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.support.nativejdbc.C3P0NativeJdbcExtractor;

import es.gossan.core.mapper.exception.GossanMapperException;

/**
 * @author jmsanchezmartagon
 * 
 */
public abstract class TemplateProcedureDAO {

    // Aplicando algo parecido a cluosure en JAva
    // interfaz para ejecutar procedimientos almacenados con el método generico
    public abstract Object doQuery(Connection conn, CallableStatement ocs) throws SQLException;

    public Object doProcedurePLSQL(DataSourceTransactionManager dsManager, String procedure) throws GossanMapperException {
        Connection conn = null;
        Connection connNative = null;
        CallableStatement ocs = null;
        Object o = null;

        try {
            conn = dsManager.getDataSource().getConnection();
            connNative = new C3P0NativeJdbcExtractor().getNativeConnection(C3P0NativeJdbcExtractor.getRawConnection(conn));
            // if (dsManager.getDataSource() instanceof BasicDataSource) {
            // DelegatingConnection dcon = new DelegatingConnection(conn);
            // Connection ocon = dcon.getInnermostDelegate();
            // ocs = ocon.prepareCall(procedure);
            // o = doQuery(ocon, ocs);
            // } else {
            ocs = connNative.prepareCall(procedure);
            o = doQuery(connNative, ocs);
            // }
            connNative = null;

        } catch (SQLException e) {
            throw new GossanMapperException(e.getMessage(), e);
        } finally {
            if (ocs != null) {
                try {
                    ocs.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    throw new GossanMapperException(e.getMessage(), e);
                }
            }
        }

        return o;
    }
}
