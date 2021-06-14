package es.gossan.core.dto;

import java.io.Serializable;

import es.gossan.core.mapper.SessionProfileEnum;

/**
 * Contiene los datos básicos del usuario
 * @author jmsanchezmartagon
 *
 */
public class UserDTO implements Serializable {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = 214760282550356411L;
    
    /**
     * nombre del usuario
     */
    private String name;
    /**
     * apellidos del usuario
     */
    private String surname;
    
    /**
     * identificador de usuario
     */
    private String username;
    /**
     * contraseña.
     */
    private String pass;
    
    /**
     * indica el dataSource al que se conecta el usuario.
     */
    private SessionProfileEnum sessionProfile;
    
    public UserDTO() {
        sessionProfile = SessionProfileEnum.DEFAULT;
    }
    
    /**
     * @return the name
     */
    public String getName() {
        return name;
    }
    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    /**
     * @return the surname
     */
    public String getSurname() {
        return surname;
    }
    /**
     * @param surname the surname to set
     */
    public void setSurname(String surname) {
        this.surname = surname;
    }
    /**
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    /**
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    /**
     * @return the pass
     */
    public String getPass() {
        return pass;
    }
    /**
     * @param pass the pass to set
     */
    public void setPass(String pass) {
        this.pass = pass;
    }
    /**
     * @return the sessionProfile
     */
    public SessionProfileEnum getSessionProfile() {
        return sessionProfile;
    }
    /**
     * @param sessionProfile the sessionProfile to set
     */
    public void setSessionProfile(SessionProfileEnum sessionProfile) {
        this.sessionProfile = sessionProfile;
    }
   
    
}
