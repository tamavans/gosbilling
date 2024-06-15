package es.gossan.gosbilling.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;

import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.utils.Constantes;

@Configuration
public class SpringJDBCConfig {

    @Autowired
    private ContextApp contextApp;

    public SpringJDBCConfig() {
        System.out.println("------------------ SpringJDBCConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }

    /**
     * Conexiones a la bases de datos.
     */
    @Bean(name = "dataSource")
    @Scope("prototype")
    public DataSource getDataSource() {
        return createTXManger().getDataSource();
    }

    /**
     * Genera un DataSourceTransactionManager para gestionar las transacciones con la BD.
     */
    @Bean(name = "txManager")
    @Scope("prototype")
    public DataSourceTransactionManager createTXManger() {
        ConnectionProfileEnum profile = contextApp.getProfile();
        String beanName = Constantes.ContextObjectName.TRANSACTION;

        switch (profile) {
            case DEFAULT:
                beanName += "def";
                break;
            case PERFIL_UNO:
                beanName += "01";
                break;
            case PERFIL_DOS:
                beanName += "02";
                break;
            case PERFIL_TRES:
                beanName += "03";
                break;
            case PERFIL_CUATRO:
                beanName += "04";
                break;
            case PERFIL_CINCO:
                beanName += "05";
                break;
            case PERFIL_SEIS:
                beanName += "06";
                break;
            case PERFIL_SIETE:
                beanName += "07";
                break;
            case PERFIL_OCHO:
                beanName += "08";
                break;
            case PERFIL_NUEVE:
                beanName += "09";
                break;
            case PERFIL_DIEZ:
                beanName += "10";
                break;
            case PERFIL_ONCE:
                beanName += "11";
                break;
            case PERFIL_DOCE:
                beanName += "12";
                break;
            case PERFIL_TRECE:
                beanName += "13";
                break;
            case PERFIL_CATORCE:
                beanName += "14";
                break;
            case PERFIL_QUINCE:
                beanName += "15";
                break;
            default:
                beanName = null;
        }

        if (beanName == null) {
            return null;
        } else {
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();
            if (webApplicationContext == null) {
                return null;
            } else {
                return (DataSourceTransactionManager) webApplicationContext.getBean(beanName);
            }
        }
    }

    @Bean(name = "jdbcTemplate")
    @Scope("prototype")
    public JdbcTemplate getJDBCTemplate() {
        DataSourceTransactionManager dataSourceTransactionManager = createTXManger();

        if (dataSourceTransactionManager == null || dataSourceTransactionManager.getDataSource() == null) {
            return null;
        } else {
            return new JdbcTemplate(dataSourceTransactionManager.getDataSource());
        }
    }
}
