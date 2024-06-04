package es.gossan.core.mapper;

import java.io.Serializable;

import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.log4j.Logger;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.mapper.MapperFactoryBean;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;

public class MapperBeans<T> extends MapperFactoryBean<T> implements Serializable {

    private static final long serialVersionUID = 2353856735483405598L;

    private static final Logger LOGGER = Logger.getLogger(MapperBeans.class);

    private DataSourceTransactionManager dsManager;

    private SqlSessionFactory sqlSessionDefault;

    /**
     * Establece la sesion correspondiente en funcion del usuario.
     */
    private void init() {

        GosUserDTO user = JSFUtils.instance.getUser();

        if (user != null) {
            switch (user.getConnectionProfile()) {
                case PERFIL_UNO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryUno")));
                    break;
                case PERFIL_DOS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDos")));
                    break;
                case PERFIL_TRES:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryTres")));
                    break;
                case PERFIL_CUATRO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCuatro")));
                    break;
                case PERFIL_CINCO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCinco")));
                    break;
                case PERFIL_SEIS:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactorySeis")));
                    break;
                case PERFIL_SIETE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactorySiete")));
                    break;
                case PERFIL_OCHO:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryOcho")));
                    break;
                case PERFIL_NUEVE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryNueve")));
                    break;
                case PERFIL_DIEZ:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDiez")));
                    break;
                case PERFIL_ONCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryOnce")));
                    break;
                case PERFIL_DOCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryDoce")));
                    break;
                case PERFIL_TRECE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryTrece")));
                    break;
                case PERFIL_CATORCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryCatorce")));
                    break;
                case PERFIL_QUINCE:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(
                            (SqlSessionFactory) ContextLoader.getCurrentWebApplicationContext().getBean("sqlSessionFactoryQuince")));
                    break;
                default:
                    super.setSqlSessionTemplate(new SqlSessionTemplate(sqlSessionDefault));
                    sqlSessionDefault = null;
            }
        } else {
            LOGGER.warn("No existe usuario");
            super.setSqlSessionFactory(null);
            sqlSessionDefault = null;
        }
    }

    public void setSqlSessionDefault(SqlSessionFactory sqlSessionDefault) {
        this.sqlSessionDefault = sqlSessionDefault;
        init();
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

}
