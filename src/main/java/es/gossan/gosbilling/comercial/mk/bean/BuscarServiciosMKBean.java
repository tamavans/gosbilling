package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

/**
 * Tipico buscador NO WIZARD
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscarServiciosMKBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6558417227980550766L;
    private static final Logger logger = Logger.getLogger(BuscarServiciosMKBean.class);

    private IServiciosMKBusiness serviciosMKBusiness;

    private List<ServiciosMKDTO> list;
    private ServiciosMKDTO dto;
    private ServiciosMKDTO selected;
    private int numResultados;

    @Override
    public void init() {
        dto = new ServiciosMKDTO();
        dto.setProducto(new ProductoGEDTO());
        numResultados = 0;
    }

    public void buscar(ActionEvent evt) {
        if (!StringUtils.isBlank(dto.getName())) {
            dto.setName("%" + dto.getName().trim() + "%");
        } else {
            dto.setName(null);
        }

        numResultados = 0;

        try {
            list = serviciosMKBusiness.find(dto);
            if (list != null && !list.isEmpty()) {
                numResultados = list.size();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String alta() {
        return StaticRed.ALTA_SERVICIO + StaticRed.JSF_STATIC_REDIRECT;
    }

}
