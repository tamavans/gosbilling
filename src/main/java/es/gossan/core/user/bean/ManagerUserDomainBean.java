package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.event.ActionEvent;

import org.apache.log4j.Logger;
import org.springframework.security.core.authority.AuthorityUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;

public class ManagerUserDomainBean extends BasicBean {

    /**
     * serial uid
     */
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

    @Override
    public void init() {
        list = null;
        other = null;
        username = JSFUtils.instance.getParameter(AttributeEnum.ELEMENT.name().toLowerCase());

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

    /**
     * @return the dao
     */
    public final GossanUserDetailsManager getDao() {
        return dao;
    }

    /**
     * @param dao
     *            the dao to set
     */
    public final void setDao(GossanUserDetailsManager dao) {
        this.dao = dao;
    }

    /**
     * @return the list
     */
    public final List<DomainDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public final void setList(List<DomainDTO> list) {
        this.list = list;
    }

    /**
     * @return the other
     */
    public final List<DomainDTO> getOther() {
        return other;
    }

    /**
     * @param other
     *            the other to set
     */
    public final void setOther(List<DomainDTO> other) {
        this.other = other;
    }

    /**
     * @return the def
     */
    public final Long getDef() {
        return def;
    }

    /**
     * @param def
     *            the def to set
     */
    public final void setDef(Long def) {
        this.def = def;
    }

    /**
     * @return the selectedDomain
     */
    public final Long[] getSelectedDomain() {
        return selectedDomain;
    }

    /**
     * @param selectedDomain
     *            the selectedDomain to set
     */
    public final void setSelectedDomain(Long[] selectedDomain) {
        this.selectedDomain = selectedDomain;
    }

    /**
     * @return the selectedOther
     */
    public final Long[] getSelectedOther() {
        return selectedOther;
    }

    /**
     * @param selectedOther
     *            the selectedOther to set
     */
    public final void setSelectedOther(Long[] selectedOther) {
        this.selectedOther = selectedOther;
    }

}
