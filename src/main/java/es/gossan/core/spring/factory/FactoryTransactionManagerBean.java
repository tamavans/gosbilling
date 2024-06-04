package es.gossan.core.spring.factory;

import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;

public class FactoryTransactionManagerBean {

    public DataSourceTransactionManager createTXManger() {
        GosUserDTO gu = JSFUtils.instance.getUser();
        if (gu != null) {
            switch (gu.getConnectionProfile()) {
                case PERFIL_UNO:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm01");
                case PERFIL_DOS:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm02");
                case PERFIL_TRES:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm03");
                case PERFIL_CUATRO:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm04");
                case PERFIL_CINCO:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm05");
                case PERFIL_SEIS:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm06");
                case PERFIL_SIETE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm07");
                case PERFIL_OCHO:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm08");
                case PERFIL_NUEVE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm09");
                case PERFIL_DIEZ:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm10");
                case PERFIL_ONCE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm11");
                case PERFIL_DOCE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm12");
                case PERFIL_TRECE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm13");
                case PERFIL_CATORCE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm14");
                case PERFIL_QUINCE:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txm15");
                default:
                    return (DataSourceTransactionManager) ContextLoader.getCurrentWebApplicationContext().getBean("txmdef");
            }
        }
        return null;
    }
}
