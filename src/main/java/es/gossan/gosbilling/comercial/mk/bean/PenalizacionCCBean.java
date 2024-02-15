package es.gossan.gosbilling.comercial.mk.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.IPenalizacionCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.PenalizacionCCDTO;
import es.gossan.gosbilling.facturas.bi.bean.BuscarConceptos;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class PenalizacionCCBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1704873438785151543L;

    private static final Logger logger = Logger.getLogger(PenalizacionCCBean.class);

    private IPenalizacionCCBusiness penalizacionCCBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;

    private BuscarConceptos buscarConceptos;

    private ConceptosBIDTO concepto;
    private PenalizacionCCDTO dto;
    private List<PenalizacionCCDTO> list;

    @Override
    public void init() {

        try {
            dto = new PenalizacionCCDTO();
            String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
            if (!StringUtils.isBlank(id)) {
                try {
                    dto.setId(Long.parseLong(id));
                    dto = penalizacionCCBusiness.findById(dto);
                    concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(dto.getCodConcepto()));
                } catch (Exception ex) {
                    logger.debug(ex.getMessage(), ex);
                }
            }

            list = penalizacionCCBusiness.findAll(null);

            this.buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
            this.buscarConceptos.setBloquearConceptoCobro(true);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrirBuscadorConceptos(ActionEvent evt) {
        this.buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
        this.buscarConceptos.abrir(new CallBackAction() {
            @Override
            public void action() {
                PenalizacionCCBean.this.asignarConcepto();
            }
        });
    }

    private void asignarConcepto() {
        concepto = this.buscarConceptos.getSelected();
    }

    public String guardar() {
        String outcome = null;
        if (valido()) {
            try {
                dto.setCodConcepto(concepto.getId());
                dto.setIndVisible(1);
                if (dto.getId() != null && dto.getId().longValue() > 0) {
                    penalizacionCCBusiness.modify(dto);
                } else {
                    penalizacionCCBusiness.create(dto);
                }
                outcome = StaticRed.BUSCAR_PENALIZACION + StaticRed.JSF_STATIC_REDIRECT;
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
        return outcome;
    }

    public String cancelar() {
        return StaticRed.BUSCAR_PENALIZACION + StaticRed.JSF_STATIC_REDIRECT;
    }

    private boolean valido() {
        boolean valido = true;

        if (dto.getNumImporte() == null || dto.getNumImporte().longValue() <= 0) {
            // es obligatorio indicar el importe
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_IMPORTE)));
            valido = false;
        }
        if (dto.getNumDuracion() == null || dto.getNumDuracion().longValue() <= 0) {
            // es obligatorio indicar la duración
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION)));
            valido = false;
        }
        if (dto.getIndTipo() == null) {
            // es obligatorio indicar el tipo de de duración.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_DURACION_TIPO)));
            valido = false;
        }
        if (concepto == null || concepto.getId() == null) {
            // el concepto es obligatorio.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PENALIZACION_VALID_CONCEPTO)));
            valido = false;
        }

        return valido;
    }

    public IConceptosBIBusiness getConceptosBIBusiness() {
        return conceptosBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public BuscarConceptos getBuscarConceptos() {
        return buscarConceptos;
    }

    public void setBuscarConceptos(BuscarConceptos buscarConceptos) {
        this.buscarConceptos = buscarConceptos;
    }

    public IPenalizacionCCBusiness getPenalizacionCCBusiness() {
        return penalizacionCCBusiness;
    }

    public void setPenalizacionCCBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        this.penalizacionCCBusiness = penalizacionCCBusiness;
    }

    public PenalizacionCCDTO getDto() {
        return dto;
    }

    public void setDto(PenalizacionCCDTO dto) {
        this.dto = dto;
    }

    public List<PenalizacionCCDTO> getList() {
        return list;
    }

    public void setList(List<PenalizacionCCDTO> list) {
        this.list = list;
    }

    public ConceptosBIDTO getConcepto() {
        return concepto;
    }

    public void setConcepto(ConceptosBIDTO concepto) {
        this.concepto = concepto;
    }

}
