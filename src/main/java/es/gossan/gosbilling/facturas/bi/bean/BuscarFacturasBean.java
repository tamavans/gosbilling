package es.gossan.gosbilling.facturas.bi.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.mail.business.ConfigMailDTO;
import es.gossan.core.mail.business.IConfigMailBusiness;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.process.bean.ProcesoImpresionFactura;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;

public class BuscarFacturasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1589191336405867223L;

    private static final Logger logger = Logger.getLogger(BuscarFacturasBean.class);

    // negocio
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;

    private IReportingBusiness reportingBusiness;
    private IConfigMailBusiness configMailBusiness;
    private IClienteCCBusiness clienteCCBusiness;

    // dto
    private List<FacturaBIDTO> list;
    private FacturaBIDTO filtro;
    private FacturaBIDTO selected;
    private List<SelectItem> periodos;
    private List<SelectItem> formaPago;
    private String outcome;
    private int size;
    private String urlFile;

    private String email;
    private String serviciosExternos;
    private boolean simulado;

    private boolean imprFacturae = false;

    private StreamedContent recibo;

    @Override
    public void init() {
        simulado = false;
        filtro = new FacturaBIDTO();
        try {

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FACTURAE_TIPO_PERSONA);
            imprFacturae = param != null && !StringUtils.isBlank(param.getValor());
            param = null;

            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setIndMostrar(1);
            filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
            List<PeriodosBIDTO> elist = periodosBIBusiness.find(filtro);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            periodos = new ArrayList<SelectItem>();
            if (elist != null && !elist.isEmpty()) {
                for (PeriodosBIDTO item : elist) {
                    periodos.add(new SelectItem(item.getId(),
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                    String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()), sdf.format(item.getFecHasta()))));
                }
            }
            formaPago = UtilsEnum.instance.parser2SelectItem(formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1)));
            urlFile = "";

            initURLExterno();
        } catch (RuleException re) {
            logger.debug(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }
    }

    private void initURLExterno() throws BusinessException {
        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
        if (param != null) {
            serviciosExternos = param.getValor();
            if (StringUtils.isBlank(serviciosExternos)) {
                serviciosExternos = "https://localhost:8083/gossresources/FacadeServlet?GetConn=jdbc.1";
            }
        }
    }

    public void buscar(ActionEvent evt) {
        size = 0;
        boolean filtroCorrecto = false;
        if (filtro.getImporteMin() != null && filtro.getImporteMax() != null
                && filtro.getImporteMin().doubleValue() > filtro.getImporteMax().doubleValue()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_FACTURA_VALIDAR_IMPORTE)));
        } else {
            if (filtro.getFecEmisionDesde() != null && filtro.getFecEmisionHasta() != null
                    && UtilsEnum.instance.compararFechas(filtro.getFecEmisionDesde(), filtro.getFecEmisionHasta()) > 0) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_FACTURA_VALIDAR_FEC_EMISION)));
            } else {
                if (filtro.getFecVencimientoDesde() != null && filtro.getFecVencimientoHasta() != null
                        && UtilsEnum.instance.compararFechas(filtro.getFecVencimientoDesde(), filtro.getFecVencimientoHasta()) > 0) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_FACTURA_VALIDAR_FEC_VENC)));
                } else {
                    filtroCorrecto = true;
                }
            }
        }

        if (filtroCorrecto) {
            try {
                if (!StringUtils.isBlank(filtro.getNumFactura())) {
                    filtro.setNumFactura("%" + filtro.getNumFactura() + "%");
                }
                if (!StringUtils.isBlank(filtro.getTxtNombre())) {
                    filtro.setTxtNombre("%" + filtro.getTxtNombre() + "%");
                } else {
                    filtro.setTxtNombre(null);
                }
                if (!StringUtils.isBlank(filtro.getTxtApellido())) {
                    filtro.setTxtApellido("%" + filtro.getTxtApellido() + "%");
                } else {
                    filtro.setTxtApellido(null);
                }
                if (!StringUtils.isBlank(filtro.getTxtLastApellido())) {
                    filtro.setTxtLastApellido("%" + filtro.getTxtLastApellido() + "%");
                } else {
                    filtro.setTxtLastApellido(null);
                }
                if (Boolean.TRUE.equals(filtro.getSimulacion())) {
                    simulado = true;
                    list = facturaSimulacionBIBusiness.findLikeFactura(filtro);
                } else {
                    simulado = false;
                    list = facturaBIBusiness.findSearch(filtro);
                }
                if (list != null && !list.isEmpty()) {
                    size = list.size();
                } else {
                    size = 0;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
                }
            } catch (BusinessException be) {
                list = null;
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
        }
    }

    public void mostrarFactura(ActionEvent evt) {
        outcome = null;
        urlFile = StaticRed.DESCARGA_FACTURAS + ".xhtml?" + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getId();
    }

    public void enviarPorMail(ActionEvent evt) {
        outcome = null;
        if (!StringUtils.isBlank(email)) {
            if (simulado) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
            } else {
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, false);

                if (selected != null) {
                    try {
                        ConfigMailDTO configMail = configMailBusiness
                                .ofCliente(clienteCCBusiness.findById(new ClienteCCDTO(selected.getCodCliente())));

                        if (configMail == null) {
                            configMail = configMailBusiness.ofGsParam();
                        }

                        if (configMail != null) {
                            if (!configMail.getConfig().containsKey(Constantes.Mail.Config.TEMPLATE)) {
                                ParamGSDTO paramMail = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_INDIVIDUAL_FACTURA);
                                if (paramMail != null && !StringUtils.isBlank(paramMail.getValor())) {
                                    configMail.getConfig().put(Constantes.Mail.Config.TEMPLATE, paramMail.getValor());
                                }
                            }

                            selected.setMail(email);

                            ProcesoImpresionFactura proceso = new ProcesoImpresionFactura(configMail.getConfig(), configMail.getProperties(), "", "",
                                    serviciosExternos, new HashMap<>(), Arrays.asList(selected), false);

                            proceso.start();

                            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_BUSCADOR_FACTURAS_ENVIO, email)));
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_MAIL_NOT_CONFIG, email)));
                        }
                    } catch (BusinessException | RuleException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_BUSCADOR_FACTURAS_ERROR_ENVIO)));
                    }
                }
            }
        }

    }

    public void generarFacturaAbono(ActionEvent evt) {
        if (selected != null && !simulado) {

            boolean valido = true;
            // Comprobamos que el cliente no esté bloqueado
            try {
                if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(selected.getCodCliente())) >= 1
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEADO_FACTURA_AVISO,
                                            selected.getNumFactura(), String.valueOf(selected.getCodCliente()))));
                }

            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
            if (valido) {
                switch (TipoDocumentoEnum.inverse(selected.getTipDocum().longValue())) {
                    case INSTANTANEA:
                    case CICLICA:
                        valido = true;
                        break;
                    default:
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_ERROR_TIP_DOCUM)));
                }
                if (valido) {
                    outcome = StaticRed.FACTURA_ABONO + "?faces-redirect=true&amp;" + AttributeEnum.NUM_FACT.name().toLowerCase() + "="
                            + selected.getId() + "&amp;" + AttributeEnum.TIPO_FACTURA.name().toLowerCase() + "=" + TipoFacturaEnum.REAL.getValue()
                            + "&amp;" + AttributeEnum.BACK_SEARCH.name().toLowerCase() + "=1";
                } else {
                    outcome = null;
                }
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_GEN_NO_VALIDO)));
            outcome = null;
        }
    }

    public void pasoACobros(ActionEvent evt) {
        if (selected != null) {
            if (selected.getTipDocum() != null && selected.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                if (selected.getIndPacobros() == null || selected.getIndPacobros().intValue() == 0) {
                    try {

                        // Comprobamos que el cliente no esté bloqueado
                        boolean valido = true;
                        if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(selected.getCodCliente())) >= 1
                                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)) {
                            valido = false;
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEADO_FACTURA_AVISO,
                                                    selected.getNumFactura(), String.valueOf(selected.getCodCliente()))));
                        }

                        if (valido) {
                            facturaBIBusiness.pasoACobros(selected);
                            selected.setIndPacobros(1);
                            // Message: la operación se ha realizado con éxito.
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_OPERATION)));
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                } else {
                    // Message: La factura selecte.numFact ya esta en cobro.
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURAS_CLIENTE_PASO_COBROS_EN_COBRO,
                                            StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
                }

            } else {
                // Message: Desde esta pantalla Solo puede pasar a cobros las facturas proforma
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURAS_CLIENTE_PASO_COBROS_NO_PROFORMA,
                                        StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
            }
        }
    }

    public void desaplicar(ActionEvent evt) {
        if (simulado) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
        } else {
            if (selected != null) {
                if (selected.getIndCancelada().longValue() < 0) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSCAR_FACTURA_VALIDAR_DESAPLICAR)));
                } else {
                    try {
                        // Negocio collections.desaplicar.
                        CollectionsCODTO dto = new CollectionsCODTO();
                        // if (selected.getIndDeuda() > 0) {
                        // dto.setCodIntroCartera(selected.getIndDeuda());
                        // } else {
                        dto.setCodIntroCartera(selected.getIndCancelada());
                        // }
                        dto.setCodCausa(null);
                        dto.setNomFichero(null);
                        collectionCOBusiness.bfnDesAplicarPago(dto);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_DESAPLICAR)));
                        buscar(null);
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                }
            }
        }
    }

    public void modificar(ActionEvent evt) {
        if (selected != null && !simulado) {
            boolean valido = false;

            if (selected.getTipDocum().longValue() == TipoDocumentoEnum.CICLICA.getId()) {
                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_CICLICA)) {
                    valido = true;
                } else {
                    // No tiene permisos para modificar esta factura
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                    // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                }
            } else {
                if (selected.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_OTRAS_LINEAS)) {
                        valido = true;
                    } else {
                        // No tiene permisos para modificar esta factura
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                        // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                    }
                } else {
                    if (selected.getTipDocum().longValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
                        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_INMEDIATA)) {
                            valido = true;
                        } else {
                            // No tiene permisos para modificar esta factura
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                            // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                        }
                    } else {
                        if (selected.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_ABONO)) {
                                valido = true;
                            } else {
                                // No tiene permisos para modificar esta factura
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                                // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                            }
                        } else {
                            // No puede modificar esta factura
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_ERROR)));
                        }
                    }
                }
            }

            // Comprobamos que el cliente no esté bloqueado
            try {
                if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(selected.getCodCliente())) >= 1
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEADO_FACTURA_AVISO,
                                            selected.getNumFactura(), String.valueOf(selected.getCodCliente()))));
                }
            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            }
            if (valido) {
                outcome = StaticRed.FACTURAS_INMEDIATA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.NUM_FACT.name().toLowerCase() + "="
                        + selected.getId() + "&amp;" + AttributeEnum.BACK_SEARCH.name().toLowerCase() + "=1";
            } else {
                outcome = null;
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ERROR_OPERACION_SIMULACION)));
            outcome = null;
        }
    }

    public void eliminar(ActionEvent evt) {
        if (selected != null) {
            try {
                boolean valido = true;

                if (!simulado) {
                    // Comprobamos que el cliente no esté bloqueado
                    try {
                        if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(selected.getCodCliente())) >= 1
                                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)) {
                            valido = false;
                            FacesContext.getCurrentInstance().addMessage(null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_BLOQUEADO_FACTURA_AVISO,
                                                    selected.getNumFactura(), String.valueOf(selected.getCodCliente()))));
                        }
                    } catch (BusinessException be) {
                        logger.error(be.getMessage(), be);
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getError(be.getMessage())));
                    }
                    if (valido) {
                        FacturaBIDTO f = new FacturaBIDTO(selected.getId());
                        f.setCodCliente(selected.getCodCliente());
                        f.setTipDocum(selected.getTipDocum());
                        f.setIndPacontable(selected.getIndPacontable());
                        facturaBIBusiness.delete(f);
                        f = null;
                    }
                } else {
                    // Se trata de una simulacion
                    facturaSimulacionBIBusiness.delete(new FacturaSimulacionBIDTO(selected.getId()));
                }
                if (valido) {
                    borradologico();
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_INFO_DELETE,
                                            StringUtils.isBlank(selected.getNumFactura()) ? "" : selected.getNumFactura())));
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

        outcome = null;
    }

    private void borradologico() {
        FacturaBIDTO ele = null;
        for (FacturaBIDTO item : list) {
            if (item.getId().longValue() == selected.getId().longValue()) {
                ele = item;
                break;
            }
        }
        list.remove(ele);
    }

    public void prepararRecibo(ActionEvent event) {
        recibo = null;

        JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.FALSE);
        if (selected != null) {
            recibo = null;

            try {
                recibo = reportingBusiness.generarRecibo(selected.getId(), selected.getNumFactura());
                if (recibo != null && recibo.getStream() != null) {
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            } catch (ReportingException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        } else {
            // todo no hay elemento seleccionado.
        }
    }

    public String doAction() {
        return outcome;
    }

    public String redireccionCobros() {
        if (selected != null) {
            return StaticRed.GESTION_COBROS + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + selected.getCodCliente();
        }
        return null;
    }

    // GETTER && SETTER
    /**
     * @return the facturaBIBusiness
     */
    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    /**
     * @param facturaBIBusiness
     *            the facturaBIBusiness to set
     */
    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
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
     * @return the list
     */
    public List<FacturaBIDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<FacturaBIDTO> list) {
        this.list = list;
    }

    /**
     * @return the filtro
     */
    public FacturaBIDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(FacturaBIDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the selected
     */
    public FacturaBIDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(FacturaBIDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the periodos
     */
    public List<SelectItem> getPeriodos() {
        return periodos;
    }

    /**
     * @param periodos
     *            the periodos to set
     */
    public void setPeriodos(List<SelectItem> periodos) {
        this.periodos = periodos;
    }

    /**
     * @return the formaPago
     */
    public List<SelectItem> getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(List<SelectItem> formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the facturaSimulacionBIBusiness
     */
    public IFacturaSimulacionBIBusiness getFacturaSimulacionBIBusiness() {
        return facturaSimulacionBIBusiness;
    }

    /**
     * @param facturaSimulacionBIBusiness
     *            the facturaSimulacionBIBusiness to set
     */
    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
    }

    /**
     * @return the simulado
     */
    public boolean isSimulado() {
        return simulado;
    }

    /**
     * @param simulado
     *            the simulado to set
     */
    public void setSimulado(boolean simulado) {
        this.simulado = simulado;
    }

    /**
     * @return the collectionCOBusiness
     */
    public ICollectionCOBusiness getCollectionCOBusiness() {
        return collectionCOBusiness;
    }

    /**
     * @param collectionCOBusiness
     *            the collectionCOBusiness to set
     */
    public void setCollectionCOBusiness(ICollectionCOBusiness collectionCOBusiness) {
        this.collectionCOBusiness = collectionCOBusiness;
    }

    /**
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size
     *            the size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return the urlFile
     */
    public String getUrlFile() {
        return urlFile;
    }

    /**
     * @param urlFile
     *            the urlFile to set
     */
    public void setUrlFile(String urlFile) {
        this.urlFile = urlFile;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * @param email
     *            the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    /**
     * @return the recibo
     */
    public StreamedContent getRecibo() {
        return recibo;
    }

    /**
     * @param recibo
     *            the recibo to set
     */
    public void setRecibo(StreamedContent recibo) {
        this.recibo = recibo;
    }

    /**
     * @return the reportingBusiness
     */
    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    /**
     * @param reportingBusiness
     *            the reportingBusiness to set
     */
    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
    }

    /**
     * @return the imprFacturae
     */
    public final boolean isImprFacturae() {
        return imprFacturae;
    }

    /**
     * @param imprFacturae
     *            the imprFacturae to set
     */
    public final void setImprFacturae(boolean imprFacturae) {
        this.imprFacturae = imprFacturae;
    }

    public void setConfigMailBusiness(IConfigMailBusiness configMailBusiness) {
        this.configMailBusiness = configMailBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}
