package es.gossan.core.user.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class ManagerDomainBean extends BasicBean {

    private static final long serialVersionUID = -4648598549086523729L;

    private GossanUserDetailsManager dao;
    private DomainDTO dto; // Edit/Alta
    private DomainDTO selected;
    private List<DomainDTO> list;
    private boolean mode = true;

    @Override
    public void init() {
        list = dao.obtenerDominios();
        dto = new DomainDTO();
        mode = true;
    }

    public String assignPackages() {
        return StaticRed.PAQUETES_DOMINIOS + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_DOMINIO.name().toLowerCase() + "=" + selected.getId();
    }

    public void saveOrUpdate() {
        boolean valido = true;
        if (StringUtils.isBlank(dto.getName())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DOMAIN_VALIDATE_FIELD_NAME)));
        } else {
            if (list != null) {
                for (DomainDTO d : list) {
                    if ((dto.getId() == null || !dto.getId().equals(d.getId()))
                            && StringUtils.equalsIgnoreCase(StringUtils.trim(d.getName()), StringUtils.trim(dto.getName()))) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DOMAIN_VALIDATE_FIELD_NAME_EXISTS)));
                        break;
                    }
                }
            }
        }
        if (valido) {
            if (dto.getId() == null) {
                dao.crearDominio(dto);
            } else {
                dao.actualizarDominio(dto);
            }
            list = dao.obtenerDominios();
            dto = new DomainDTO();
            mode = true;
        }
    }

    public void delete() {
        if (selected != null && selected.getId() != null) {
            dao.eliminarDomino(selected);
            selected = null;
            list = dao.obtenerDominios();
        }
    }

    public void prepareModify() {
        if (selected != null) {
            dto = UtilsEnum.instance.clone(selected);
            mode = false;
        }
    }

    public void clean(ActionEvent event) {
        if (event != null) {
            FormReset.instance.cleanFields(event);
        }
        dto = new DomainDTO();
    }

    public final DomainDTO getDto() {
        return dto;
    }

    public final void setDto(DomainDTO dto) {
        this.dto = dto;
    }

    public final List<DomainDTO> getList() {
        return list;
    }

    public final void setList(List<DomainDTO> list) {
        this.list = list;
    }

    public final GossanUserDetailsManager getDao() {
        return dao;
    }

    public final void setDao(GossanUserDetailsManager dao) {
        this.dao = dao;
    }

    public final DomainDTO getSelected() {
        return selected;
    }

    public final void setSelected(DomainDTO selected) {
        this.selected = selected;
    }

    public final boolean isMode() {
        return mode;
    }

    public final void setMode(boolean mode) {
        this.mode = mode;
    }
}
