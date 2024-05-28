/**
 * 
 */
package es.gossan.gosbilling.facturas.bi.bean;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.almacen.cc.business.IIVArticulosCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.integracion.GosResourcesConn;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class FacturaInmediata extends BasicBean {

    private static final String FACTURA_ARTICULO_SEPARATION_CHARS_DES_CONCEPTO = " - ";
    public static final String FACTURA_ARTICULO_SEPARATOR_CHARS = ",";
    public static final String FACTURA_ARTICULO_SEPARATON_CHARS_ID_OTHER = "~#~";

    /**
     * seria uid
     */
    private static final long serialVersionUID = -1223031249843183587L;

    private static final Logger logger = Logger.getLogger(FacturaInmediata.class);

    private INumSerieBIBusiness numSerieBIBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private transient ISSHBusiness sshBusiness;
    private IIVArticulosCCBusiness ivArticulosCCBusiness;
    private transient GosResourcesConn gosResourcesConn;
    private List<NumSerieBIDTO> series = null;

    private BuscarConceptos buscarConceptos;

    private ClientesBIDTO dto;
    private FacturaBIDTO factura;
    private DireccionCCDTO direccion; // dir de facturacion del cliente
    private List<FacturaConceptoBIDTO> conceptos;
    private FacturaConceptoBIDTO selected = null;
    private List<SelectItem> formasPago;
    private List<FormaPagoCODTO> eListFormas;

    private boolean alta; // true estamos en la pantalla de alta, false estamos en la pantalla de modificacion
    private boolean buscador = false; // volver al buscador de facturas.
    private boolean tieneSerieInmediata = false;

    private boolean pagoBancario;

    private boolean procesoActivo = false;

    private Integer modoFactura = null;

    private String messageConfirmDialogAviso = null;

    @Override
    public void init() {
        try {
            FacturaBIDTO request = processRequest();
            pagoBancario = false;

            if (esUnaModificacion(request)) {

                factura = facturaBIBusiness.findById(request);

                dto = new ClientesBIDTO(factura.getCodCliente());

                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.COBRO_EN_BLOQUEO)) {
                    dto.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getId())) >= 1);
                }

                if (!Boolean.TRUE.equals(dto.getBloqueado()) && validarFactura(factura)) {
                    dto = clientesBIBusiness.findById(dto);

                    // Prevalecen los datos de la factura
                    dto.setTxtNombre(factura.getTxtNombre());
                    dto.setTxtApellido(factura.getTxtApellido());
                    dto.setTxtLastApellido(factura.getTxtLastApellido());
                    dto.setTxtIndfiscal(factura.getTxtIndfiscal());
                    dto.setFormapago(new FormaPagoCODTO());
                    dto.getFormapago().setId(factura.getIndFormapago());
                    dto.setTxtNumformatopago(factura.getTxtNumformatopago());

                    if (factura.getFecEmision() != null && factura.getFecVencimiento() != null) {
                        dto.setNumDiasvenc((long) UtilsEnum.instance.restarFechas(factura.getFecEmision(), factura.getFecVencimiento()));

                        int compararFechas = UtilsEnum.instance.compararFechas(factura.getFecEmision(), factura.getFecVencimiento());

                        if (compararFechas != 0) {
                            dto.setNumDiasvenc(dto.getNumDiasvenc() - 1);
                        }

                        if (compararFechas > 0) {
                            dto.setNumDiasvenc(dto.getNumDiasvenc() * -1);
                        }
                    }

                    direccion = new DireccionCCDTO();
                    direccion.setCodPostal(factura.getCodPostal());
                    direccion.setTxtCalle(factura.getTxtCalle());
                    direccion.setLocalidad(new LocalidadGEDTO());
                    direccion.getLocalidad().setId(factura.getLocalidad().getId());
                    direccion.getLocalidad().setName(factura.getTxtLocalidad());
                    direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
                    direccion.getLocalidad().getProvinciaGEDTO().setId(factura.getLocalidad().getProvinciaGEDTO().getId());
                    direccion.getLocalidad().getProvinciaGEDTO().setName(factura.getTxtProvincia());
                    direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                    direccion.getLocalidad().getPaisGEDTO().setId(factura.getLocalidad().getPaisGEDTO().getId());
                    direccion.getLocalidad().getPaisGEDTO().setName(factura.getTxtPais());
                    direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(direccion.getLocalidad().getPaisGEDTO());

                    dto.setLocalidad(direccion.getLocalidad());
                    dto.setCodPostal(direccion.getCodPostal());
                    dto.setTxtCalle(direccion.getTxtCalle());

                    factura.setConceptos(facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(factura.getId())));

                    conceptos = new ArrayList<>();
                    // el concepto de tráfico no se modifica opttrafico = 1
                    if (factura.getConceptos() != null && !factura.getConceptos().isEmpty()) {
                        for (FacturaConceptoBIDTO item : factura.getConceptos()) {
                            if (item.getTipConcepto() != null && (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()
                                    || (item.getTipConcepto().longValue() == TipoConcepto.DESCUENTO.getValue()
                                            && (item.getIndOrdenrel() == null || item.getIndOrdenrel().intValue() == 0)))) {
                                conceptos.add(item);
                            }
                        }
                    }

                    alta = false;
                } else {
                    dto = null;
                }
            } else if (esUnAlta(request)) {

                dto = new ClientesBIDTO(request.getCodCliente());

                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_EN_BLOQUEO)
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.COBRO_EN_BLOQUEO)) {
                    dto.setBloqueado(clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getId())) >= 1);
                }

                if (!Boolean.TRUE.equals(dto.getBloqueado())) {
                    dto = clientesBIBusiness.findById(dto);

                    direccion = new DireccionCCDTO();
                    direccion.setCodPostal(dto.getCodPostal());
                    direccion.setTxtCalle(dto.getTxtCalle());
                    direccion.setLocalidad(dto.getLocalidad());

                    modoFactura = ModoFacturaEnum.INMEDIATA.getValue();
                    factura = new FacturaBIDTO();
                    factura.setFecEmision(new Date());
                    conceptos = new ArrayList<>();

                    facturaCopia();
                    facturaArticulo();

                    alta = true;
                } else {
                    dto = null;
                }
            } else {
                dto = null;
            }

            if (dto != null) {

                cargarSeries();

                procesoActivo = sshBusiness.comprobarEstadoProceso();

                if (dto.getNumDiasvenc() == null) {
                    dto.setNumDiasvenc(0l);
                } else {
                    if (dto.getNumDiasvenc().longValue() > 30) {
                        dto.setNumDiasvenc(0l);
                    } else {
                        if (dto.getNumDiasvenc().longValue() < 0) {
                            dto.setNumDiasvenc(-1l);
                        }
                    }
                }

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FACTURA_INMEDIATA_FORMA_PAGO_DEFECTO);
                if (param != null) {
                    dto.getFormapago().setId(Long.parseLong(param.getValor()));
                }

                eListFormas = formaPagoCOBusiness.find(new FormaPagoCODTO().setIndVisibleObject(1));
                if (eListFormas != null && !eListFormas.isEmpty()) {
                    formasPago = UtilsEnum.instance.parser2SelectItem(eListFormas);

                    if (dto.getFormapago().getId() == null) {
                        dto.getFormapago().setId(eListFormas.get(0).getId());
                    }
                    handlePago();
                }

                if (factura != null && factura.getNumSerieBIDTO() == null) {
                    factura.setNumSerieBIDTO(new NumSerieBIDTO());
                }

                // Inicializamos el buscador de conceptos
                buscarConceptos.getFiltro().setTipConcepto(TipoConcepto.CARGOS.getValue());
                buscarConceptos.setBloquearConceptoCobro(true);
                buscarConceptos.getFiltro().setCargoAbono(true);
            }
        } catch (Exception e) {
            dto = null;
            setInitFacesMessageManagerException(e, logger);
        }
    }

    /**
     * Verifica si la factura es copia de otra y en caso afirmativo cargar los conceptos.
     */
    private void facturaCopia() throws BusinessException, RuleException {
        String cp = JSFUtils.instance.getParameter(AttributeEnum.CP.name().toLowerCase());
        if (!StringUtils.isBlank(cp)) {

            FacturaBIDTO fact = facturaBIBusiness.findHeader(new FacturaBIDTO(Long.parseLong(cp)));
            if (fact.getTipDocum() != null && fact.getTipDocum().longValue() != TipoDocumentoEnum.ABONO.getId()) {

                List<FacturaConceptoBIDTO> fcp = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(fact.getId()));
                if (fcp != null && !fcp.isEmpty()) {
                    FacturaConceptoBIDTO concepto = null;

                    DecimalFormat formatoImporte = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
                    StringBuilder mensajesDescuentos = new StringBuilder();
                    for (FacturaConceptoBIDTO item : fcp) {
                        if (item.getTipConcepto() != null && item.getTipConcepto().longValue() == TipoConcepto.CARGOS.getValue()
                                && (item.getOptTrafico() == null || item.getOptTrafico().intValue() == 0)) {
                            concepto = new FacturaConceptoBIDTO();
                            concepto.setCodConcepto(item.getCodConcepto());
                            concepto.setNumUnidades(item.getNumUnidades());
                            concepto.setImpConcepto(item.getImpConcepto());
                            concepto.setDesConcepto(item.getDesConcepto());
                            concepto.setTipConcepto(item.getTipConcepto());
                            concepto.setIndDebe(item.getIndDebe());
                            conceptos.add(concepto);
                        } else {
                            if (item.getTipConcepto() != null && item.getTipConcepto().longValue() == TipoConcepto.DESCUENTO.getValue()
                                    && (item.getOptTrafico() == null || item.getOptTrafico().intValue() == 0)) {
                                mensajesDescuentos.append(StringUtils.trim(item.getDesConcepto())).append(": ")
                                        .append(formatoImporte.format(item.getImpFacturable())).append("\n");
                            }
                        }
                    }

                    if (mensajesDescuentos.length() > 0) {
                        setIniFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_COPIA_CONCEPTO_DESCUENTO, "avisosDuplicarFactura",
                                mensajesDescuentos.toString());
                    }
                }
            }
        }
    }

    /**
     * Verifica si la factura corresponde a artículos y en caso afirmativo cargar los conceptos.
     */
    private void facturaArticulo() {
        String paramArt = JSFUtils.instance.getParameter(AttributeEnum.ART.name().toLowerCase());
        if (!StringUtils.isBlank(paramArt)) {

            String[] idsReferencias = StringUtils.split(paramArt, FACTURA_ARTICULO_SEPARATOR_CHARS);

            if (idsReferencias != null && idsReferencias.length > 0) {

                IVArticulosCCDTO articulo = null;
                FacturaConceptoBIDTO concepto = null;

                for (String item : idsReferencias) {

                    if (!StringUtils.isBlank(item)) {
                        try {
                            String[] idReferenciaSplit = StringUtils.split(item, FACTURA_ARTICULO_SEPARATON_CHARS_ID_OTHER);

                            articulo = ivArticulosCCBusiness.findById(new IVArticulosCCDTO(Long.parseLong(idReferenciaSplit[0])));

                            if (articulo != null) {
                                concepto = new FacturaConceptoBIDTO();
                                concepto.setCodConcepto(articulo.getConcepto().getId());
                                concepto.setNumUnidades(1d);
                                concepto.setImpConcepto(articulo.getImpVenta());
                                concepto.setDesConcepto(desConceptoArticulo(articulo));
                                concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());

                                if (idReferenciaSplit.length > 1)
                                    concepto.setDesConcepto(concepto.getDesConcepto() + FACTURA_ARTICULO_SEPARATION_CHARS_DES_CONCEPTO + "REF: "
                                            + idReferenciaSplit[1]);

                                if (idReferenciaSplit.length > 2)
                                    concepto.setDesConcepto(concepto.getDesConcepto() + FACTURA_ARTICULO_SEPARATION_CHARS_DES_CONCEPTO + "NS: "
                                            + idReferenciaSplit[2]);

                                conceptos.add(concepto);
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }
        }
    }

    public String desConceptoArticulo(IVArticulosCCDTO articulo) {
        String digest = null;

        if (!StringUtils.isBlank(articulo.getName())) {
            digest = articulo.getName();
        }

        if (!StringUtils.isBlank(articulo.getTxtMarca())) {
            if (StringUtils.isBlank(digest)) {
                digest = articulo.getTxtMarca();
            } else {
                digest += FACTURA_ARTICULO_SEPARATION_CHARS_DES_CONCEPTO + articulo.getTxtMarca();
            }
        }

        if (!StringUtils.isBlank(articulo.getTxtModelo())) {
            if (StringUtils.isBlank(digest)) {
                digest = articulo.getTxtModelo();
            } else {
                digest += FACTURA_ARTICULO_SEPARATION_CHARS_DES_CONCEPTO + articulo.getTxtModelo();
            }
        }

        return digest;
    }

    private void cargarSeries() throws BusinessException, RuleException {
        series = numSerieBIBusiness.findAll(null);

        List<NumSerieBIDTO> nserieVisibles = new ArrayList<>(series.size());

        for (NumSerieBIDTO item : series) {
            boolean esSerieInmediataVisible = item.getIndInmediataVisible() != null && item.getIndInmediataVisible().intValue() == Constantes.ACTIVE;

            // Si tiene al menos una serie inmediata visible se deja de actualizar la variable
            if (!tieneSerieInmediata && esSerieInmediataVisible) {
                tieneSerieInmediata = true;
            }

            // Una serie es visible cuando es inmediata visible definida o es visible sin tener el ind_inmediata_visible definido
            if (esSerieInmediataVisible || (item.getIndInmediataVisible() == null
                    && (item.getIndVisible() != null && item.getIndVisible().intValue() == Constantes.ACTIVE))) {
                nserieVisibles.add(item);
            }
        }
        series = nserieVisibles;
    }

    private boolean esUnaModificacion(FacturaBIDTO request) {
        return request != null && request.getId() != null && request.getId().longValue() > 0;
    }

    private boolean esUnAlta(FacturaBIDTO request) {
        return request != null && request.getCodCliente() != null && request.getCodCliente() > 0;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void arrancarProceso(ActionEvent event) {
        try {
            sshBusiness.arrancarProcesoFactuacion();
            setFacesMessageInfo(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_PROCESO_ARRANCADO);
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private boolean validarFactura(FacturaBIDTO fact) {
        boolean valido = false;

        if (fact.getTipDocum().longValue() == TipoDocumentoEnum.CICLICA.getId()) {
            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_CICLICA)) {
                valido = true;
            } else {
                // No tiene permisos para modificar esta factura
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
            }
        } else {
            if (fact.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_OTRAS_LINEAS)) {
                    valido = true;
                } else {
                    // No tiene permisos para modificar esta factura
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                    // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                }
            } else {
                if (fact.getTipDocum().longValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_INMEDIATA)) {
                        valido = true;
                    } else {
                        // No tiene permisos para modificar esta factura
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                        // /MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR
                    }
                } else {
                    if (fact.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_ABONO)) {
                            valido = true;
                        } else {
                            // No tiene permisos para modificar esta factura
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                        }
                    } else {
                        if (fact.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_PROFORMA)) {
                                valido = true;
                            } else {
                                // No tiene permisos para modificar esta factura
                                FacesContext.getCurrentInstance().addMessage(null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM)));
                            }
                        } else {
                            // No puede modificar esta factura
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_ERROR)));
                        }

                    }
                }
            }
        }
        return valido;
    }

    private FacturaBIDTO processRequest() {
        FacturaBIDTO view = null;
        String sNum = JSFUtils.instance.getParameter(AttributeEnum.NUM_FACT.name().toLowerCase());
        String sId = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        if (StringUtils.isBlank(sNum)) {
            try {
                view = new FacturaBIDTO();
                view.setCodCliente(Long.parseLong(sId));
            } catch (Exception ex) {
                logger.warn(ex);
                view = null;
            }
        } else {
            try {
                view = new FacturaBIDTO();
                view.setId(Long.parseLong(sNum));
            } catch (Exception ex) {
                logger.warn(ex);
                view = null;
            }
        }

        buscador = !StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.BACK_SEARCH.name().toLowerCase()));
        return view;
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void anadirConcepto(ActionEvent event) {
        if (conceptos == null) {
            conceptos = new ArrayList<>();
        }
        conceptos.add(new FacturaConceptoBIDTO());
    }

    /**
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void eliminarConcepto(ActionEvent event) {
        if (selected != null && conceptos != null && !conceptos.isEmpty()) {
            conceptos.remove(selected);
        }
    }

    public void abrirBuscadorConceptos(ActionEvent event) {
        selected = (FacturaConceptoBIDTO) event.getComponent().getAttributes().get("ele");

        this.buscarConceptos.abrir(new CallBackAction() {
            @Override
            public void action() {
                ConceptosBIDTO concepto = FacturaInmediata.this.buscarConceptos.getSelected();
                if (FacturaInmediata.this.selected != null && concepto != null) {
                    FacturaInmediata.this.selected.setCodConcepto(concepto.getId());
                    FacturaInmediata.this.selected.setDesConcepto(concepto.getName());
                    FacturaInmediata.this.selected.setImpConcepto(concepto.getImporte());
                    FacturaInmediata.this.selected.setIndDebe(concepto.getIndDebe().intValue());
                    if (concepto.getImporte() != null)
                        FacturaInmediata.this.selected.setNumUnidades(1d);
                }
            }
        });
    }

    public void prepareAction(ActionEvent evt) {
        selected = (FacturaConceptoBIDTO) evt.getComponent().getAttributes().get("ele");
    }

    public String enviar() {
        String outcome = null;
        FacturaBIDTO facturaCreada = new FacturaBIDTO();

        try {
            if (validar()) {

                if (!StringUtils.isBlank(dto.getTxtNumformatopago())) {
                    // eliminamos basura del campo txtnumFormapago
                    dto.setTxtNumformatopago(StringUtils.replace(StringUtils.replace(this.getDto().getTxtNumformatopago(), "-", ""), " ", ""));
                }

                if (alta) {
                    factura.setModoFactura(modoFactura);
                    facturaCreada.setId(facturaBIBusiness.crearFactura(dto, factura, conceptos, LogCCBusiness.OPERACION.CREAR_FACTURA));
                } else {
                    if (dto.getNumDiasvenc() == null) {
                        dto.setNumDiasvenc(0l);
                    } else {
                        if (factura.getTipDocum() != TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId() && dto.getNumDiasvenc() < 0) {
                            dto.setNumDiasvenc(1l);
                        }

                        if (dto.getNumDiasvenc() < -1) {
                            dto.setNumDiasvenc(-1l);
                        }
                    }

                    if (factura.getFecEmision() != null) {
                        GregorianCalendar gc = new GregorianCalendar();
                        gc.setTime(factura.getFecEmision());
                        gc.add(Calendar.DAY_OF_YEAR, dto.getNumDiasvenc().intValue());
                        factura.setFecVencimiento(gc.getTime());
                    } else {
                        factura.setFecVencimiento(null);
                    }

                    factura.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
                    factura.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
                    factura.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
                    factura.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

                    factura.setIndFormapago(dto.getFormapago() != null && dto.getFormapago().getId() != null ? dto.getFormapago().getId() : null);
                    factura.setTxtNumformatopago(dto.getTxtNumformatopago());
                    factura.setConceptos(conceptos);
                    if (factura.getTipDocum() != null && factura.getTipDocum().longValue() != TipoDocumentoEnum.ABONO.getId()) {
                        facturaBIBusiness.modificarFactura(UtilsEnum.instance.clone(factura));
                    } else {
                        facturaBIBusiness.modificarDatosFactura(UtilsEnum.instance.clone(factura));
                    }

                    facturaCreada.setId(factura.getId());
                }

                facturaCreada = facturaBIBusiness.findById(facturaCreada);

                if (!pasoAContabilidad(facturaCreada)) {
                    messageConfirmDialogAviso = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE_ERROR);
                    return null;
                }

                if (facturaCreada.getTotPagar() < 0) {
                    messageConfirmDialogAviso = UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_AVISO_FACTURA_NEGATIVA);
                    return null;
                }

                if (buscador) {
                    outcome = StaticRed.BUSCAR_FACTURAS + StaticRed.JSF_STATIC_REDIRECT;
                } else {
                    if (dto != null && dto.getCodCliente() != null) {
                        outcome = StaticRed.FACTURAS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + dto.getId();
                    }
                }
            }

        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }

        return outcome;
    }

    public String modificar() {
        String outcome = null;

        try {
            if (validar()) {

                if (!StringUtils.isBlank(dto.getTxtNumformatopago())) {
                    // eliminamos basura del campo txtnumFormapago
                    dto.setTxtNumformatopago(StringUtils.replace(StringUtils.replace(this.getDto().getTxtNumformatopago(), "-", ""), " ", ""));
                }

                facturaBIBusiness.modify(factura);
                // modificarFactura.

                if (buscador) {
                    outcome = StaticRed.BUSCAR_FACTURAS + StaticRed.JSF_STATIC_REDIRECT;
                } else {
                    if (dto != null && dto.getCodCliente() != null) {
                        outcome = StaticRed.FACTURAS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                + dto.getId();
                    }
                }

            }

        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }

        return outcome;
    }

    private boolean pasoAContabilidad(FacturaBIDTO factura) {
        try {
            if (factura.getTipDocum() == TipoDocumentoEnum.ABONO.getId() || factura.getTipDocum() == TipoDocumentoEnum.INSTANTANEA.getId()
                    || factura.getTipDocum() == TipoDocumentoEnum.CICLICA.getId()) {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE_ACCOUNTING);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
                    Date date = new Date(System.currentTimeMillis());

                    return gosResourcesConn.pasoAContabilidad(null, null, null, null, null, factura.getNumFactura() + "_" + formatter.format(date),
                            factura.getId(), true, false);
                }
            }

            return true;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return false;
        }
    }

    private Boolean validarImporteNegativo(List<FacturaConceptoBIDTO> conceptos) throws BusinessException {
        Boolean valido = true;
        ParamGSDTO param;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FACTURA_INMEDIATA_PERMITIR_CREAR_FACTURAS_NEGATIVAS);

        if (param != null && param.getValor().equals("0")) {
            Double importe = 0d;

            for (FacturaConceptoBIDTO concepto : conceptos) {
                importe += concepto.getNumUnidades() * concepto.getImpConcepto() * (concepto.getIndDebe() == 1 ? 1 : -1);
            }

            if (importe < 0) {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_AVISO_FACTURA_NEGATIVA)));
            }
        }

        return valido;
    }

    private Date obtenerFechaLimite(int diaLimitador) {
        Date fechaLimite = null;
        LocalDate fechaActual = LocalDate.now();
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        if (fechaActual.getDayOfMonth() < diaLimitador) {
            c.add(Calendar.MONTH, -1);

        }

        fechaLimite = c.getTime();

        return fechaLimite;
    }

    private boolean validar() throws BusinessException {
        boolean valido = true;

        ParamGSDTO paramLimitador = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LIMITADOR_DIAS_FAC_INMEDIATA);

        if (paramLimitador != null && !StringUtils.isBlank(paramLimitador.getValor())) {

            Date fechaLimite = obtenerFechaLimite(Integer.parseInt(paramLimitador.getValor()));

            if (factura.getFecEmision() != null && factura.getFecEmision().before(fechaLimite)) {
                SimpleDateFormat sdf = new SimpleDateFormat(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                FinalKeyPropertiesEnum.MESSAGE_ABONADO_VALIDAR_FEC_BAJA_LIMITADOR_DIAS, sdf.format(factura.getFecEmision()))));
                valido = false;
            }

        }

        if (StringUtils.isBlank(dto.getTxtNombre())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_NOMBRE)));
        }

        if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_IDENTIF)));
        }

        if (conceptos == null || conceptos.isEmpty()) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_CONCEPTOS)));
        } else {
            int i = 1;
            for (FacturaConceptoBIDTO ele : conceptos) {
                if (ele.getCodConcepto() == null) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_LINEAS_CONCEPTOS, String.valueOf(i))));
                    valido = false;
                }

                if (StringUtils.isBlank(ele.getDesConcepto())) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_LINEAS_DESCONCEPTOS, String.valueOf(i))));
                    valido = false;
                }

                if (ele.getImpConcepto() == null || ele.getImpConcepto().doubleValue() < 0) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_LINEAS_IMPORTE, String.valueOf(i))));
                    valido = false;
                }

                if (ele.getNumUnidades() == null || ele.getNumUnidades() < 0) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_INMEDIATA_VALID_LINEAS_UNIDADES, String.valueOf(i))));
                    valido = false;

                }
                i++;
            }
        }

        if (pagoBancario) {
            if (!StringUtils.isBlank(this.getDto().getTxtNumformatopago())) {
                String ccc = StringUtils.upperCase(StringUtils.replace(StringUtils.replace(this.getDto().getTxtNumformatopago(), "-", ""), " ", ""));
                if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID)));
                } else {
                    this.getDto().setTxtNumformatopago(ccc);
                }
            } else {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO)));
            }
        }

        if (valido) {
            valido &= validarImporteNegativo(conceptos);
        }

        return valido;

    }

    public void handlePago() {
        pagoBancario = false;
        if (dto.getFormapago().getId() != null) {
            for (FormaPagoCODTO item : eListFormas) {
                if (item.getId().longValue() == dto.getFormapago().getId().longValue()) {
                    pagoBancario = item.getCodN19() != null && item.getCodN19().intValue() != 0;
                    break;
                }
            }
        }
    }

    public String volver() {

        if (buscador) {
            return StaticRed.BUSCAR_FACTURAS + StaticRed.JSF_STATIC_REDIRECT;
        }
        return StaticRed.FACTURAS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + dto.getId();
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public ClientesBIDTO getDto() {
        return dto;
    }

    public void setDto(ClientesBIDTO dto) {
        this.dto = dto;
    }

    public BuscarConceptos getBuscarConceptos() {
        return buscarConceptos;
    }

    public void setBuscarConceptos(BuscarConceptos buscarConceptos) {
        this.buscarConceptos = buscarConceptos;
    }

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

    public FacturaConceptoBIDTO getSelected() {
        return selected;
    }

    public void setSelected(FacturaConceptoBIDTO selected) {
        this.selected = selected;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public FacturaBIDTO getFactura() {
        return factura;
    }

    public void setFactura(FacturaBIDTO factura) {
        this.factura = factura;
    }

    public List<SelectItem> getFormasPago() {
        return formasPago;
    }

    public void setFormasPago(List<SelectItem> formasPago) {
        this.formasPago = formasPago;
    }

    public List<FacturaConceptoBIDTO> getConceptos() {
        return conceptos;
    }

    public void setConceptos(List<FacturaConceptoBIDTO> conceptos) {
        this.conceptos = conceptos;
    }

    public boolean isPagoBancario() {
        return pagoBancario;
    }

    public void setPagoBancario(boolean pagoBancario) {
        this.pagoBancario = pagoBancario;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isAlta() {
        return alta;
    }

    public void setAlta(boolean alta) {
        this.alta = alta;
    }

    public boolean isTieneSerieInmediata() {
        return tieneSerieInmediata;
    }

    public void setTieneSerieInmediata(boolean tieneSerieInmediata) {
        this.tieneSerieInmediata = tieneSerieInmediata;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public boolean isProcesoActivo() {
        return procesoActivo;
    }

    public void setProcesoActivo(boolean procesoActivo) {
        this.procesoActivo = procesoActivo;
    }

    public Integer getModoFactura() {
        return modoFactura;
    }

    public void setModoFactura(Integer modoFactura) {
        this.modoFactura = modoFactura;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setIvArticulosCCBusiness(IIVArticulosCCBusiness ivArticulosCCBusiness) {
        this.ivArticulosCCBusiness = ivArticulosCCBusiness;
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public GosResourcesConn getGosResourcesConn() {
        return gosResourcesConn;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    public List<NumSerieBIDTO> getSeries() {
        return series;
    }

    public void setSeries(List<NumSerieBIDTO> series) {
        this.series = series;
    }

    public String getMessageConfirmDialogAviso() {
        return messageConfirmDialogAviso;
    }

    public void setMessageConfirmDialogAviso(String messageConfirmDialogAviso) {
        this.messageConfirmDialogAviso = messageConfirmDialogAviso;
    }

}
