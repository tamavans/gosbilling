package es.gossan.core.dto;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.user.bean.DomainDTO;

/**
 * Contiene los datos básicos del usuario
 * 
 * @author jmsanchezmartagon
 * 
 */
public class GosUser extends User implements Serializable {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = 214760282550356411L;

    /**
     * nombre y apellidos del usuario
     */
    private String personalName;

    /**
     * indica el dataSource al que se conecta el usuario.
     */
    private SessionProfileEnum sessionProfile;

    private List<DomainDTO> dominios;

    private String digestPasswd;

    private Map<Long, DomainDTO> dominiosComoMapa;

    public GosUser(String username, String password, Collection<? extends GrantedAuthority> authorities) {
        this(username, password, true, true, true, true, authorities);

    }

    public GosUser(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired,
            boolean accountNonLocked, Collection<? extends GrantedAuthority> authorities) {
        this(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, "", "", authorities);
    }

    public GosUser(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired,
            boolean accountNonLocked, String dataSource, String personalName, Collection<? extends GrantedAuthority> authorities) {
        this(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, SessionProfileEnum.inverse(dataSource),
                personalName, authorities);
    }

    public GosUser(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired,
            boolean accountNonLocked, SessionProfileEnum dataSource, String personalName, Collection<? extends GrantedAuthority> authorities) {
        super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.personalName = personalName;
        this.sessionProfile = dataSource;
    }

    /**
     * @return the sessionProfile
     */
    public SessionProfileEnum getSessionProfile() {
        return sessionProfile;
    }

    /**
     * @return the personalName
     */
    public String getPersonalName() {
        return personalName;
    }

    /**
     * @param personalName
     *            the personalName to set
     */
    public void setPersonalName(String personalName) {
        this.personalName = personalName;
    }

    /**
     * @param sessionProfile
     *            the sessionProfile to set
     */
    public void setSessionProfile(SessionProfileEnum sessionProfile) {
        this.sessionProfile = sessionProfile;
    }

    /**
     * @return the digestPasswd
     */
    public String getDigestPasswd() {
        return digestPasswd;
    }

    /**
     * @param digestPasswd
     *            the digestPasswd to set
     */
    public void setDigestPasswd(String digestPasswd) {
        this.digestPasswd = digestPasswd;
    }

    public Map<Long, DomainDTO> getDominiosComoMapa() {
        return dominiosComoMapa;
    }

    /**
     * @return the dominios
     */
    public final List<DomainDTO> getDominios() {
        return dominios;
    }

    /**
     * @param dominios
     *            the dominios to set
     */
    public final void setDominios(List<DomainDTO> dominios) {
        this.dominios = dominios;
        if (dominios != null && !dominios.isEmpty()) {
            dominiosComoMapa = new HashMap<Long, DomainDTO>();
            if (dominios != null && !dominios.isEmpty()) {
                for (DomainDTO d : dominios) {
                    dominiosComoMapa.put(d.getId(), d);
                }
            }
        } else {
            dominiosComoMapa = null;
        }
    }

}
