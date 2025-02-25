package es.gossan.gosbilling.co.bean;

import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.gosbilling.cobros.co.business.ICtasPagosCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CtasPagosCODTO;
import jakarta.annotation.PostConstruct;

@Component
@Scope("view")
public class CtasPagosCOBean extends BasicBean {

    private static final long serialVersionUID = 3087430900166648115L;

    private static final Logger logger = Logger.getLogger(CtasPagosCOBean.class);

    private ICtasPagosCOBusiness ctasPagosCOBusiness;

    private List<CtasPagosCODTO> list;
    private CtasPagosCODTO dto;
    private CtasPagosCODTO selected;
    private boolean editar = false;

    @Autowired
    public CtasPagosCOBean(ICtasPagosCOBusiness ctasPagosCOBusiness) {
        this.ctasPagosCOBusiness = ctasPagosCOBusiness;
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            clean();
            cargarLista();
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    public void clean() {
        try {
            dto = new CtasPagosCODTO();
            selected = null;
            editar = false;
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void cargarLista() throws BusinessException, RuleException {
        list = ctasPagosCOBusiness.findAll(new CtasPagosCODTO());
    }

    public void prepareEditar() {
        try {
            if (selected != null) {
                dto = new CtasPagosCODTO();
                BeanUtils.copyProperties(dto, selected);
                editar = true;
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void guardar() {
        try {
            if (!editar) {
                ctasPagosCOBusiness.create(dto);
            } else {
                ctasPagosCOBusiness.modify(dto);
            }

            clean();
            cargarLista();
            setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS);
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void delete() {
        try {
            if (selected != null) {
                ctasPagosCOBusiness.delete(selected);
                clean();
                cargarLista();
                setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public final List<CtasPagosCODTO> getList() {
        return list;
    }

    public final void setList(List<CtasPagosCODTO> list) {
        this.list = list;
    }

    public final CtasPagosCODTO getDto() {
        return dto;
    }

    public final void setDto(CtasPagosCODTO dto) {
        this.dto = dto;
    }

    public final CtasPagosCODTO getSelected() {
        return selected;
    }

    public final void setSelected(CtasPagosCODTO selected) {
        this.selected = selected;
    }

    public boolean isEditar() {
        return editar;
    }

    public void setEditar(boolean editar) {
        this.editar = editar;
    }
}
