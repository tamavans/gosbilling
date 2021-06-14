/**
 * 
 */
package es.gossan.core.user.bean;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.userdetails.UserDetails;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * Gestiona los datos del perfil de cada usuario.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ProfileUserBean extends BasicBean {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -751729365420816999L;

    /**
     * contiene los datos del usuario logado.
     */
    private UserNodeData user;

    /**
     * dao gossanUserDetailsManager
     */
    private GossanUserDetailsManager gossanUserDetailsManager;

    @Override
    public void init() {
        GosUser gosUser = JSFUtils.instance.getUser();
        user = new UserNodeData();
        user.setAccess(gosUser.getSessionProfile().name());
        user.setName(gosUser.getUsername());
        user.setPersonalName(gosUser.getPersonalName());
    }

    /**
     * actualizar la contraseña del usuario.
     */
    public void updatePass() {

        if (!StringUtils.isBlank(this.user.getOldPasswd())) {
            if (validPasswd()) {
                UserDetails userDetails = this.gossanUserDetailsManager.loadUserByUsername(user.getName());

                if (StringUtils.equals(userDetails.getPassword(), user.getOldPasswd())) {
                    this.gossanUserDetailsManager.changePassword(user.getOldPasswd(), user.getPasswd());
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
                } else {
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_PROFILE_VAL_CHANGE_PASS)));
                }
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_REPASS)));
        }
    }

    /**
     * Actualiza el usuario
     */
    public void update() {
        GosUser gosUser = JSFUtils.instance.getUser();

        this.gossanUserDetailsManager.updatePersonalNameFormUser(gosUser.getUsername(), user.getPersonalName());
        gosUser.setPersonalName(user.getPersonalName());
        FacesContext.getCurrentInstance().addMessage(
                "messages",
                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));
    }

    /**
     * Valida la contraseña.
     * 
     * @return true si es valido, false en caso contrario.
     */
    private boolean validPasswd() {
        boolean valid = true;
        FacesMessage msg;

        if (StringUtils.isBlank(user.getPasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_PASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        if (valid && !StringUtils.equals(user.getPasswd(), user.getRepasswd())) {
            valid = false;
            msg = new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CREATE_USER_VAL_REPASS));
            FacesContext.getCurrentInstance().addMessage(null, msg);
        }

        return valid;
    }

    /**
     * @return the user
     */
    public UserNodeData getUser() {
        return user;
    }

    /**
     * @param user
     *            the user to set
     */
    public void setUser(UserNodeData user) {
        this.user = user;
    }

    /**
     * @return the gossanUserDetailsManager
     */
    public GossanUserDetailsManager getGossanUserDetailsManager() {
        return gossanUserDetailsManager;
    }

    /**
     * @param gossanUserDetailsManager
     *            the gossanUserDetailsManager to set
     */
    public void setGossanUserDetailsManager(GossanUserDetailsManager gossanUserDetailsManager) {
        this.gossanUserDetailsManager = gossanUserDetailsManager;
    }

}
