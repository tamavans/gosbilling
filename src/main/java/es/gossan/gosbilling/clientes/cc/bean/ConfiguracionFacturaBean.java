package es.gossan.gosbilling.clientes.cc.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.clientes.cc.business.IClienteCheckDomainBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteFacturasCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteFacturasCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class ConfiguracionFacturaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5417240072967836774L;

    private static final Logger logger = Logger.getLogger(ConfiguracionFacturaBean.class);

    private IClienteFacturasCCBusiness clienteFacturasCCBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private INumSerieBIBusiness numSerieBIBusiness;
    private IClienteCheckDomainBusiness clienteCheckDomainBusiness;

    private List<NumSerieBIDTO> series = null;
    private List<NumSerieBIDTO> allSeries = null;
    private List<ClienteFacturasCCDTO> list;
    private List<FormaPagoCODTO> formasPago;
    private ClienteFacturasCCDTO dto;
    private ClienteFacturasCCDTO selected;
    private ClienteCCDTO cliente = null;

    @Override
    public void init() {
        String id = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        cliente = null;
        if (!StringUtils.isBlank(id)) {
            try {
                cliente = new ClienteCCDTO(Long.parseLong(id));
            } catch (Exception ex) {
            }
        }

        if (cliente != null && cliente.getId() != null) {
            try {
                inicializar();

                clienteCheckDomainBusiness.comprobarDominio(cliente);
                list = clienteFacturasCCBusiness.find(dto);
                formasPago = formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1));
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private void cargarSeries() throws BusinessException, RuleException {
        if (allSeries == null)
            allSeries = numSerieBIBusiness.findAll(null);

        series = new ArrayList<>();

        if (dto.getNumSerie() == null) {
            dto.setNumSerie(new NumSerieBIDTO());
        }

        for (NumSerieBIDTO item : allSeries) {
            if (item.getIndVisible() != null && item.getIndVisible().intValue() == Constantes.ACTIVE
                    || dto.getNumSerie().getId() != null && item.getId().equals(dto.getNumSerie().getId())) {
                if (dto.getNumSerie().getId() != null && item.getId().equals(dto.getNumSerie().getId())) {
                    dto.getNumSerie().setName(item.getName());
                }
                series.add(item);
            }
        }

        if (series.size() == 1) {
            dto.setNumSerie(series.get(0));
        }
    }

    private void inicializar() throws BusinessException, RuleException {
        dto = new ClienteFacturasCCDTO();
        dto.setCliente(cliente);
        dto.setFormapago(new FormaPagoCODTO());
        cargarSeries();
        selected = null;
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            try {
                List<String> abonados = clienteFacturasCCBusiness.validarDelete(selected);
                if (abonados == null || abonados.isEmpty()) {
                    clienteFacturasCCBusiness.delete(selected);
                    dto = null;
                    list.remove(selected);
                    inicializar();
                } else {
                    StringBuilder sbuild = new StringBuilder();
                    for (String ab : abonados) {
                        sbuild.append(ab).append(", ");
                    }

                    // No se pude eliminar, los abonados: lo están usando.
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_DEL_ENUSO,
                                            StringUtils.substringBeforeLast(sbuild.toString(), ",") + ";")));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void prepareUpdate(ActionEvent evt) {
        try {
            if (selected != null) {
                if (selected.getContador() != null && selected.getContador().intValue() == 1) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_EDIT_GENERICO)));
                } else {
                    dto = UtilsEnum.instance.clone(selected);
                    cargarSeries();
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            list = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void limpiar(ActionEvent event) {
        try {
            if (event != null) {
                FormReset.instance.cleanFields(event);
            }
            inicializar();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            list = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String volver() {
        if (cliente != null && cliente.getId() != null) {
            return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + cliente.getId();
        } else {
            return null;
        }
    }

    public void guardar(ActionEvent evt) {
        if (dto != null && valid()) {
            try {
                if (dto.getContador() == null) {
                    // alta;
                    clienteFacturasCCBusiness.create(dto);
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    list.add(dto);
                } else {
                    clienteFacturasCCBusiness.modify(dto);
                    selected.setFormapago(dto.getFormapago());
                    selected.setTxtNumformatopago(dto.getTxtNumformatopago());
                    selected.setName(dto.getName());
                }

                list = clienteFacturasCCBusiness.find(new ClienteFacturasCCDTO(cliente.getId(), null, null));

                inicializar();
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                list = null;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                list = null;
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private boolean valid() {
        boolean valid = true;

        if (StringUtils.isBlank(dto.getName())) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_NOMBRE)));
        }

        if (dto.getFormapago().getId() == null) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_FORMA_PAGO)));
        } else {
            if (formasPago != null && !formasPago.isEmpty()) {
                for (FormaPagoCODTO item : formasPago) {
                    if (item.getId().equals(dto.getFormapago().getId())) {
                        dto.getFormapago().setCodN19(item.getCodN19());
                        dto.getFormapago().setName(item.getName());
                        break;
                    }
                }
            }
        }

        // if (StringUtils.isBlank(dto.getTxtNumformatopago())) {
        // valid = false;
        // FacesContext.getCurrentInstance().addMessage(null,
        // new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONFIGURACION_FACTURAS_CCC)));
        // } else {
        if (this.getDto().getFormapago() != null && this.getDto().getFormapago().getCodN19() != null
                && this.getDto().getFormapago().getCodN19() > 0) {
            if (!StringUtils.isBlank(this.getDto().getTxtNumformatopago())) {
                String ccc = StringUtils.upperCase(StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", ""));

                if (!StringUtils.isBlank(ccc) && ccc.length() == 20 && ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                    ccc = ValidateCCCIBAN.instance.getIBAN(ccc);
                }

                // ValidateCCCIBAN.instance.getIBAN(StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", ""))
                if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                    valid = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
                } else {
                    this.getDto().setTxtNumformatopago(ccc);
                }

            } else {
                valid = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO)));
            }
            // }
        }

        return valid;
    }

    /**
     * @return the clienteFacturasCCBusiness
     */
    public IClienteFacturasCCBusiness getClienteFacturasCCBusiness() {
        return clienteFacturasCCBusiness;
    }

    /**
     * @param clienteFacturasCCBusiness
     *            the clienteFacturasCCBusiness to set
     */
    public void setClienteFacturasCCBusiness(IClienteFacturasCCBusiness clienteFacturasCCBusiness) {
        this.clienteFacturasCCBusiness = clienteFacturasCCBusiness;
    }

    /**
     * @return the list
     */
    public List<ClienteFacturasCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<ClienteFacturasCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public ClienteFacturasCCDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(ClienteFacturasCCDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the formaPagoCOBusiness
     */
    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the formasPago
     */
    public List<FormaPagoCODTO> getFormasPago() {
        return formasPago;
    }

    /**
     * @param formasPago
     *            the formasPago to set
     */
    public void setFormasPago(List<FormaPagoCODTO> formasPago) {
        this.formasPago = formasPago;
    }

    /**
     * @return the selected
     */
    public ClienteFacturasCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(ClienteFacturasCCDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public INumSerieBIBusiness getNumSerieBIBusiness() {
        return numSerieBIBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public List<NumSerieBIDTO> getSeries() {
        return series;
    }

    public void setSeries(List<NumSerieBIDTO> series) {
        this.series = series;
    }

    public void setClienteCheckDomainBusiness(IClienteCheckDomainBusiness clienteCheckDomainBusiness) {
        this.clienteCheckDomainBusiness = clienteCheckDomainBusiness;
    }

}
