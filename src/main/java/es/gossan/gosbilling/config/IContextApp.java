package es.gossan.gosbilling.config;

import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;

import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.user.bean.DomainDTO;

public interface IContextApp {

    ConnectionProfileEnum getProfile();

    Map<String, Object> userInfo();

    String getRequestLocale();

    /**
     * @return Devuelve el usuario autenticado. Si no existe devuelve null.
     */
    GosUserDTO getUser();

    Optional<DomainDTO> getDomain();

    /**
     * @return Devuelve el objeto derivado del proceso de autenticación. Contiene todos los permisos del usuario.
     */
    Authentication getUserAuthenticated();
}
