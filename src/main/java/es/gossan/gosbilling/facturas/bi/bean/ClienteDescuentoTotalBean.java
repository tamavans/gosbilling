package es.gossan.gosbilling.facturas.bi.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IClienteDescuentoTotalBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClienteDescuentoTotalBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.TipoClienteDescuentoTotalEnum;

public class ClienteDescuentoTotalBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -6059504676305088498L;

    private static final Logger logger = Logger.getLogger(ClienteDescuentoTotalBean.class);

    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;
    private IClienteDescuentoTotalBIBusiness clienteDescuentoTotalBIBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;

    private BuscarConceptos buscarConceptos;
    private ClienteDescuentoTotalBIDTO dto = null;
    private ClienteDescuentoTotalBIDTO selected = null;
    private List<ClienteDescuentoTotalBIDTO> list = null;
    private ClienteCCDTO cliente = null;
    private AbonadosCCDTO abonado = null;

    @Override
    public void init() {
        try {
            dto = null;

            String param = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

            if (!StringUtils.isBlank(param)) {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(param)));
            }

            param = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());

            if (!StringUtils.isBlank(param)) {
                abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(Long.parseLong(param)));
            }

            if (cliente != null) {
                clienteCheckDomainBusiness.comprobarDominio(cliente);

                buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
                buscarConceptos.setBloquearConceptoCobro(true);

                dto = createClienteDescuentoTotatDefecto();

                list = clienteDescuentoTotalBIBusiness.find(dto);
            }
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        }
    }

    private ClienteDescuentoTotalBIDTO createClienteDescuentoTotatDefecto() {
        ClienteDescuentoTotalBIDTO clienteDescuentoTotal = new ClienteDescuentoTotalBIDTO();
        clienteDescuentoTotal.setCodCliente(cliente.getId());
        clienteDescuentoTotal.setIndTipo(TipoClienteDescuentoTotalEnum.PORCENTAJE.getValue());

        if (abonado != null)
            clienteDescuentoTotal.setCodAbonado(abonado.getId());

        return clienteDescuentoTotal;
    }

    public void abrirBuscadorConceptos(ActionEvent event) {

        this.buscarConceptos.abrir(new CallBackAction() {
            @Override
            public void action() {
                ConceptosBIDTO concepto = ClienteDescuentoTotalBean.this.buscarConceptos.getSelected();
                if (ClienteDescuentoTotalBean.this.dto != null) {
                    ClienteDescuentoTotalBean.this.dto.setCodConcepto(concepto.getId());
                    ClienteDescuentoTotalBean.this.dto.setTxtConcepto(concepto.getName());
                    ClienteDescuentoTotalBean.this.dto.setTxtConceptoOrig(concepto.getName());
                }
            }
        });
    }

    public void prepareDelete(ActionEvent event) {
        if (event != null) {
            selected = (ClienteDescuentoTotalBIDTO) event.getComponent().getAttributes().get("ele");
        }
    }

    public void prepareModify(ActionEvent event) {
        if (event != null) {
            dto = (ClienteDescuentoTotalBIDTO) event.getComponent().getAttributes().get("ele");
            if (dto != null && StringUtils.isBlank(dto.getTxtConcepto())) {
                dto.setTxtConcepto(dto.getTxtConceptoOrig());
            }
        }
    }

    public void cancelar() {
        dto = createClienteDescuentoTotatDefecto();
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public boolean validar() {
        boolean valido = true;
        FacesContext fc = FacesContext.getCurrentInstance();
        if (dto.getCodConcepto() == null) {
            valido = false;
            // el codigo de concpeto es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DESCUENTOS_TOTALES_CLIENTE_CONCEPTO)));
        }

        if (dto.getIndTipo() == null) {
            valido = false;
            // es obligatorio seleccionar un tipo
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DESCUENTOS_TOTALES_CLIENTE_TIPO)));
        }

        if (dto.getNumCantidad() == null || dto.getNumCantidad() <= 0) {
            valido = false;
            // es obligatorio indicar una cantidad y que sea mayor que 0
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DESCUENTOS_TOTALES_CLIENTE_CANTIDAD)));
        }

        if (dto.getFecDesde() == null) {
            valido = false;
            // el campo fecha desde es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DESCUENTOS_TOTALES_CLIENTE_FDESDE)));
        } else {
            if (dto.getFecHasta() != null && dto.getFecHasta().before(dto.getFecDesde())) {
                valido = false;
                // el campo fecha hasta no puede ser anterior a la fecha desde
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DESCUENTOS_TOTALES_CLIENTE_FDESDEHASTA)));
            }
        }
        return valido;
    }

    public void guardar(ActionEvent ev) {
        try {
            if (validar()) {
                if (dto.getId() == null) {
                    clienteDescuentoTotalBIBusiness.create(dto);
                } else {
                    clienteDescuentoTotalBIBusiness.modify(dto);
                }

                dto = createClienteDescuentoTotatDefecto();

                list = clienteDescuentoTotalBIBusiness.find(dto);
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

    public void eliminarDescuento(ActionEvent ev) {
        try {
            clienteDescuentoTotalBIBusiness.delete(selected);

            dto = createClienteDescuentoTotatDefecto();

            list = clienteDescuentoTotalBIBusiness.find(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String redireccionEditarCliente() {
        String view = null;
        if (cliente != null && cliente.getId() != null && cliente.getCodSec() != null) {
            view = StaticRed.EDITAR_CLIENTE + "?faces-redirect=true&amp;id=" + cliente.getId() + "&amp;codSec=" + cliente.getCodSec();
        }
        return view;
    }

    public String redireccionEditarAbonado() {
        String view = null;
        if (abonado != null && abonado.getId() != null) {
            view = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + abonado.getId();
        }
        return view;
    }

    public ClienteDescuentoTotalBIDTO getDto() {
        return dto;
    }

    public void setDto(ClienteDescuentoTotalBIDTO dto) {
        this.dto = dto;
    }

    public List<ClienteDescuentoTotalBIDTO> getList() {
        return list;
    }

    public void setList(List<ClienteDescuentoTotalBIDTO> list) {
        this.list = list;
    }

    public IClienteDescuentoTotalBIBusiness getClienteDescuentoTotalBIBusiness() {
        return clienteDescuentoTotalBIBusiness;
    }

    public void setClienteDescuentoTotalBIBusiness(IClienteDescuentoTotalBIBusiness clienteDescuentoTotalBIBusiness) {
        this.clienteDescuentoTotalBIBusiness = clienteDescuentoTotalBIBusiness;
    }

    public BuscarConceptos getBuscarConceptos() {
        return buscarConceptos;
    }

    public void setBuscarConceptos(BuscarConceptos buscarConceptos) {
        this.buscarConceptos = buscarConceptos;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }
}
