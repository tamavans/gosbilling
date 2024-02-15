package es.gossan.gosbilling.facturas.bi.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Iterator;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.ICatImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.integracion.GosResourcesConn;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.process.bean.ProcesosSistemaBean;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class FacturaAbonoBean extends BasicBean {

    private static final long serialVersionUID = -2077808059724135543L;

    public static final Logger logger = Logger.getLogger(FacturaAbonoBean.class);

    private ICatImpositivaBIBusiness catImpositivaBIBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private transient GosResourcesConn gosResourcesConn;
    private transient ISSHBusiness sshBusiness;

    private DireccionCCDTO direccion;
    private FacturaBIDTO dto;
    private ClientesBIDTO cliente;
    private boolean buscador = false; // indica que ha sido llamado desde el buscador.
    private IParamGSBusiness paramGSBusiness;
    private boolean fechaAbono = false;
    private String formaPago = null;
    private boolean procesoActivo = false;
    private List<FacturaBIDTO> abonos = null;
    private String messageConfirmDialogAviso = null;

    @Override
    public void init() {
        FacturaBIDTO filtro = processRequest();
        try {

            dto = facturaBIBusiness.findById(filtro);

            switch (TipoDocumentoEnum.inverse(dto.getTipDocum())) {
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
        } catch (Exception e) {
            dto = null;
            setInitFacesMessageManagerException(e, logger);
        }
    }

    private boolean esClienteOMV() {
        return GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID) != null
                && GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID).equals(Constantes.ClienteId.AVATEL_OMV);
    }

    private List<FacturaConceptoBIDTO> agruparConceptos(List<FacturaConceptoBIDTO> listadoConceptos) {
        List<FacturaConceptoBIDTO> listaAgrupadaConceptos = new ArrayList<>();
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

    public String enviar() {
        String outcome = null;

        try {
            // Realizo una copia del dto original
            FacturaBIDTO dtoCopy = UtilsEnum.instance.clone(dto);

            // Elimino los conceptos cuyo importe a abonar sera nulo y menor o igual que cero
            Iterator<FacturaConceptoBIDTO> abonoCopyIterator = dtoCopy.getConceptos().iterator();

            while (abonoCopyIterator.hasNext()) {
                FacturaConceptoBIDTO facturaConcepto = abonoCopyIterator.next();

                if (StringUtils.isBlank(facturaConcepto.getDesConcepto()) || facturaConcepto.getAbono() == null || facturaConcepto.getAbono() <= 0) {
                    abonoCopyIterator.remove();
                }
            }

            if (dtoCopy.getConceptos() == null || dtoCopy.getConceptos().isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ABONO_ERROR_DATOS_SIN_CONCEPTOS));
            }

            if (fechaAbono) {
                GregorianCalendar gc = new GregorianCalendar();
                gc.add(Calendar.DAY_OF_YEAR, 1);
                dtoCopy.setFecVencimiento(gc.getTime());

                if (dtoCopy.getFecEmision() == null) {
                    dtoCopy.setFecEmision(new Date());
                }
            }

            FacturaBIDTO abonoCreado = facturaBIBusiness.findById(new FacturaBIDTO(facturaBIBusiness.crearAbono(dtoCopy)));

            if (!gosResourcesConn.pasoAContabilidad(abonoCreado)) {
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
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }

        return outcome;
    }

    private FacturaBIDTO processRequest() {
        FacturaBIDTO view = null;
        String sId = JSFUtils.instance.getParameter(AttributeEnum.NUM_FACT.name().toLowerCase());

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
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return !StringUtils.isBlank(pid);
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

    public void setCatImpositivaBIBusiness(ICatImpositivaBIBusiness catImpositivaBIBusiness) {
        this.catImpositivaBIBusiness = catImpositivaBIBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public FacturaBIDTO getDto() {
        return dto;
    }

    public void setDto(FacturaBIDTO dto) {
        this.dto = dto;
    }

    public void setFacturaConceptoBIBusiness(IFacturaConceptoBIBusiness facturaConceptoBIBusiness) {
        this.facturaConceptoBIBusiness = facturaConceptoBIBusiness;
    }

    public DireccionCCDTO getDireccion() {
        return direccion;
    }

    public void setDireccion(DireccionCCDTO direccion) {
        this.direccion = direccion;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

    public boolean isProcesoActivo() {
        return procesoActivo;
    }

    public void setProcesoActivo(boolean procesoActivo) {
        this.procesoActivo = procesoActivo;
    }

    public boolean isFechaAbono() {
        return fechaAbono;
    }

    public void setFechaAbono(boolean fechaAbono) {
        this.fechaAbono = fechaAbono;
    }

    public final ClientesBIDTO getCliente() {
        return cliente;
    }

    public final void setCliente(ClientesBIDTO cliente) {
        this.cliente = cliente;
    }

    public final String getFormaPago() {
        return formaPago;
    }

    public final void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public final List<FacturaBIDTO> getAbonos() {
        return abonos;
    }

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
