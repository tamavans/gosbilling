package es.gossan.core.mapper;

import java.io.Serializable;

import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.log4j.Logger;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;

public class MapperBeans<T> extends MapperFactoryBean<T> implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 2353856735483405598L;

    private static final Logger LOGGER = Logger.getLogger(MapperBeans.class);

    /**
     * dsManager
     */
    private DataSourceTransactionManager dsManager;

    // ** session **/
    private SqlSessionFactory sqlSessionDefault;

    /**
     * Establece la sesion correspondiente en funcion del usuario.
     */
    private void init() {

        GosUser user = JSFUtils.instance.getUser();

        if (user != null) {
            switch (user.getSessionProfile()) {
                case PERFIL_UNO:
                    // actualiza la factory
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryUno")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceUno"));
                    break;
                case PERFIL_DOS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDos")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceDos"));
                    break;
                case PERFIL_TRES:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryTres")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceTres"));
                    break;
                case PERFIL_CUATRO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCuatro")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceCuatro"));
                    break;
                case PERFIL_CINCO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCinco")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceCinco"));
                    break;
                case PERFIL_SEIS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactorySeis")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceSeis"));
                    break;
                case PERFIL_SIETE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactorySiete")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceSiete"));
                    break;
                case PERFIL_OCHO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryOcho")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceOcho"));
                    break;
                case PERFIL_NUEVE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryNueve")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceNueve"));
                    break;
                case PERFIL_DIEZ:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDiez")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceDiez"));
                    break;
                case PERFIL_ONCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryOnce")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceOnce"));
                    break;
                case PERFIL_DOCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDoce")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceDoce"));
                    break;
                case PERFIL_TRECE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryTrece")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceTrece"));
                    break;
                case PERFIL_CATORCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCatorce")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceCatorce"));
                    break;
                case PERFIL_QUINCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryQuince")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceQuince"));
                    break;
                default:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(sqlSessionDefault));
                    // dsManager.setDataSource(dsDefault);
                    sqlSessionDefault = null;
            }
        } else {
            LOGGER.warn("No existe usuario");
            // dsManager.setDataSource(dsDefault);
            super.setSqlSessionFactory(null);
            // TODO: elevar excepcion o bien asignar session por defecto.
            sqlSessionDefault = null;
        }

        // actualizarSesionNoCasesSensitive();

        // updateActiveSessions();
    }

    /**
     * 
     */
    // private void actualizarSesionNoCasesSensitive() {
    // if (getSqlSession() != null) {
    // ignorar mayus min y acentos
    // Connection conn = null;
    // Statement st = null;
    // try {
    // conn = dsManager.getDataSource().getConnection();
    // if (!(conn instanceof org.hsqldb.jdbc.JDBCConnection)) {
    // st = conn.createStatement();
    // st.executeUpdate("alter session set nls_comp=linguistic");
    // st.executeUpdate("alter session set nls_sort=binary_ai");
    // if (!conn.getAutoCommit()) {
    // conn.commit();
    // }
    // }
    // } catch (Exception ex) {
    // LOGGER.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
    // } finally {
    // if (st != null) {
    // try {
    // st.close();
    // } catch (SQLException e) {
    // LOGGER.error(e.getMessage(), e);
    // }
    // }
    // if (conn != null) {
    // try {
    // conn.close();
    // } catch (SQLException e) {
    // LOGGER.error(e.getMessage(), e);
    // }
    // }
    // }
    // }
    // }

    /**
     * @param sqlSessionDefault
     *            the sqlSessionDefault to set
     */
    public void setSqlSessionDefault(SqlSessionFactory sqlSessionDefault) {
        this.sqlSessionDefault = sqlSessionDefault;
        init();
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

}
