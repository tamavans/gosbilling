package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.authority.AuthorityUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFOutCome;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

public class ManagerUserDomainBean extends BasicBean {

    private static final long serialVersionUID = -5328874053740045450L;
    private static final Logger logger = Logger.getLogger(ManagerUserDomainBean.class);

    private GossanUserDetailsManager dao;

    private List<DomainDTO> list; // dominios asignados
    private List<DomainDTO> other; // otros dominios
    private Long def; // dominio por defecto
    private String username = null;
    private HashMap<Long, DomainDTO> map = null; // listado original
    private Long[] selectedDomain;
    private Long[] selectedOther;

    private static final String GOSSAN_USERNAME = "GOSSAN";
    GosUser userlogin = null;
    private GosUser gosUser = null; // Usuario a modificar
    private boolean userLoggedIsSystemUser;
    private boolean userLoggedIsGossanUser;
    private boolean canEditUser = true;

    @Override
    public void init() {
        try {
            userlogin = JSFUtils.instance.getUser();

            if (userlogin == null) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No existe usuario identificado");
            }

            userLoggedIsSystemUser = userlogin.getSystemUser();
            userLoggedIsGossanUser = StringUtils.equalsIgnoreCase(userlogin.getUsername(), GOSSAN_USERNAME);

            list = null;
            other = null;
            username = JSFUtils.instance.getParameter(AttributeEnum.ELEMENT.name().toLowerCase());

            gosUser = this.dao.findUserByUserName(username);

            if (checkIfUserCanBeEdited()) {
                setUserDomains();
            } else {
                canEditUser = false;
                logger.debug(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.UPDATE_USER_PERMISSION_DENIED));
            }
        } catch (Exception e) {
            gosUser = null;
            setInitFacesMessageManagerException(e, logger);
        }
    }

    private boolean checkIfUserCanBeEdited() {
        boolean userEditedIsSystemUser = gosUser.getSystemUser();
        boolean userEditedIsGossanUser = StringUtils.equalsIgnoreCase(gosUser.getUsername(), GOSSAN_USERNAME);
        boolean userEditedIsSameAsSessionUser = StringUtils.equalsIgnoreCase(gosUser.getUsername(), userlogin.getUsername());
        boolean userEditedProfileIsSameAsSessionUserProfile = StringUtils.equalsIgnoreCase(gosUser.getSessionProfile().name(),
                userlogin.getSessionProfile().name());

        // Solo el usuario gossan puede editar usuarios de otros perfiles
        if (!userLoggedIsGossanUser && !userEditedProfileIsSameAsSessionUserProfile) {
            return false;
        }
        // Solo el usuario gossan puede editarse a sí mismo
        if (!userLoggedIsGossanUser && userEditedIsGossanUser) {
            return false;
        }
        // Solo el usuario gossan puede editar usuarios de sistema
        if (!userLoggedIsGossanUser && userEditedIsSystemUser) {
            return false;
        }
        // Solo los usuarios que no sean de sistemas pueden editarse a sí mismos excepto Gossan
        if (!userLoggedIsGossanUser && userLoggedIsSystemUser && userEditedIsSameAsSessionUser) {
            return false;
        }
        return true;
    }

    private void setUserDomains() {
        map = new HashMap<Long, DomainDTO>();
        list = dao.dominiosDeUsuario(new GosUser(username, "", AuthorityUtils.NO_AUTHORITIES));
        if (list != null && !list.isEmpty()) {
            for (DomainDTO d : list) {
                map.put(d.getId(), d);
            }
        }

        List<DomainDTO> total = dao.obtenerDominios();
        if (total != null && !total.isEmpty()) {
            other = new ArrayList<DomainDTO>();
            if (list != null && !list.isEmpty()) {
                boolean encontrado = false;
                for (DomainDTO d : total) {
                    encontrado = false;
                    for (DomainDTO i : list) {
                        if (def == null && i.getDf() != null && i.getDf().intValue() == 1) {
                            def = i.getId();
                        }
                        if (d.getId().equals(i.getId())) {
                            i.setName(d.getName());
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        other.add(d);
                    }
                }
            } else {
                list = new ArrayList<DomainDTO>();
                other = total;
            }
        }
    }

    public void anadirAlUsuario(ActionEvent e) {
        if (selectedOther != null && selectedOther.length > 0) {
            DomainDTO aux = null;
            for (Long id : selectedOther) {
                for (DomainDTO ele : other) {
                    if (ele.getId().equals(id)) {
                        aux = ele;
                        break;
                    }
                }
                list.add(aux);
                other.remove(aux);
                aux = null;
            }
            selectedOther = null;
        }
    }

    public void quitarAlUsuario(ActionEvent e) {
        if (selectedDomain != null && selectedDomain.length > 0) {
            DomainDTO aux = null;
            for (Long id : selectedDomain) {
                for (DomainDTO ele : list) {
                    if (ele.getId().equals(id)) {
                        aux = ele;
                        break;
                    }
                }
                list.remove(aux);
                other.add(aux);
                aux = null;
            }
            selectedDomain = null;
        }
    }

    public String saveDomains() {
        String outcome = null;
        try {
            Map<Long, DomainDTO> actual = new HashMap<Long, DomainDTO>();
            if (list != null && !list.isEmpty()) {
                if (def == null) {
                    def = list.get(0).getId();
                }
                for (DomainDTO d : list) {
                    actual.put(d.getId(), d);
                }
            }

            GosUser user = new GosUser(username, "", AuthorityUtils.NO_AUTHORITIES);
            // 1 iteramos y borramos los q sobran
            for (DomainDTO d : map.values()) {
                if (!actual.containsKey(d.getId())) {
                    dao.eliminarDominoUsuario(d, user);
                }
            }

            user.setDominios(new ArrayList<DomainDTO>());
            for (DomainDTO d : actual.values()) {
                d.setDf(d.getId().equals(def) ? 1 : 0);
                if (!map.containsKey(d.getId())) {
                    user.getDominios().add(d);
                } else {
                    dao.marcarDominioPorDefecto(d, user);
                }
            }

            dao.anadirDominios(user);
            outcome = StaticRed.GESTION_USUARIOS + "?faces-redirect=true&amp;";
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return outcome;
    }

    public String back() {
        return JSFOutCome.MANAGER.name();
    }

    public final GossanUserDetailsManager getDao() {
        return dao;
    }

    public final void setDao(GossanUserDetailsManager dao) {
        this.dao = dao;
    }

    public final List<DomainDTO> getList() {
        return list;
    }

    public final void setList(List<DomainDTO> list) {
        this.list = list;
    }

    public final List<DomainDTO> getOther() {
        return other;
    }

    public final void setOther(List<DomainDTO> other) {
        this.other = other;
    }

    public final Long getDef() {
        return def;
    }

    public final void setDef(Long def) {
        this.def = def;
    }

    public final Long[] getSelectedDomain() {
        return selectedDomain;
    }

    public final void setSelectedDomain(Long[] selectedDomain) {
        this.selectedDomain = selectedDomain;
    }

    public final Long[] getSelectedOther() {
        return selectedOther;
    }

    public final void setSelectedOther(Long[] selectedOther) {
        this.selectedOther = selectedOther;
    }

    public final boolean getCanEditUser() {
        return canEditUser;
    }

    public GosUser getGosUser() {
        return gosUser;
    }
}
