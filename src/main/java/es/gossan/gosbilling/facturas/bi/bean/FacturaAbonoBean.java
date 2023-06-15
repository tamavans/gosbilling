package es.gossan.gosbilling.facturas.bi.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.converter.FineDecimalConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.FacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.ICatImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.integracion.GosResourcesConn;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.bean.ProcesosSistemaBean;
import es.gossan.gosbilling.process.business.IProcessBusiness;
import es.gossan.gosbilling.process.dto.ProcessDTO;
import es.gossan.gosbilling.process.dto.STRegCargos;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionConceptoBIDTO;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class FacturaAbonoBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -2077808059724135543L;

    public static final Logger logger = Logger.getLogger(FacturaAbonoBean.class);

    private ICatImpositivaBIBusiness catImpositivaBIBusiness;
    // private IViewFacturaBIBusiness viewFacturaBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IProcessBusiness processBusiness;
    private ILogCCBusiness logCCBusiness;
    private GosResourcesConn gosResourcesConn;

    private DireccionCCDTO direccion;

    private FacturaBIDTO dto;
    private ClientesBIDTO cliente;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    private DecimalFormat dformat = new DecimalFormat(FineDecimalConverter.DEF_FORMATO_CONCEPTOS);
    private boolean buscador = false; // indica que ha sido llamado desde el buscador.
    private IParamGSBusiness paramGSBusiness;
    private boolean fechaAbono = false;
    private String formaPago = null;

    private ISSHBusiness sshBusiness;

    private boolean procesoActivo = false;
    private List<FacturaBIDTO> abonos = null;

    private String messageConfirmDialogAviso = null;

    @Override
    public void init() {
        FacturaBIDTO filtro = processRequest();
        try {

            dto = facturaBIBusiness.findById(filtro);

            switch (TipoDocumentoEnum.inverse(dto.getTipDocum().longValue())) {
                case INSTANTANEA:
                case CICLICA:
                    break;
                default:
                    dto = null;
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_ERROR_TIP_DOCUM));
            }

            if (esClienteOMV()) {
                dto.setConceptos(agruparConceptos(facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()))));
            } else {
                dto.setConceptos(facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId())));
            }

            abonos = facturaBIBusiness.obtenerAbonos(new FacturaBIDTO().setNumFactref(dto.getId()));
            if (dto != null) {
                if (dto.getCatImpositiva() != null) {
                    CatImpositivaBIDTO catDTO = catImpositivaBIBusiness.findById(dto.getCatImpositiva());
                    if (catDTO != null) {
                        dto.setCatImpositiva(catDTO);
                    }
                }

                if (dto.getIndFormapago() != null) {
                    FormaPagoCODTO fPago = formaPagoCOBusiness.findById(new FormaPagoCODTO(dto.getIndFormapago()));
                    if (fPago != null) {
                        formaPago = fPago.getName();
                    }
                }

                if (dto.getCodCliente() != null) {
                    cliente = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCodCliente()));
                }

                // inicializar direccion
                direccion = new DireccionCCDTO();
                direccion.setCodPostal(dto.getCodPostal());
                direccion.setTxtCalle(dto.getTxtCalle());
                direccion.setLocalidad(new LocalidadGEDTO());
                direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO(dto.getLocalidad().getPaisGEDTO().getId(), dto.getTxtPais(), null));
                direccion.getLocalidad()
                        .setProvinciaGEDTO(new ProvinciaGEDTO(dto.getLocalidad().getProvinciaGEDTO().getId(), dto.getTxtProvincia(), null));
                direccion.getLocalidad().setId(dto.getLocalidad().getId());
            }
            fechaAbono = false;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FECHA_ABONO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                fechaAbono = "1".equals(param.getValor());
            }

            if (fechaAbono) {
                dto.setFecEmision(new Date());
            }
            procesoActivo = comprobarEstadoProceso();

        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
            logger.warn(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    private boolean esClienteOMV() {
        return (GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID) != null
                && GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID).equals(Constantes.ClienteId.AVATEL_OMV)) ? true : false;
    }

    private List<FacturaConceptoBIDTO> agruparConceptos(List<FacturaConceptoBIDTO> listadoConceptos) {
        List<FacturaConceptoBIDTO> listaAgrupadaConceptos = new ArrayList<FacturaConceptoBIDTO>();
        if (listadoConceptos != null && !listadoConceptos.isEmpty()) {
            for (FacturaConceptoBIDTO concepto : listadoConceptos) {
                if (!existeConceptoEnLista(concepto, listaAgrupadaConceptos)) {
                    listaAgrupadaConceptos.add(concepto);
                } else {
                    acumularImporteFact(concepto, listaAgrupadaConceptos);
                }
            }
        }
        return listaAgrupadaConceptos;
    }

    private void acumularImporteFact(FacturaConceptoBIDTO concepto, List<FacturaConceptoBIDTO> listado) {
        if (concepto.getImpFacturable() != null && concepto.getImpFacturable().doubleValue() > 0D) {
            for (int i = 0; i < listado.size(); i++) {
                if (listado.get(i).getCodConcepto() != null && listado.get(i).getCodConcepto().equals(concepto.getCodConcepto())) {
                    listado.get(i).setImpFacturable(listado.get(i).getImpFacturable() + concepto.getImpConcepto());
                    break;
                }
            }
        }
    }

    private boolean existeConceptoEnLista(FacturaConceptoBIDTO concepto, List<FacturaConceptoBIDTO> listado) {
        boolean conceptoExistente = false;
        if (listado != null && !listado.isEmpty()) {
            for (FacturaConceptoBIDTO facturaDTO : listado) {
                if (facturaDTO.getCodConcepto() != null && facturaDTO.getCodConcepto().equals(concepto.getCodConcepto())) {
                    conceptoExistente = true;
                    break;
                }
            }
        }
        return conceptoExistente;
    }

    /**
     * Crea un abono, para ello llamamos al proceso de facturacion que crea el abono y comprueba si está en deuda la factura, si esta lo pasa a cobros
     * si no esta NO hace el paso a cobros
     * 
     * @return
     */
    public String enviar() {

        List<STRegCargos> cargos = new ArrayList<STRegCargos>();
        ProcessDTO pdto = new ProcessDTO();
        String outcome = null;

        try {

            if (validarCantidades()) {

                ParamGSDTO param = null;
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_USER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pdto.setUser(param.getValor());
                } else {
                    pdto.setUser(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_USER));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_PASSW);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pdto.setPasswd(param.getValor());
                } else {
                    pdto.setPasswd(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PASSWD));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_PORT);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pdto.setPort(Integer.parseInt(param.getValor()));
                } else {
                    pdto.setPort(Integer.parseInt(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_PORT)));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESS_SOCKET_FACT_SERVER);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    pdto.setServer(param.getValor());
                } else {
                    pdto.setServer(GosSystemEnum.instance.value(GosSystemEnum.PROCESS_SERVER));
                }

                pdto.setDatos(prepararDatos(facturaBIBusiness.numEjecucion()));

                if (this.dto.getConceptos() != null) {
                    for (FacturaConceptoBIDTO item : this.dto.getConceptos()) {
                        if (item.getTipConcepto() != null && item.getTipConcepto().longValue() == TipoConcepto.CARGOS.getValue()
                                && item.getAbono() != null && item.getAbono().doubleValue() > 0) {
                            cargos.add(new STRegCargos(String.valueOf(item.getCodConcepto()), "1" /* NUM_UNIDADES */,
                                    item.getAbono() != null ? dformat.format(item.getAbono()) : "0" /* IMP_CARGO */, ""/* codigoConceptoDTO */,
                                    ""/* NUM_DESCUENTO */, ""/* TIP_DESCUENTO */, item.getDesConcepto(),
                                    item.getFecValor() != null ? sdf.format(item.getFecValor()) : ""));
                        }
                    }
                }

                pdto.setCargos(cargos);

                FacturaBIDTO abonoCreado = facturaBIBusiness.findById(new FacturaBIDTO(processBusiness.enviarFacturas(pdto)));

                facturaBIBusiness.pasoACobrosAbono(abonoCreado);

                LogCCDTO logcc = new LogCCDTO();
                logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
                logcc.setCodAbonado(null);
                logcc.setTxtOperacion(LogCCBusiness.OPERACION.CREAR_ABONO.name());
                logcc.setClase(FacturaBIBusiness.class);
                logcc.setDescription("NUM ABONO: " + abonoCreado.getId());
                logCCBusiness.create(logcc);

                if (!pasoAContabilidad(abonoCreado)) {
                    messageConfirmDialogAviso = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE_ERROR);
                    return null;
                }

                if (buscador) {
                    outcome = StaticRed.BUSCAR_FACTURAS + StaticRed.JSF_STATIC_REDIRECT;
                } else {
                    if (cliente != null && cliente.getCodCliente() != null) {
                        outcome = StaticRed.FACTURAS_CLIENTE + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + cliente.getId();
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
        return outcome;
    }

    private boolean pasoAContabilidad(FacturaBIDTO factura) {
        try {
            if (factura.getTipDocum() == TipoDocumentoEnum.ABONO.getId() || factura.getTipDocum() == TipoDocumentoEnum.INSTANTANEA.getId()
                    || factura.getTipDocum() == TipoDocumentoEnum.CICLICA.getId()) {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE_ACCOUNTING);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    FacturaBIDTO facturaCreada = facturaBIBusiness.findById(factura);
                    if (facturaCreada != null && !StringUtils.isBlank(facturaCreada.getNumFactura())) {
                        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
                        Date date = new Date(System.currentTimeMillis());

                        return gosResourcesConn.pasoAContabilidad(null, null, null, null, null,
                                facturaCreada.getNumFactura() + "_" + formatter.format(date), facturaCreada.getId(), true, false);
                    }
                }
            }

            return true;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return false;
        }
    }

    private double importeYaAbonado(Long codConcepto) throws BusinessException, RuleException {
        double importeAbonado = 0;
        FacturaConceptoBIDTO facturaConcepto = null;
        List<FacturaConceptoBIDTO> listFacturaConcepto = null;

        // Busco los posibles abonos del concepto en cada uno de los abonos
        for (FacturaBIDTO abonoLoop : this.abonos) {
            facturaConcepto = new FacturaConceptoBIDTO();
            facturaConcepto.setFactura(abonoLoop);
            facturaConcepto.setListConceptos(new ArrayList<>());
            facturaConcepto.getListConceptos().add(codConcepto);

            listFacturaConcepto = facturaConceptoBIBusiness.find(facturaConcepto);

            for (FacturaConceptoBIDTO facturaConceptoLoop : listFacturaConcepto) {
                importeAbonado += facturaConceptoLoop.getImpFacturable();
            }
        }

        return importeAbonado;
    }

    private boolean validarImporteAbonadoPorConcepto() throws BusinessException, RuleException {
        Map<Long, StringBuilder> descripcionPorConcepto = new HashMap<Long, StringBuilder>();
        Map<Long, Double> importePorConcepto = new HashMap<Long, Double>();
        Map<Long, Double> importeAbonadoPorConcepto = new HashMap<Long, Double>();
        boolean valido = true;
        Double importeYaAbonado;
        DecimalFormat df = new DecimalFormat("#.#####");

        // Calculo el importe facturado y abonado por cada concepto
        if (dto.getConceptos() != null && !dto.getConceptos().isEmpty()) {
            for (FacturaConceptoBIDTO c : dto.getConceptos()) {
                if (c.getTipConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {

                    if (!descripcionPorConcepto.containsKey(c.getCodConcepto())) {
                        descripcionPorConcepto.put(c.getCodConcepto(), new StringBuilder(c.getDesConcepto()));
                    } else {
                        descripcionPorConcepto.get(c.getCodConcepto()).append(" - ").append(c.getDesConcepto());
                    }

                    if (!importePorConcepto.containsKey(c.getCodConcepto())) {
                        importePorConcepto.put(c.getCodConcepto(), 0d);
                    }

                    if (!importeAbonadoPorConcepto.containsKey(c.getCodConcepto())) {
                        importeAbonadoPorConcepto.put(c.getCodConcepto(), 0d);
                    }

                    if (c != null && c.getAbono() != null) {
                        importeAbonadoPorConcepto.replace(c.getCodConcepto(), importeAbonadoPorConcepto.get(c.getCodConcepto()) + c.getAbono());
                    }

                    importePorConcepto.replace(c.getCodConcepto(), importePorConcepto.get(c.getCodConcepto()) + c.getImpFacturable());
                }
            }

            for (Map.Entry<Long, Double> entry : importeAbonadoPorConcepto.entrySet()) {
                // Realizo la verificación para los conceptos con importe a abonar mayor que cero
                if (entry.getValue() > 0) {
                    importeYaAbonado = this.importeYaAbonado(entry.getKey());
                    if ((double) Math.round((importeYaAbonado + entry.getValue()) * 100000)
                            / 100000 > (double) Math.round(importePorConcepto.get(entry.getKey()) * 100000) / 100000) {
                        valido = false;
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(
                                                FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_IMPORTE_ABONADO_SUP_CONCEPTO,
                                                descripcionPorConcepto.get(entry.getKey()).toString(),
                                                df.format(importePorConcepto.get(entry.getKey()) - importeYaAbonado))));
                    }
                }
            }
        }

        return valido;
    }

    public boolean validarCantidades() throws BusinessException, RuleException {
        boolean valido = true;
        double cantidadAbonada = 0d;

        // suma de los abonos actuales
        if (abonos != null && !abonos.isEmpty()) {
            for (FacturaBIDTO ab : abonos) {
                if (ab.getTotFactura() != null) {
                    cantidadAbonada += ab.getTotFactura();
                }
            }
        }

        // suma del abono actual
        Map<Long, FacturaConceptoBIDTO> conceptos = new HashMap<Long, FacturaConceptoBIDTO>();
        List<FacturaConceptoBIDTO> impuestos = new ArrayList<FacturaConceptoBIDTO>();
        if (dto.getConceptos() != null && !dto.getConceptos().isEmpty()) {
            for (FacturaConceptoBIDTO c : dto.getConceptos()) {
                if (c.getTipConcepto().longValue() == TipoConcepto.IMPUESTO.getValue()) {
                    impuestos.add(c);
                } else {
                    if (c.getTipConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {
                        conceptos.put(c.getIndOrden(), c);
                    }
                }
            }
        }

        if (impuestos != null && !impuestos.isEmpty()) {
            double totalImpuesto = 0d;
            FacturaConceptoBIDTO c = null;
            for (FacturaConceptoBIDTO i : impuestos) {
                totalImpuesto = 0d;
                if (!StringUtils.isBlank(i.getTxtRelacion())) {
                    for (String orden : StringUtils.split(i.getTxtRelacion(), FacturaBIBusiness.TOKEN_IMP)) {
                        if (!StringUtils.isBlank(orden)) {
                            c = conceptos.get(Long.parseLong(StringUtils.trim(orden)));
                            if (c != null && c.getAbono() != null) {
                                if (c.getFlagDto() != null && c.getFlagDto().intValue() == 1) {
                                    if (c.getIndDebe() != null && c.getIndDebe().intValue() == 1) {
                                        totalImpuesto -= c.getAbono();
                                    } else {
                                        totalImpuesto += c.getAbono();
                                    }
                                } else {
                                    if (c.getIndDebe() != null && c.getIndDebe().intValue() == 1) {
                                        totalImpuesto += c.getAbono();
                                    } else {
                                        totalImpuesto -= c.getAbono();
                                    }
                                }
                                conceptos.remove(c.getIndOrden()); // todos los procesados se borran
                            }
                        }
                    }
                    totalImpuesto = totalImpuesto * (i.getPrcImpuesto() / 100 + 1);
                    cantidadAbonada += totalImpuesto;
                }
            }
        }

        // nos hemos quedados con los valores exentos impuestos y sumamos.
        if (!conceptos.isEmpty()) {
            for (FacturaConceptoBIDTO c : conceptos.values()) {
                if (c != null && c.getAbono() != null) {
                    if (c.getFlagDto() != null && c.getFlagDto().intValue() == 1) {
                        if (c.getIndDebe() != null && c.getIndDebe().intValue() == 1) {
                            cantidadAbonada -= c.getAbono();
                        } else {
                            cantidadAbonada += c.getAbono();
                        }
                    } else {
                        if (c.getIndDebe() != null && c.getIndDebe().intValue() == 1) {
                            cantidadAbonada += c.getAbono();
                        } else {
                            cantidadAbonada -= c.getAbono();
                        }
                    }
                }
            }
        }

        cantidadAbonada = (double) Math.round(cantidadAbonada * 100) / 100;
        dto.setTotFactura((double) Math.round(dto.getTotFactura() * 100) / 100);
        if (cantidadAbonada > dto.getTotFactura()) {
            DecimalFormat df = new DecimalFormat("#.00");
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_CANTIDAD_ABONADA_SUP_FACTURADA,
                                    df.format(cantidadAbonada), df.format(dto.getTotFactura()))));
        }

        if (valido) {
            valido = validarImporteAbonadoPorConcepto();
        }

        return valido;
    }

    /**
     * @param numEjecucion
     * @return
     */
    private List<String> prepararDatos(Long numEjecucion) {
        Date fVencimiento = null;
        Date fAbono = null;
        String sNumSerie = "0";
        if (fechaAbono) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
            fVencimiento = gc.getTime();

            if (dto.getFecEmision() != null) {
                fAbono = dto.getFecEmision();
            } else {
                fAbono = new Date();
            }
        } else {
            fAbono = dto.getFecEmision();
            fVencimiento = dto.getFecVencimiento();
        }

        if (dto.getNumSerieBIDTO() != null && dto.getNumSerieBIDTO().getId() != null) {
            sNumSerie = String.valueOf(dto.getNumSerieBIDTO().getId());
        } else {
            if (cliente.getNumSerie() != null && cliente.getNumSerie().getId() != null) {
                sNumSerie = String.valueOf(cliente.getNumSerie().getId());
            }
        }

        String username = "no_indentificado";
        GosUser gu = JSFUtils.instance.getUser();
        if (gu != null) {
            username = gu.getUsername();
        }
        return Arrays.asList(cliente.getCodCliente() != null ? String.valueOf(cliente.getCodCliente()) : null,
                cliente.getCodClienteP() != null ? String.valueOf(cliente.getCodClienteP()) : null, null /* sCodPeriodo */, null /* sCodCiclo */,
                null /* sFechaDesde */, null /* sFechaHasta */, null /* sIndAlta */, null /* sIndActuacion */,

                dto.getIndFormapago() != null ? String.valueOf(dto.getIndFormapago()) : null,
                // -- cliente.getFormapago() != null && cliente.getFormapago().getId() != null ? String.valueOf(cliente.getFormapago().getId()) :
                // null,

                !StringUtils.isBlank(dto.getTxtNumformatopago()) ? dto.getTxtNumformatopago() : null,
                // -- cliente.getTxtNumformatopago(),

                cliente.getTxtIndfiscal(), cliente.getTxtNombre(), cliente.getTxtApellido(), cliente.getTxtLastApellido(), cliente.getTxtCalle(),
                cliente.getCodPostal(),
                cliente.getLocalidad() != null && cliente.getLocalidad().getProvinciaGEDTO() != null
                        && cliente.getLocalidad().getProvinciaGEDTO().getId() != null
                                ? String.valueOf(cliente.getLocalidad().getProvinciaGEDTO().getId())
                                : null,
                cliente.getLocalidad() != null && cliente.getLocalidad().getId() != null ? String.valueOf(cliente.getLocalidad().getId()) : null,
                cliente.getLocalidad() != null && cliente.getLocalidad().getPaisGEDTO() != null
                        && cliente.getLocalidad().getPaisGEDTO().getId() != null ? String.valueOf(cliente.getLocalidad().getPaisGEDTO().getId())
                                : null,
                cliente.getCatImpositiva() != null && cliente.getCatImpositiva().getId() != null ? String.valueOf(cliente.getCatImpositiva().getId())
                        : null,
                cliente.getTipoImpresion() != null && cliente.getTipoImpresion().getId() != null ? String.valueOf(cliente.getTipoImpresion().getId())
                        : null,
                "1"/* sIndFacturable */, cliente.getNumDiasvenc() != null ? String.valueOf(cliente.getNumDiasvenc()) : null,

                cliente.getAgrupacion() != null && cliente.getAgrupacion().getId() != null ? String.valueOf(cliente.getAgrupacion().getId())
                        : null /* Descuentos */,

                cliente.getCatCliente() != null && cliente.getCatCliente().getId() != null ? String.valueOf(cliente.getCatCliente().getId())
                        : null /* sCodCatCliente */,

                dto.getCodGrpimpresion() != null ? String.valueOf(dto.getCodGrpimpresion())
                        : ((cliente.getGrpImpresion() != null && cliente.getGrpImpresion().getId() != null)
                                ? String.valueOf(cliente.getGrpImpresion().getId())
                                : null)
                /* sCodGrpImpresion */,

                null /* sCodTipCliente */, "6"/* sTipoFactura */, numEjecucion != null ? String.valueOf(numEjecucion) : null,

                (fAbono != null ? sdf.format(fAbono) : null),

                fVencimiento != null ? sdf.format(fVencimiento) : null,

                dto.getId() != null ? String.valueOf(dto.getId()) : null, "0"/* sIndSimulacion */, null /* numFactura */, username, sNumSerie);
    }

    private FacturaBIDTO processRequest() {
        FacturaBIDTO view = null;
        String sId = JSFUtils.instance.getParameter(AttributeEnum.NUM_FACT.name().toLowerCase());
        // String tipoFact = JSFUtils.instance.getParameter(AttributeEnum.TIPO_FACTURA.name().toLowerCase());

        try {
            view = new FacturaBIDTO();
            view.setId(Long.parseLong(sId));
        } catch (Exception ex) {
            logger.warn(ex);
            view = null;
        }

        buscador = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_SEARCH.name().toLowerCase()));
        return view;
    }

    public void moverAbono(ActionEvent evt) {
        FacturaConceptoBIDTO ele = (FacturaConceptoBIDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null) {
            ele.setAbono(ele.getImpFacturable());
        }
    }

    public void moverAbonoSimu(ActionEvent evt) {
        FacturaSimulacionConceptoBIDTO ele = (FacturaSimulacionConceptoBIDTO) evt.getComponent().getAttributes().get("ele");
        if (ele != null) {
            ele.setAbono(ele.getImpFacturable());
        }
    }

    public String volver() {
        if (buscador) {
            return StaticRed.BUSCAR_FACTURAS + StaticRed.JSF_STATIC_REDIRECT;
        }
        if (cliente != null && cliente.getId() != null) {
            return StaticRed.FACTURAS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + cliente.getId();
        }
        return null;
    }

    private boolean comprobarEstadoProceso() {
        String pid = "";
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_GETONLINE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                int error = sshBusiness.createConexionSSH(param.getValor(), baos);
                if (error == 0) {
                    String salida = null;
                    BufferedReader breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())));

                    while ((salida = breader.readLine()) != null) {
                        if (salida.indexOf(ProcesosSistemaBean.PROCESO_BILLING) != -1) {
                            pid = salida.substring(8, 14);
                        }
                    }
                    baos.close();
                    breader.close();
                }
            }
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), new BusinessException("Error al comprobar el estado del proceso: " + ex.getMessage(), ex));
        }
        return !StringUtils.isBlank(pid);
    }

    public void arrancarProceso(ActionEvent evt) {
        try {
            sshBusiness.arrancarProcesoFactuacion();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ARRANCADO)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    /**
     * @return the catImpositivaBIBusiness
     */
    public ICatImpositivaBIBusiness getCatImpositivaBIBusiness() {
        return catImpositivaBIBusiness;
    }

    /**
     * @param catImpositivaBIBusiness
     *            the catImpositivaBIBusiness to set
     */
    public void setCatImpositivaBIBusiness(ICatImpositivaBIBusiness catImpositivaBIBusiness) {
        this.catImpositivaBIBusiness = catImpositivaBIBusiness;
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
     * @return the dto
     */
    public FacturaBIDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(FacturaBIDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the facturaConceptoBIBusiness
     */
    public IFacturaConceptoBIBusiness getFacturaConceptoBIBusiness() {
        return facturaConceptoBIBusiness;
    }

    /**
     * @param facturaConceptoBIBusiness
     *            the facturaConceptoBIBusiness to set
     */
    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    /**
     * @return the direccion
     */
    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    /**
     * @param direccion
     *            the direccion to set
     */
    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    /**
     * @return the clientesBIBusiness
     */
    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    /**
     * @param clientesBIBusiness
     *            the clientesBIBusiness to set
     */
    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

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
     * @return the processBusiness
     */
    public IProcessBusiness getProcessBusiness() {
        return processBusiness;
    }

    /**
     * @param processBusiness
     *            the processBusiness to set
     */
    public void setProcessBusiness(IProcessBusiness processBusiness) {
        this.processBusiness = processBusiness;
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

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public GosResourcesConn getGosResourcesConn() {
        return gosResourcesConn;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    /**
     * @return the procesoActivo
     */
    public boolean isProcesoActivo() {
        return procesoActivo;
    }

    /**
     * @param procesoActivo
     *            the procesoActivo to set
     */
    public void setProcesoActivo(boolean procesoActivo) {
        this.procesoActivo = procesoActivo;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    /**
     * @return the fechaAbono
     */
    public boolean isFechaAbono() {
        return fechaAbono;
    }

    /**
     * @param fechaAbono
     *            the fechaAbono to set
     */
    public void setFechaAbono(boolean fechaAbono) {
        this.fechaAbono = fechaAbono;
    }

    /**
     * @return the cliente
     */
    public final ClientesBIDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public final void setCliente(ClientesBIDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the formaPago
     */
    public final String getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public final void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the abonos
     */
    public final List<FacturaBIDTO> getAbonos() {
        return abonos;
    }

    /**
     * @param abonos
     *            the abonos to set
     */
    public final void setAbonos(List<FacturaBIDTO> abonos) {
        this.abonos = abonos;
    }

    public String getMessageConfirmDialogAviso() {
        return messageConfirmDialogAviso;
    }

    public void setMessageConfirmDialogAviso(String messageConfirmDialogAviso) {
        this.messageConfirmDialogAviso = messageConfirmDialogAviso;
    }

}
