package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteCategoriaClienteMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteCategoriaClienteMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class PaqueteCategoriaClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -467090215113516185L;

    private static final Logger logger = Logger.getLogger(PaqueteCategoriaClienteBean.class);

    private ICATClienteBusiness catClienteBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteCategoriaClienteMKBusiness paqueteCategoriaClienteMKBusiness;

    private List<PaqueteCategoriaClienteMKDTO> list;
    private List<PaquetesMKDTO> paquetes;
    private List<CATClienteDTO> catClientes;
    private PaqueteCategoriaClienteMKDTO dto = null;
    private PaqueteCategoriaClienteMKDTO selected = null;

    @Override
    public void init() {
        try {
            catClientes = catClienteBusiness.findAll(null);
            paquetes = paquetesMKBusiness.findAll(null);
            list = paqueteCategoriaClienteMKBusiness.findAll(null);

            reset();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void reset() {
        dto = new PaqueteCategoriaClienteMKDTO();
        dto.setPaquete(new PaquetesMKDTO());
        dto.setCatCliente(new CATClienteDTO());
        selected = null;
    }

    public void guardar() {
        try {
            if (list != null && !list.isEmpty()) {
                for (PaqueteCategoriaClienteMKDTO p : list) {
                    if (UtilsEnum.instance.equalsBASICDTO(p.getPaquete(), dto.getPaquete())
                            && UtilsEnum.instance.equalsBASICDTO(p.getCatCliente(), dto.getCatCliente()))
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_PAQUETE_CAT_CLIENTE_VAL_EXISTS));
                }
            }

            if (selected != null)
                paqueteCategoriaClienteMKBusiness.delete(selected);
            paqueteCategoriaClienteMKBusiness.create(dto);

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
            list = paqueteCategoriaClienteMKBusiness.findAll(null);
            reset();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void prepareUpdate() {
        dto = new PaqueteCategoriaClienteMKDTO();
        dto.setPaquete(new PaquetesMKDTO());
        dto.setCatCliente(new CATClienteDTO());
        dto.getCatCliente().setId(selected.getCatCliente().getId());
        dto.getPaquete().setId(selected.getPaquete().getId());
    }

    public void eliminar() {
        try {
            if (selected != null) {
                paqueteCategoriaClienteMKBusiness.delete(selected);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                list = paqueteCategoriaClienteMKBusiness.findAll(null);
                selected = null;
                reset();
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

    public ICATClienteBusiness getCatClienteBusiness() {
        return catClienteBusiness;
    }

    public void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public IPaqueteCategoriaClienteMKBusiness getPaqueteCategoriaClienteMKBusiness() {
        return paqueteCategoriaClienteMKBusiness;
    }

    public void setPaqueteCategoriaClienteMKBusiness(IPaqueteCategoriaClienteMKBusiness paqueteCategoriaClienteMKBusiness) {
        this.paqueteCategoriaClienteMKBusiness = paqueteCategoriaClienteMKBusiness;
    }

    public List<PaqueteCategoriaClienteMKDTO> getList() {
        return list;
    }

    public void setList(List<PaqueteCategoriaClienteMKDTO> list) {
        this.list = list;
    }

    public List<PaquetesMKDTO> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<PaquetesMKDTO> paquetes) {
        this.paquetes = paquetes;
    }

    public List<CATClienteDTO> getCatClientes() {
        return catClientes;
    }

    public void setCatClientes(List<CATClienteDTO> catClientes) {
        this.catClientes = catClientes;
    }

    public PaqueteCategoriaClienteMKDTO getDto() {
        return dto;
    }

    public void setDto(PaqueteCategoriaClienteMKDTO dto) {
        this.dto = dto;
    }

    public PaqueteCategoriaClienteMKDTO getSelected() {
        return selected;
    }

    public void setSelected(PaqueteCategoriaClienteMKDTO selected) {
        this.selected = selected;
    }

}
