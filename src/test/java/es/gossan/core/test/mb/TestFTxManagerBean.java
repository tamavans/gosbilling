package es.gossan.core.test.mb;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;

public class TestFTxManagerBean {

    public DataSourceTransactionManager createTXManger() {
        GosUserDTO gu = JSFUtils.instance.getUser();
        ApplicationContext appcontext = new ClassPathXmlApplicationContext("/META-INF/test-application-config.xml");
        if (gu != null) {
            switch (gu.getConnectionProfile()) {
                case PERFIL_UNO:
                    return (DataSourceTransactionManager) appcontext.getBean("txm01");
                case PERFIL_DOS:
                    return (DataSourceTransactionManager) appcontext.getBean("txm02");
                case PERFIL_TRES:
                    return (DataSourceTransactionManager) appcontext.getBean("txm03");
                case PERFIL_CUATRO:
                    return (DataSourceTransactionManager) appcontext.getBean("txm04");
                case PERFIL_CINCO:
                    return (DataSourceTransactionManager) appcontext.getBean("txm05");
                case PERFIL_SEIS:
                    return (DataSourceTransactionManager) appcontext.getBean("txm06");
                case PERFIL_SIETE:
                    return (DataSourceTransactionManager) appcontext.getBean("txm07");
                case PERFIL_OCHO:
                    return (DataSourceTransactionManager) appcontext.getBean("txm08");
                case PERFIL_NUEVE:
                    return (DataSourceTransactionManager) appcontext.getBean("txm09");
                case PERFIL_DIEZ:
                    return (DataSourceTransactionManager) appcontext.getBean("txm10");
                default:
                    return (DataSourceTransactionManager) appcontext.getBean("txmdef");
            }
        }

        return (DataSourceTransactionManager) appcontext.getBean("txmdef");
    }
}
