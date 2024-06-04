package es.gossan.gosbilling.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.core.utils.IUtilsMessages;
import es.gossan.core.utils.UtilsMessagesEnum;

@Configuration
public class SpringAppConfig {
    public SpringAppConfig() {
        System.out.println("------------------ SpringAppConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }

    @Bean(name = "utilsMessages")
    @RequestScope
    public IUtilsMessages getMessageUtils() {
        return UtilsMessagesEnum.instance;
    }

}
