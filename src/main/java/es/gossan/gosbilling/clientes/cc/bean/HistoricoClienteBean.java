package es.gossan.gosbilling.clientes.cc.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;

public class HistoricoClienteBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3150540809222719938L;

    private static final Logger logger = Logger.getLogger(HistoricoClienteBean.class);

    private IClienteCCBusiness clienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    private List<SelectItem> historico;
    private Long selectedSec;
    private ClienteCCDTO dto;
    private String fieldNameCalsificacion = "";
    private String fieldNameNDVencimiento = "";
    private List<ClienteAtributoCCDTO> atributosHistoricos;

    @Override
    public void init() {
        List<ClienteCCDTO> list = null;
        dto = processRequest();
        if (dto != null && dto.getId() != null) {
            try {
                historico = new ArrayList<>();
                list = clienteCCBusiness.obtenerHistoricoCliente(dto);
                if (list != null && !list.isEmpty()) {
                    for (ClienteCCDTO item : list) {
                        historico.add(new SelectItem(item.getCodSec(), cli2String(item)));
                    }
                    dto = list.get(0);
                    selectedSec = dto.getCodSec();

                    dto = clienteCCBusiness.findById(dto);
                }
                fieldNameCalsificacion = UtilsMessagesEnum.instance
                        .getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_CLASIFICACION));
                fieldNameNDVencimiento = UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CLIENT_NDVENC));
            } catch (BusinessException e) {
                dto = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException re) {
                dto = null;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
            }
        }
    }

    private String cli2String(ClienteCCDTO dto) {
        String base = "V" + dto.getCodSec() + " - " + dto.getTxtNombre();

        if (!StringUtils.isBlank(dto.getTxtApellido())) {
            base += " " + dto.getTxtApellido();
        }

        if (!StringUtils.isBlank(dto.getTxtLastApellido())) {
            base += " " + dto.getTxtLastApellido();
        }

        base += " - [ " + UtilsEnum.instance.formatearFecha(dto.getFecDesde()) + " - "
                + (dto.getFecHasta() != null ? UtilsEnum.instance.formatearFecha(dto.getFecHasta()) : "...") + " ]";
        if (dto.getFecBaja() != null) {
            base += " - " + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FBAJA) + ": "
                    + UtilsEnum.instance.formatearFecha(dto.getFecBaja());
        }
        return base;
    }

    private ClienteCCDTO processRequest() {
        ClienteCCDTO ele = null;
        String sId = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());

        if (!StringUtils.isBlank(sId)) {
            try {
                ele = new ClienteCCDTO();
                ele.setId(Long.parseLong(sId));
            } catch (Exception ex) {
                logger.warn(ex);
                ele = null;
            }
        }
        return ele;
    }

    public void handleCombo() {
        try {
            dto.setCodSec(selectedSec);
            dto = clienteCCBusiness.findById(dto);
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException re) {
            dto = null;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + dto.getId();
    }

    public void cargarHistoricoAtributo(ActionEvent evt) {
        ClienteAtributoCCDTO atributo = (ClienteAtributoCCDTO) evt.getComponent().getAttributes().get("ele");
        if (atributo != null) {
            try {
                atributo.setCliente(dto);
                atributosHistoricos = clienteAtributoCCBusiness.obtenerHistoricoAtributosCliente(atributo);
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public List<SelectItem> getHistorico() {
        return historico;
    }

    public void setHistorico(List<SelectItem> historico) {
        this.historico = historico;
    }

    public Long getSelectedSec() {
        return selectedSec;
    }

    public void setSelectedSec(Long selectedSec) {
        this.selectedSec = selectedSec;
    }

    public ClienteCCDTO getDto() {
        return dto;
    }

    public void setDto(ClienteCCDTO dto) {
        this.dto = dto;
    }

    public String getFieldNameCalsificacion() {
        return fieldNameCalsificacion;
    }

    public void setFieldNameCalsificacion(String fieldNameCalsificacion) {
        this.fieldNameCalsificacion = fieldNameCalsificacion;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public List<ClienteAtributoCCDTO> getAtributosHistoricos() {
        return atributosHistoricos;
    }

    public void setAtributosHistoricos(List<ClienteAtributoCCDTO> atributosHistoricos) {
        this.atributosHistoricos = atributosHistoricos;
    }

    public String getFieldNameNDVencimiento() {
        return fieldNameNDVencimiento;
    }

    public void setFieldNameNDVencimiento(String fieldNameNDVencimiento) {
        this.fieldNameNDVencimiento = fieldNameNDVencimiento;
    }

}
