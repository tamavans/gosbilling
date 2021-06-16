package es.gossan.gosbilling.sate.system;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;

public class StatePoolBean {

    private DataSourceTransactionManager dsManager;
    private String stateDesc = "";

    public StatePoolBean() {
    }

    public void init() {
        // HikariDataSource pool = (HikariDataSource) dsManager.getDataSource();
        // stateDesc = "DataSourceName: " + pool.getDataSourceName();
        // stateDesc += " <br />";
        //
        // stateDesc += "Driver: " + String.valueOf(pool.getDriverClass());
        // stateDesc += " <br />";
        //
        // stateDesc += "Descripcion: " + String.valueOf(pool.getDescription());
        // stateDesc += " <br />";
        //
        // stateDesc += "Tamaño del pool (inicial/max): " + String.valueOf(pool.getInitialPoolSize()) + " / " + String.valueOf(pool.getMaxPoolSize());
        // stateDesc += " <br />";
        // try {
        // stateDesc += "Coenxiones: " + String.valueOf(pool.getNumConnectionsAllUsers());
        // stateDesc += " <br />";
        //
        // stateDesc += "Conexiones Ocupadas: " + String.valueOf(pool.getNumBusyConnectionsAllUsers());
        // stateDesc += " <br />";
        //
        // stateDesc += "Conexiones no cerradas: " + String.valueOf(pool.getNumUnclosedOrphanedConnectionsAllUsers());
        // stateDesc += " <br />";
        //
        // stateDesc += "Conexiones Idle (libres): " + String.valueOf(pool.getNumIdleConnectionsAllUsers());
        // stateDesc += " <br />";
        //
        // stateDesc += "Hilos en Espera (usuario def - Awaiting Checkout): " + String.valueOf(pool.getNumThreadsAwaitingCheckoutDefaultUser());
        // stateDesc += " <br />";
        //
        // stateDesc += "Tamño pool hilos: " + String.valueOf(pool.getThreadPoolSize());
        // stateDesc += " <br />";
        //
        // stateDesc += "Hilos Activos: " + String.valueOf(pool.getThreadPoolNumActiveThreads());
        // stateDesc += " <br />";
        //
        // stateDesc += "Hilos Idle (libres): " + String.valueOf(pool.getThreadPoolNumIdleThreads());
        // stateDesc += " <br />";
        //
        // stateDesc += "Hilos con tareas pendientes: " + String.valueOf(pool.getThreadPoolNumTasksPending());
        // stateDesc += " <br />";
        //
        // } catch (Exception ex) {
        // ex.printStackTrace();
        // }
    }

    /**
     * @return the dsManager
     */
    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    /**
     * @return the stateDesc
     */
    public String getStateDesc() {
        return stateDesc;
    }

    /**
     * @param stateDesc
     *            the stateDesc to set
     */
    public void setStateDesc(String stateDesc) {
        this.stateDesc = stateDesc;
    }
}
