package es.gossan.gosbilling.config;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.user.bean.DomainDTO;

@Component("contextApp")
public class ContextApp implements IContextApp {

    @Override
    public ConnectionProfileEnum getProfile() {
        GosUserDTO gosUser = getUser();
        if (gosUser != null) {
            return gosUser.getConnectionProfile();
        }
        return null;
    }

    @Override
    public Map<String, Object> userInfo() {
        return new TreeMap<>();
    }

    @Override
    public String getRequestLocale() {
        String lang = (String) JSFUtils.instance.getSessionAttribute(AttributeEnum.LANG.name());

        if (!StringUtils.isBlank(lang)) {
            if (StringUtils.equalsIgnoreCase("ES_ES", lang)) {
                return "es";
            } else if (StringUtils.equalsIgnoreCase("en_en", lang)) {
                return "en";
            } else if (StringUtils.equalsIgnoreCase("ca_es", lang)) {
                return "ca";
            }
        }

        return "es";
    }

    @Override
    public GosUserDTO getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof GosUserDTO gosUser) {
            return gosUser;
        }
        return null;
    }

    @Override
    public Optional<DomainDTO> getDomain() {
        GosUserDTO user = getUser();
        if (user != null && user.getDominios() != null && !user.getDominios().isEmpty()) {
            DomainDTO domain = null;
            for (DomainDTO item : user.getDominios()) {
                if (domain == null || item.getDf() != null) {
                    domain = item;
                }
            }
            return Optional.of(domain);
        }
        return Optional.empty();
    }

    @Override
    public Authentication getUserAuthenticated() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
