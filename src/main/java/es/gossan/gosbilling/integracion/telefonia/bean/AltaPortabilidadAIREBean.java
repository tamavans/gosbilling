package es.gossan.gosbilling.integracion.telefonia.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.codec.binary.Base64;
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
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.AIREPortabilidadFijoDireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.integracion.telefonia.IAireFijoBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.services.dto.telefonia.fijo.AltaLineaFijaAireDTO;
import es.gossan.services.dto.telefonia.fijo.TipoDocumentoEnum;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.ErrorDTO;

public class AltaPortabilidadAIREBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 771041843150221979L;
    private static final Logger logger = Logger.getLogger(AltaPortabilidadAIREBean.class);

    private IAireFijoBusiness aireFijoBusiness;
    private IClienteCCBusiness clienteCCBusiness; // consulta datos del cliente
    private IAbonadosCCBusiness abonadosCCBusiness; // crear el abonado de la portabilidad.
    private IParamGSBusiness paramGSBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness; // buscar documentos
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;

    private List<CodDescDTO> tarifas;
    private List<CodDescDTO> tipoCliente;
    private List<CodDescDTO> tipoPortabilidad;
    private List<CodDescDTO> tipoDocumento;

    private ClienteCCDTO cliente;
    private AltaLineaFijaAireDTO dto;
    private List<GestionDocumentalCCDTO> documentos;
    private GestionDocumentalCCDTO factura;
    private GestionDocumentalCCDTO dni;
    private GestionDocumentalCCDTO otro;

    private String codAbonado = null;

    // variables para la asignacion gestion documental
    private GestionDocumentalCCDTO selectedFactura;
    private GestionDocumentalCCDTO selectedDni;
    private GestionDocumentalCCDTO selectedOtro;

    private boolean showFactura = false;
    private boolean showDNI = false;
    private boolean showOther = false;

    // ends --

    @Override
    public void init() {
        cliente = null;

        String codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        String telef = JSFUtils.instance.getParameter(AttributeEnum.TELEFONO.name().toLowerCase());

        if (!StringUtils.isBlank(codCliente)) {
            try {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(Long.parseLong(codCliente)));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

        if (!StringUtils.isBlank(codAbonado)) {
            try {
                AbonadoAtributoCCDTO atrib = new AbonadoAtributoCCDTO();
                atrib.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_AIRE_TITULAR));
                atrib.setAbonado(new AbonadosCCDTO(Long.parseLong(codAbonado)));
                List<AbonadoAtributoCCDTO> existe;
                existe = abonadoAtributoCCBusiness.find(atrib);
                if (existe != null && !existe.isEmpty()) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_ABONADO)));
                    codAbonado = null;
                    codCliente = null;
                }
            } catch (BusinessException | RuleException e) {
                codCliente = null;
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
        if (cliente != null) {
            dto = new AltaLineaFijaAireDTO();
            DireccionCCDTO direccion = null;
            for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                if (d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                    direccion = d.getDireccion();
                    break;
                }
            }
            if (direccion != null) {
                dto.setCp(direccion.getCodPostal());
                dto.setDireccion(DireccionCCConverter.generarCalle(direccion));
                dto.setPoblacion(direccion.getLocalidad().getName());
                dto.setProvincia(direccion.getLocalidad().getProvinciaGEDTO().getName());
            }

            dto.setDni(cliente.getTxtIndfiscal());
            dto.setTitular(cliente.getName());
            try {
                ParamGSDTO param = paramGSBusiness
                        .obtenerParametro(FinalParamGSEnum.AIRE_FIJO_TIPO_DOC.name() + cliente.getTipoIdentificador().getId());
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    dto.setTipoDocumento(param.getValor());
                else
                    dto.setTipoDocumento(String.valueOf(TipoDocumentoEnum.DNI.getValor()));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                dto.setTipoDocumento(String.valueOf(TipoDocumentoEnum.DNI.getValor()));
            }
            dto.setTarifa(null);
            dto.setTelefono(telef);
            ParamGSDTO param;
            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_FIJO_PBX);
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    dto.setPbx(param.getValor());
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));

            }
        }

        tarifas = aireFijoBusiness.obtenerTarifas();
        tipoCliente = aireFijoBusiness.obtenerTiposClientes();
        tipoPortabilidad = aireFijoBusiness.obtenerTiposPortabilidad();
        tipoDocumento = aireFijoBusiness.obtenerTiposDocumento();
    }

    public String guardar() {
        String outcome = null;

        if (valido()) {

            if (factura != null) {
                dto.setFicheroFactura(Base64.encodeBase64String(gestionDocumentalCCBusiness.getBytesFile(factura)));
                dto.setNombreFicheroFactura(factura.getName());
            }

            if (dni != null) {
                dto.setFicheroDNI(Base64.encodeBase64String(gestionDocumentalCCBusiness.getBytesFile(dni)));
                dto.setNombreFicheroDNI(dni.getName());
            }

            if (otro != null) {
                dto.setOtroFichero(Base64.encodeBase64String(gestionDocumentalCCBusiness.getBytesFile(otro)));
                dto.setNombreOtroFichero(otro.getName());
            }

            try {
                ErrorDTO e = aireFijoBusiness.altaLineaFijoPortabilidad(dto);
                if (e != null && Boolean.TRUE.equals(e.getError())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                } else {

                    AbonadosCCDTO abonado = new AbonadosCCDTO();
                    List<AbonadoAtributoCCDTO> listAtributos = new ArrayList<AbonadoAtributoCCDTO>();
                    AbonadoAtributoCCDTO atrib = new AbonadoAtributoCCDTO();
                    atrib.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_AIRE_TITULAR));
                    atrib.setAbonado(abonado);
                    atrib.setName(dto.getTitular());
                    listAtributos.add(atrib);

                    atrib = new AbonadoAtributoCCDTO();
                    atrib.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_AIRE_DNI));
                    atrib.setName(dto.getDni());
                    atrib.setAbonado(abonado);
                    listAtributos.add(atrib);

                    atrib = new AbonadoAtributoCCDTO();
                    atrib.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_AIRE_DIRECCION));
                    atrib.setName(new AIREPortabilidadFijoDireccionCCConverter().getAsString(null, null, dto));
                    atrib.setAbonado(abonado);
                    listAtributos.add(atrib);

                    if (StringUtils.isBlank(codAbonado)) {
                        abonado.setCliente(cliente);
                        if (cliente.getDirecciones() != null)
                            for (DireccionClienteCCDTO d : cliente.getDirecciones()) {
                                if (d.getDireccion() != null && d.getDireccion().getTipoDireccion() != null
                                        && d.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor())
                                    abonado.setDireccion(d.getDireccion());
                            }
                        abonado.setTxtTerminal(dto.getTelefono());
                        abonado.setCiclo(new CiclosBIDTO());
                        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.AIRE_CICLO_ABONADO);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            try {
                                abonado.getCiclo().setId(Long.parseLong(param.getValor()));
                            } catch (Exception ex1) {
                                abonado.getCiclo().setId(1l);
                            }
                        } else {
                            abonado.getCiclo().setId(1l);
                        }

                        abonado.setAtributos(listAtributos);

                        try {
                            abonadosCCBusiness.create(abonado);
                        } catch (RuleException | BusinessException ex) {
                            logger.error(e.getMessage(), ex);
                        }
                        outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + String.valueOf(abonado.getId());
                    } else {
                        long id = Long.parseLong(codAbonado);

                        for (AbonadoAtributoCCDTO item : listAtributos) {
                            item.getAbonado().setId(id);
                            try {
                                abonadoAtributoCCBusiness.persistir(item);
                            } catch (RuleException | BusinessException ex) {
                                logger.error(e.getMessage(), ex);
                            }
                        }
                        outcome = StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + codAbonado;
                    }
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
            // catch (RuleException e) {
            // logger.debug(e.getMessage(), e);
            // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            // }
        }
        return outcome;
    }

    public boolean valido() {
        boolean ok = true;

        FacesContext fc = FacesContext.getCurrentInstance();

        if (StringUtils.isBlank(dto.getTitular())) {
            // El campo titular es obligatio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TIT)));
            ok = false;
        }
        if (StringUtils.isBlank(dto.getTipoCliente())) {
            // El campo tipo cliente es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TIPCLI)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getTipoDocumento())) {
            // El campo tipo documento es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TIPODOC)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getDni())) {
            // El campo dni es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_DNI)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getTipoPortabilidad())) {
            // El campo tipo portabilidad es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TIPPORT)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getDireccion())) {
            // El campo direccion es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_DIR)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getCp())) {
            // El campo Codigo Postal es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_CP)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getPoblacion())) {
            // El campo poblacion es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_POBL)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getProvincia())) {
            // El campo provincia es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_PROV)));
            ok = false;
        }

        // if (StringUtils.isBlank(dto.getTarifa())) {
        // // El campo tarifa es obligatorio
        // fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TARIFA)));
        // ok = false;
        // }

        if (StringUtils.isBlank(dto.getTelefono())) {
            // El campo telefono es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_TELEF)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getOperadorDonante())) {
            // El campo operador donante es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_OPDON)));
            ok = false;
        }

        if (StringUtils.isBlank(dto.getPbx())) {
            // El campo PBX es obligatorio
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_AIRE_FIJO_CAMPO_OBL_PBX)));
            ok = false;
        }

        return ok;
    }

    public void openFactura(ActionEvent ae) {
        showFactura = true;
        if (documentos == null)
            loadDocumentos(ae);
    }

    public void openDNI(ActionEvent ae) {
        showDNI = true;
        if (documentos == null)
            loadDocumentos(ae);
    }

    public void openOther(ActionEvent ae) {
        showOther = true;
        if (documentos == null)
            loadDocumentos(ae);
    }

    public void closeFactura() {
        showFactura = false;
        if (selectedFactura != null) {
            factura = selectedFactura;
        }
        selectedFactura = null;
    }

    public void closeDNI() {
        showDNI = false;
        if (selectedDni != null) {
            dni = selectedDni;
        }
        selectedDni = null;
    }

    public void closeOther() {
        showOther = false;
        if (selectedOtro != null)
            otro = selectedOtro;
        selectedOtro = null;
    }

    public IAbonadoAtributoCCBusiness getAbonadoAtributoCCBusiness() {
        return abonadoAtributoCCBusiness;
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void deleteFactura() {
        factura = null;
        selectedFactura = null;
    }

    public void deleteDNI() {
        dni = null;
        selectedDni = null;
    }

    public void deleteOther() {
        otro = null;
        selectedOtro = null;
    }

    public void loadDocumentos(ActionEvent ae) {
        try {
            documentos = gestionDocumentalCCBusiness.find(new GestionDocumentalCCDTO().setCodClienteObject(cliente.getId()));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + cliente.getId();
    }

    public IAireFijoBusiness getAireFijoBusiness() {
        return aireFijoBusiness;
    }

    public void setAireFijoBusiness(IAireFijoBusiness aireFijoBusiness) {
        this.aireFijoBusiness = aireFijoBusiness;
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

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    public void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    public List<CodDescDTO> getTarifas() {
        return tarifas;
    }

    public void setTarifas(List<CodDescDTO> tarifas) {
        this.tarifas = tarifas;
    }

    public List<CodDescDTO> getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(List<CodDescDTO> tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public List<CodDescDTO> getTipoPortabilidad() {
        return tipoPortabilidad;
    }

    public void setTipoPortabilidad(List<CodDescDTO> tipoPortabilidad) {
        this.tipoPortabilidad = tipoPortabilidad;
    }

    public List<CodDescDTO> getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(List<CodDescDTO> tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public ClienteCCDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    public AltaLineaFijaAireDTO getDto() {
        return dto;
    }

    public void setDto(AltaLineaFijaAireDTO dto) {
        this.dto = dto;
    }

    public List<GestionDocumentalCCDTO> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<GestionDocumentalCCDTO> documentos) {
        this.documentos = documentos;
    }

    public GestionDocumentalCCDTO getFactura() {
        return factura;
    }

    public void setFactura(GestionDocumentalCCDTO factura) {
        this.factura = factura;
    }

    public GestionDocumentalCCDTO getDni() {
        return dni;
    }

    public void setDni(GestionDocumentalCCDTO dni) {
        this.dni = dni;
    }

    public GestionDocumentalCCDTO getOtro() {
        return otro;
    }

    public void setOtro(GestionDocumentalCCDTO otro) {
        this.otro = otro;
    }

    public GestionDocumentalCCDTO getSelectedFactura() {
        return selectedFactura;
    }

    public void setSelectedFactura(GestionDocumentalCCDTO selectedFactura) {
        this.selectedFactura = selectedFactura;
    }

    public GestionDocumentalCCDTO getSelectedDni() {
        return selectedDni;
    }

    public void setSelectedDni(GestionDocumentalCCDTO selectedDni) {
        this.selectedDni = selectedDni;
    }

    public GestionDocumentalCCDTO getSelectedOtro() {
        return selectedOtro;
    }

    public void setSelectedOtro(GestionDocumentalCCDTO selectedOtro) {
        this.selectedOtro = selectedOtro;
    }

    public boolean isShowFactura() {
        return showFactura;
    }

    public void setShowFactura(boolean showFactura) {
        this.showFactura = showFactura;
    }

    public boolean isShowDNI() {
        return showDNI;
    }

    public void setShowDNI(boolean showDNI) {
        this.showDNI = showDNI;
    }

    public boolean isShowOther() {
        return showOther;
    }

    public void setShowOther(boolean showOther) {
        this.showOther = showOther;
    }

}
