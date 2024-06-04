package es.gossan.core.test.mb;

import java.io.Serializable;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.log4j.Logger;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;

public class TestMpBean<T> extends MapperFactoryBean<T> implements Serializable {

    /**      
         *          
         */
    private static final long serialVersionUID = 2353856735483405598L;

    private static final Logger LOGGER = Logger.getLogger(TestMpBean.class);

    /**
     * dsManager
     */
    private DataSourceTransactionManager dsManager;

    // ** session **/
    private SqlSessionFactory sqlSessionDefault;

    /**
     * Establece la sesion correspondiente en funcion del usuario.
     */
    public void init() {

        GosUserDTO user = JSFUtils.instance.getUser();

        if (user != null) {
            switch (user.getConnectionProfile()) {
                case PERFIL_UNO:
                    // actualiza la factory
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryUno")));
                    // actualiza la transaccion
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceUno"));
                    break;
                case PERFIL_DOS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryDos")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceDos"));
                    break;
                case PERFIL_TRES:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryTres")));
                    dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceTres"));
                    break;
                case PERFIL_CUATRO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryCuatro")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceCuatro"));
                    break;
                case PERFIL_CINCO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryCinco")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceCinco"));
                    break;
                case PERFIL_SEIS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactorySeis")));
                    dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceSeis"));
                    break;
                case PERFIL_SIETE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactorySiete")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceSiete"));
                    break;
                case PERFIL_OCHO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryOcho")));
                    dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceOcho"));
                    break;
                case PERFIL_NUEVE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryNueve")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceNueve"));
                    break;
                case PERFIL_DIEZ:
                    super.setSqlSessionTemplate(new SqlSessionTemplate((SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean(
                            "sqlSessionFactoryDiez")));
                    // dsManager.setDataSource((DataSource) ContextLoader.getCurrentWebApplicationContext().getBean("def_dataSourceDiez"));
                    break;
                default:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(sqlSessionDefault));
                    // dsManager.setDataSource(dsDefault);
                    sqlSessionDefault = null;
            }
        } else {
            LOGGER.warn("No existe usuario");
            // dsManager.setDataSource(dsDefault);
            super.setSqlSessionTemplate(new SqlSessionTemplate(sqlSessionDefault));
            // super.setSqlSessionFactory(null);
            // TODO: elevar excepcion o bien asignar session por defecto.
            sqlSessionDefault = null;
        }

    }

    /**
     * @param sqlSessionDefault
     *            the sqlSessionDefault to set
     */
    public void setSqlSessionDefault(SqlSessionFactory sqlSessionDefault) {
        this.sqlSessionDefault = sqlSessionDefault;
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

}
