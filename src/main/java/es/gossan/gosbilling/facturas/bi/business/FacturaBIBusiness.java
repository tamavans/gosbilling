package es.gossan.gosbilling.facturas.bi.business;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BonoSocialException;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.converter.FineDecimalConverter;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.RangoFechas;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.bean.ConceptoCobroEnum;
import es.gossan.gosbilling.cobros.co.business.ICanceladoCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IDatosGeneralesCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.DatosGeneralesCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.bean.ModoFacturaEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.EstadoIvaFactura;
import es.gossan.gosbilling.facturas.bi.dto.FacturaAbonadoBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ImpuestoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaBIMapper;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.integration.mq.dto.ConstantesMQ;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.dto.message.MessagePasoACobrosDTO;
import es.gossan.gosbilling.llamadas.ra.business.IAcumuladoRABusiness;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.process.business.IProcessBusiness;
import es.gossan.gosbilling.process.dto.ProcessDTO;
import es.gossan.gosbilling.process.dto.STRegCargos;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class FacturaBIBusiness extends AdapterBasicBusiness<FacturaBIDTO, FacturaBIMapper> implements IFacturaBIBusiness {
    public static final String TOKEN_IMP = "///IMP///";

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3602068811953034520L;

    private static final Logger logger = Logger.getLogger(FacturaBIBusiness.class);
    private static boolean PROCESO_FACTURACION_ON = false;
    private static boolean PROCESO_PASO_COBROS_ON = false;
    private static Object lockProcesosFacturacionActivos = new Object();
    private static Integer procesosFacturacionActivos = 0;
    private static Object lockProcesosPasoCobrosActivos = new Object();
    private static Integer procesosPasoCobrosActivos = 0;

    private IFacturaAbonadoBIBusiness facturaAbonadoBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptoBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private ICanceladoCOBusiness canceladoCOBusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IAbonadosBIBusiness abonadosBIBusiness;
    private IImpuestoBIBusiness impuestoBIBusiness;
    private ILogCCBusiness logCCBusiness;
    private ICollectionCOBusiness collectionCOBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private IDatosGeneralesCOBusiness datosGeneralesCOBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IProcessBusiness processBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private ISSHBusiness sshBusiness;
    private IMessageMQBusiness messageMQBusiness;
    private IBonoSocialBIBusiness bonoSocialBIBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        if (dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR));
        }

        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            CollectionsCODTO c = new CollectionsCODTO();
            c.setNumfactinterno(dto.getId());
            collectionCOBusiness.bfnDesAplicarFactura(c);
            c = null;
            // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_ABONO_DELETE));
        }

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA_CONTABILIDAD)) {
            // if (!(dto.getIndPacontable() == null || dto.getIndPacontable().intValue() == 0)) {
            if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() != 0) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_ERROR_CONTABILIDAD));
            }
        }
    }

    @Override
    protected void securityDelete(FacturaBIDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR));

        }

        // no permitirmos borrar facturas que están en contabilidad.
        // IntroCarteraCODTO intro = new IntroCarteraCODTO();
        // intro.setFactura(dto);
        // List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(intro);
        //
        // if (list != null && !list.isEmpty() && !GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_FACTURA_CO)) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_FACTURA_ERROR));
        // }
    }

    @Override
    protected void afterDelete(FacturaBIDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
        facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
        introCarteraCOBusiness.delete(new IntroCarteraCODTO(dto.getId()));
        carteraCOBusiness.delete(new CarteraCODTO(dto.getId()));
        canceladoCOBusiness.delete(new CanceladoCODTO().setNumFacInternoObject(dto.getId()));

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodCliente(String.valueOf(dto.getCodCliente()));
        if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() != 0) {
            logDTO.setDescription("Factura [ " + String.valueOf(dto.getId()) + " ] [EN CONTABILIDAD]");
        } else {
            logDTO.setDescription("Factura [ " + String.valueOf(dto.getId()) + " ] ");
        }
        logDTO.setClase(this.getClass());
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name());
        logCCBusiness.create(logDTO);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long numEjecucion() throws RuleException, BusinessException {
        try {
            return getDao().numEjecucion();
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarObservaciones(FacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al actualizar las observaciones, faltan datos.");
        }
        try {
            getDao().actualizarObservaciones(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasProcesadas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasProcesadas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasEnCobroPorPeriodo(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasEnRemesas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasEnRemesas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long facturasCanceladas(FacturaBIDTO dto) throws BusinessException {
        try {
            if (dto == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
            }
            return getDao().facturasCanceladas(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean comprobarEstadoProceso() {
        return sshBusiness.comprobarEstadoProceso();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void arrancarProceso() throws BusinessException, RuleException {
        sshBusiness.arrancarProcesoFactuacion();

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long crearFactura(ClientesBIDTO cliente, List<FacturaConceptoBIDTO> fconceptos, LogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException {

        FacturaBIDTO factura = new FacturaBIDTO();
        factura.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
        factura.setFecEmision(new Date());
        cliente = clientesBIBusiness.findById(cliente);
        return crearFactura(cliente, factura, fconceptos, operacion);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long crearFactura(ClientesBIDTO dto, FacturaBIDTO factura, List<FacturaConceptoBIDTO> fconceptos, LogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");// YYYYMMDDHH24MISS
        DecimalFormat dformat = new DecimalFormat(FineDecimalConverter.DEF_FORMATO_CONCEPTOS);

        List<STRegCargos> cargos = new ArrayList<STRegCargos>();
        ProcessDTO pdto = new ProcessDTO();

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

        pdto.setCargos(cargos);

        pdto.setDatos(prepararDatos(this.numEjecucion(), dto, factura));
        for (FacturaConceptoBIDTO item : fconceptos) {
            cargos.add(new STRegCargos(String.valueOf(item.getCodConcepto()), String.valueOf(item.getNumUnidades()),
                    item.getImpConcepto() != null ? dformat.format(item.getImpConcepto()) : "0" /* IMP_CARGO */, ""/* codigoConceptoDTO */,
                    ""/* NUM_DESCUENTO */, ""/* TIP_DESCUENTO */, item.getDesConcepto(), sdf.format(new Date())));
        }

        Long codeFact = processBusiness.enviarFacturas(pdto);

        if (codeFact != null) {
            FacturaBIDTO f = new FacturaBIDTO(codeFact);
            f.setTxtObsFactura(factura.getTxtObsFactura());
            actualizarObservaciones(f);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_AL_FACTURAR);
            if (param != null && "1".equals(param.getValor())) {
                pasoACobros(new FacturaBIDTO(codeFact));
            }
            param = null;
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(operacion.name());
        logcc.setClase(FacturaBIBusiness.class);
        logcc.setDescription("NUM FACTINT: " + String.valueOf(codeFact));
        logCCBusiness.create(logcc);

        return codeFact;

    }

    private List<String> prepararDatos(Long numEjecucion, ClientesBIDTO dto, FacturaBIDTO factura) {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");

        String sTipoFactura = null;
        String sIndSimulacion = null;
        String sNumSerie = "0";
        String username = "no_indentificado";
        Integer modoFactura = ModoFacturaEnum.INMEDIATA.getValue();

        if (factura.getModoFactura() != null) {
            modoFactura = factura.getModoFactura();
        }

        if (dto.getNumDiasvenc() == null) {
            dto.setNumDiasvenc(0l);
        }

        if (factura.getFecVencimiento() == null) {
            if (factura.getFecEmision() != null) {
                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(factura.getFecEmision());
                gc.add(GregorianCalendar.DAY_OF_YEAR, dto.getNumDiasvenc().intValue());
                factura.setFecVencimiento(gc.getTime());
            } else {
                factura.setFecVencimiento(null);
            }
        }

        if (modoFactura != null) {
            if (modoFactura.intValue() == ModoFacturaEnum.INMEDIATA.getValue()) {
                sTipoFactura = String.valueOf(TipoDocumentoEnum.INSTANTANEA.getId());
                sIndSimulacion = "0";
            } else {
                if (modoFactura.intValue() == ModoFacturaEnum.SIMULACION.getValue()) {
                    sTipoFactura = String.valueOf(TipoDocumentoEnum.INSTANTANEA.getId());
                    sIndSimulacion = "1";
                } else {
                    if (modoFactura.intValue() == ModoFacturaEnum.PROFORMA.getValue()) {
                        sTipoFactura = String.valueOf(TipoDocumentoEnum.PROFORMA.getId());
                        sIndSimulacion = "0";
                    } else {
                        if (modoFactura.intValue() == ModoFacturaEnum.NO_FACTURABLE.getValue()) {
                            sTipoFactura = String.valueOf(TipoDocumentoEnum.NO_FACTURABLE.getId());
                            sIndSimulacion = "0";
                            dto.setNumDiasvenc(-1l);
                        }
                    }
                }
            }
        }

        if (factura.getNumSerieBIDTO() != null && factura.getNumSerieBIDTO().getId() != null) {
            sNumSerie = String.valueOf(factura.getNumSerieBIDTO().getId());
        } else {
            if (dto.getNumSerie() != null && dto.getNumSerie().getId() != null) {
                sNumSerie = String.valueOf(dto.getNumSerie().getId());
            }
        }

        GosUser gu = JSFUtils.instance.getUser();
        if (gu != null) {
            username = gu.getUsername();
        }
        return Arrays.asList(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null,

                dto.getCodClienteP() != null ? String.valueOf(dto.getCodClienteP()) : "0", null /* sCodPeriodo */, null /* sCodCiclo */,
                null /* sFechaDesde */, null /* sFechaHasta */, null /* sIndAlta */, null /* sIndActuacion */,
                dto.getFormapago() != null && dto.getFormapago().getId() != null ? String.valueOf(dto.getFormapago().getId()) : null,
                dto.getTxtNumformatopago(), dto.getTxtIndfiscal(), dto.getTxtNombre(), dto.getTxtApellido(), dto.getTxtLastApellido(),
                dto.getTxtCalle(), dto.getCodPostal(),
                dto.getLocalidad() != null && dto.getLocalidad().getProvinciaGEDTO() != null && dto.getLocalidad().getProvinciaGEDTO().getId() != null
                        ? String.valueOf(dto.getLocalidad().getProvinciaGEDTO().getId())
                        : null,
                dto.getLocalidad() != null && dto.getLocalidad().getId() != null ? String.valueOf(dto.getLocalidad().getId()) : null,
                dto.getLocalidad() != null && dto.getLocalidad().getPaisGEDTO() != null && dto.getLocalidad().getPaisGEDTO().getId() != null
                        ? String.valueOf(dto.getLocalidad().getPaisGEDTO().getId())
                        : null,
                dto.getCatImpositiva() != null && dto.getCatImpositiva().getId() != null ? String.valueOf(dto.getCatImpositiva().getId()) : null,
                dto.getTipoImpresion() != null && dto.getTipoImpresion().getId() != null ? String.valueOf(dto.getTipoImpresion().getId()) : null,
                "1"/* sIndFacturable */, dto.getNumDiasvenc() != null ? String.valueOf(dto.getNumDiasvenc()) : null,
                dto.getAgrupacion() != null && dto.getAgrupacion().getId() != null ? String.valueOf(dto.getAgrupacion().getId())
                        : "0" /* Descuentos */,
                dto.getCatCliente() != null && dto.getCatCliente().getId() != null ? String.valueOf(dto.getCatCliente().getId())
                        : null /* sCodCatCliente */,
                dto.getGrpImpresion() != null && dto.getGrpImpresion().getId() != null ? String.valueOf(dto.getGrpImpresion().getId())
                        : null /* sCodGrpImpresion */,
                null /* sCodTipCliente */, sTipoFactura, numEjecucion != null ? String.valueOf(numEjecucion) : null,
                factura.getFecEmision() != null ? sdf.format(factura.getFecEmision()) : null,
                factura.getFecVencimiento() != null ? sdf.format(factura.getFecVencimiento()) : null, null /* NumFactinterno */, sIndSimulacion,
                factura.getNumFactura() /* numFactura */, username, sNumSerie);

    }

    /**
     * TODO: El algoritmo no tiene en cuenta los conceptos de descuentos
     */

    // @Transactional(rollbackFor = BusinessInternalException.class)
    // public void modificarFacturaFuturible(FacturaBIDTO dto) throws BusinessException, RuleException {
    // long lineaFactura = 1;
    //
    // // conceptos originales
    // List<FacturaConceptoBIDTO> corig = null;
    // List<FacturaConceptoBIDTO> conceptos = null;
    //
    // // lo utlizaremos para separar la factura en : impuestos, cargos y descuentos
    // Map<Long, FacturaConceptoBIDTO> mimpuestos = new HashMap<Long, FacturaConceptoBIDTO>(); // indexado por codigo concepto
    // Map<Long, FacturaConceptoBIDTO> cargos = new HashMap<Long, FacturaConceptoBIDTO>(); // indexado por indOrden
    // Map<Long, List<FacturaConceptoBIDTO>> descuentos = new HashMap<Long, List<FacturaConceptoBIDTO>>(); // indexado por indOrdenRel
    //
    // //listados de:
    // // bajas
    // List<FacturaConceptoBIDTO> toDel = new ArrayList<FacturaConceptoBIDTO>();
    // // modificaciones
    // List<FacturaConceptoBIDTO> toUpd = new ArrayList<FacturaConceptoBIDTO>();
    // // altas
    // List<FacturaConceptoBIDTO> toCre = new ArrayList<FacturaConceptoBIDTO>();
    // // no modif
    //
    //
    //
    // if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() != 0) {
    // throw new RuleException(
    // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_ERROR_CONTABILIDAD));
    // }
    //
    // corig = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));
    //
    // // Pre-procesamos: dividimos los conceptos por tipos, trabajaremos con los cargos
    // if (corig != null && !corig.isEmpty()) {
    // int contadorLinea = 1;
    // for (FacturaConceptoBIDTO item : corig) {
    // item.setRow(contadorLinea++);
    //
    // if (item.getTipConcepto() != null) {
    // if (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()) {
    // cargos.put(item.getIndOrden(), item);
    // } else {
    // // indexamoso por orden rel para recuperar despues de aquellos cargos a eliminar
    // if (item.getTipConcepto().intValue() == TipoConcepto.DESCUENTO.getValue()) {
    // List<FacturaConceptoBIDTO> l = null;
    // if (descuentos.containsKey(item.getIndOrdenrel())) {
    // l = descuentos.get(item.getIndOrdenrel());
    // }
    // if (l == null) {
    // l = new ArrayList<FacturaConceptoBIDTO>();
    // descuentos.put(item.getIndOrdenrel(), l);
    // }
    // l.add(item);
    // } else {
    // // indexamos por codconcepto - solo puede existir uno de cada tipo por factura
    // if (item.getTipConcepto().intValue() == TipoConcepto.IMPUESTO.getValue()) {
    // cargos.put(item.getCodConcepto(), item);
    // } else {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new
    // Exception("Se encontró un valor de tipo q no es cargo, ni descuento ni impuesto"));
    // }
    // }
    // }
    // } else {
    // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("No tiene tipo concepto"));
    // }
    // }
    // }
    //
    // // ya tenemos divididos los conceptos por categorías, iteramos por los cargos
    // if (cargos != null && !cargos.isEmpty()){
    // for (Entry<Long, FacturaConceptoBIDTO> item : cargos.entrySet()){
    //
    // }
    // }
    // }

    public void validarPermisos(FacturaBIDTO dto) throws RuleException {

        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.CICLICA.getId()) {
            if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_CICLICA)) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
            }
        } else {
            if (dto.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_OTRAS_LINEAS)) {
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                }
            } else {
                if (dto.getTipDocum().longValue() == TipoDocumentoEnum.INSTANTANEA.getId()) {
                    if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_INMEDIATA)) {
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                    }
                } else {
                    if (dto.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_ABONO)) {
                            throw new RuleException(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                        }
                    } else {
                        if (dto.getTipDocum().longValue() == TipoDocumentoEnum.PROFORMA.getId()) {
                            if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.MODIFICAR_FACTURA_PROFORMA)) {
                                throw new RuleException(UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_SINPERM));
                            } else {
                                if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() > 0) {
                                    throw new RuleException(UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_PROFORMA_EN_CONTABILIDAD));
                                }
                            }
                        } else {
                            // No puede modificar esta factura
                            throw new RuleException(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_FACTURA_ERROR));
                        }
                    }
                }
            }
        }
    }

    /**
     * TODO: El algoritmo no tiene en cuenta los conceptos de descuentos
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException {
        long linea = 0; // contador de líneas de las facturas
        List<FacturaConceptoBIDTO> corig = null;

        List<FacturaConceptoBIDTO> toDel = null;
        List<FacturaConceptoBIDTO> toUpd = null;
        List<FacturaConceptoBIDTO> toCre = null;
        List<FacturaConceptoBIDTO> descu = null;
        List<FacturaConceptoBIDTO> otros = null;
        List<Long> referenciasDescuentoRel = null; // indicador de orden
        List<FacturaConceptoBIDTO> excentoImpuesto = null;

        validarPermisos(dto);

        // contiene los conceptos de la factura original y antes de volcara en cclog añadiremos los actuales.
        StringBuilder sbuild = new StringBuilder();

        // impuestos
        Map<Long, FacturaConceptoBIDTO> mimpuestos = new HashMap<Long, FacturaConceptoBIDTO>();

        excentoImpuesto = new ArrayList<FacturaConceptoBIDTO>();
        //
        // if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() != 0) {
        // throw new RuleException(
        // UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_MODIFICAR_ERROR_CONTABILIDAD));
        // }

        corig = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));

        toDel = new ArrayList<FacturaConceptoBIDTO>();
        toUpd = new ArrayList<FacturaConceptoBIDTO>();
        toCre = new ArrayList<FacturaConceptoBIDTO>();
        descu = new ArrayList<FacturaConceptoBIDTO>(); // conceptos de descuento ya aplicados
        otros = new ArrayList<FacturaConceptoBIDTO>(); // guardamos aquellos que entran en los totales y no se modifican.
        referenciasDescuentoRel = new ArrayList<Long>();

        // preparamos los conceptos a eliminar o actualizar y se calcula la última línea a partir de campo orden
        if (corig != null && !corig.isEmpty()) {
            boolean encontrado = false;
            Long indOrdenTipo3 = 0l;
            FacturaConceptoBIDTO seleccion = null;
            for (FacturaConceptoBIDTO item : corig) {

                // sbuild.append("{").append(UtilsEnum.instance.toStringObject(item, false)).append("}\n");
                sbuild.append("{").append(toStringFacturaConceptos(item)).append("}\n");

                if (item.getIndOrden() != null && linea < item.getIndOrden().longValue()) {
                    linea = item.getIndOrden().longValue();
                }

                // si el concepto es un iva pasamos de él o bien si es un descuento relacionado con otro concpeto (al crear la factura, si aplica un
                // descuento lo quita de imp_factura del concpeto destino del descuento y crea un descuento con el descuento correspondiente.) De este
                // modo evitamos la modificación de conceptos de descuentos ya aplicados sobre el importe de los conceptos.
                if (item.getTipConcepto() != null && (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()
                        || (item.getTipConcepto().intValue() == TipoConcepto.DESCUENTO.getValue()
                                && (item.getIndOrdenrel() == null || item.getIndOrdenrel().intValue() == 0)))) {

                    if (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()) {
                        indOrdenTipo3++;
                    }

                    encontrado = false;
                    for (FacturaConceptoBIDTO ele : dto.getConceptos()) {
                        if (item.getIndOrden().equals(ele.getIndOrden())) {
                            encontrado = true;
                            seleccion = ele;
                            if (item.getOptTrafico() != null && item.getOptTrafico() == 1) {
                                // si es de tráfico nos quedamos con la referencia. los de tráfico no se tocan.
                                otros.add(item);
                            } else {
                                // comprobmaos si se ha modificado el servicio, si cambia el código de concepto lo tratamos como uno nuevo.
                                if (item.getCodConcepto().longValue() != ele.getCodConcepto().longValue()) {
                                    // toCre.add(ele); <--- no debmos realizar aquí la inserción xq hay que actualizar datos e iva
                                    ele.setIndOrden(null); // para tratarlo como un concepto nuevo
                                    toDel.add(item);
                                    // hay que eliminar si existiera el descuento asociado
                                    if (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()) {
                                        referenciasDescuentoRel.add(indOrdenTipo3);
                                    }
                                } else {
                                    if (!StringUtils.equalsIgnoreCase(StringUtils.trim(item.getDesConcepto()), StringUtils.trim(ele.getDesConcepto()))
                                            || !item.getNumUnidades().equals(ele.getNumUnidades())
                                            // condición al cargar de informar el numUnidades a 1
                                            || !item.getImpConcepto().equals(ele.getImpConcepto())) {

                                        // hay que eliminar si existiera el descuento asociado
                                        if (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()
                                                && (!item.getNumUnidades().equals(ele.getNumUnidades())
                                                        || !item.getImpConcepto().equals(ele.getImpConcepto()))) {
                                            referenciasDescuentoRel.add(indOrdenTipo3);
                                        }
                                        ele.setImpFacturable(ele.getNumUnidades() * ele.getImpConcepto());
                                        // si es de descuento actualiazamos val dto
                                        if (ele.getTipDto() != null && ele.getTipDto().intValue() == 1) {
                                            ele.setValDto(ele.getImpFacturable());
                                        }
                                        toUpd.add(ele);
                                    } else {
                                        otros.add(ele);
                                    }
                                }
                            }
                            break; // comprobamos que exista cada línae aunque se haya modificado.
                        }
                    }

                    if (!encontrado) {
                        toDel.add(item);
                        // hay que eliminar si existiera el descuento asociado
                        if (item.getTipConcepto().intValue() == TipoConcepto.CARGOS.getValue()) {
                            referenciasDescuentoRel.add(indOrdenTipo3);
                        }
                    } else {

                        if (impuestoBIBusiness.obtenerImpuestoConcepto(
                                new ImpuestoBIDTO(item.getCodConcepto()).setCodCatImpositivaObject(dto.getCatImpositiva().getId())
                                        .setCodZonaImpositivaObject(dto.getLocalidad().getProvinciaGEDTO().getId())) == null) {
                            if (seleccion != null) {
                                item.setImpConcepto(seleccion.getImpConcepto());
                                item.setImpFacturable(seleccion.getImpFacturable());
                                item.setNumUnidades(seleccion.getNumUnidades());
                            }
                            excentoImpuesto.add(item);
                        }

                    }

                } else {
                    if (item.getTipConcepto().intValue() == TipoConcepto.IMPUESTO.getValue()) {
                        mimpuestos.put(item.getCodConcepto(), item);
                    } else {
                        descu.add(item);
                    }
                }
            }
        }

        // Elim los descuentos asociados a un conepto modificado en cod, unidades o importe o bien eliminado
        if (referenciasDescuentoRel != null && !referenciasDescuentoRel.isEmpty()) {
            FacturaConceptoBIDTO descuento = null;
            boolean encontrado = false;
            for (Long idOrdenRel : referenciasDescuentoRel) {
                encontrado = false;
                if (descu != null && !descu.isEmpty()) {
                    for (FacturaConceptoBIDTO item : descu) {
                        if (encontrado = item.getIndOrdenrel() != null && item.getIndOrdenrel().equals(idOrdenRel)) {
                            descuento = item;
                            break;
                        }
                    }
                }
                if (encontrado) {
                    descu.remove(descuento);
                    toDel.add(descuento);
                }
            }

        }

        // limpiamos de los iva los concpetos a eliminar
        if (toDel != null && !toDel.isEmpty()) {
            for (FacturaConceptoBIDTO item : toDel) {
                for (Entry<Long, FacturaConceptoBIDTO> ele : mimpuestos.entrySet()) {
                    // eliminamos la relación si no la tiene no hacemos nada
                    ele.getValue().setTxtRelacion(StringUtils.replace(ele.getValue().getTxtRelacion(),
                            TOKEN_IMP + String.valueOf(item.getIndOrden()) + TOKEN_IMP, TOKEN_IMP));
                    ele.getValue().setTxtRelacion(
                            ele.getValue().getTxtRelacion().replaceFirst("(" + TOKEN_IMP + String.valueOf(item.getIndOrden()) + ")$", ""));
                }
            }
        }

        // si el impuesto está vacío a eliminar.
        if (!mimpuestos.isEmpty()) {

            List<Entry<Long, FacturaConceptoBIDTO>> itemToDelSet = new ArrayList<Entry<Long, FacturaConceptoBIDTO>>();
            for (Entry<Long, FacturaConceptoBIDTO> ele : mimpuestos.entrySet()) {
                if (StringUtils.isBlank(ele.getValue().getTxtRelacion())) {
                    itemToDelSet.add(ele);
                    toDel.add(ele.getValue());
                }
            }
            for (Entry<Long, FacturaConceptoBIDTO> entry : itemToDelSet) {
                // no se puede borrar dentro por jodemos el iterador
                mimpuestos.remove(entry.getKey());
            }
            itemToDelSet = null;
        }

        // preparamos los conceptos a crear, a tener encuentra si existe iva sino buscarlo y añadir el nuevo concepto.
        ConceptosBIDTO concepto = null;
        ImpuestoBIDTO impuesto = null;
        FacturaConceptoBIDTO fconcepto = null;

        for (FacturaConceptoBIDTO item : dto.getConceptos()) {
            if (item.getIndOrden() == null) {

                item.setIndOrden(++linea);

                item.setFactura(dto);
                item.setImpFacturable(item.getImpConcepto().doubleValue() * item.getNumUnidades().longValue());

                item.setCodTipllamada(0l);
                concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(item.getCodConcepto()));
                item.setTipConcepto(concepto.getTipConcepto()); // 3 o 2 dependiendo si es bonificacion o descuento.
                item.setCodProducto(
                        (concepto.getProducto() != null && concepto.getProducto().getId() != null) ? concepto.getProducto().getId().intValue()
                                : null);
                item.setCodAbonado(0l);
                item.setIndFacturable(1);
                item.setFecValor(new Date());
                item.setFecEfectividad(new Date());
                if (dto.getLocalidad() != null && dto.getLocalidad().getProvinciaGEDTO() != null) {
                    item.setCodProvincia(dto.getLocalidad().getProvinciaGEDTO().getId());
                } else {
                    item.setCodProvincia(null);
                }

                // impuesto.setCodZonaImpositiva(item.getCodZonaimpositiva() !=null ? item.getCodZonaimpositiva() : dto.getCatImpositiva() )
                impuesto = impuestoBIBusiness.obtenerImpuestoConcepto(new ImpuestoBIDTO(concepto.getId())
                        .setCodCatImpositivaObject(dto.getCatImpositiva().getId()).setCodZonaImpositivaObject(item.getCodProvincia()));

                if (impuesto != null) {
                    item.setCodZonaimpositiva(impuesto.getCodZonaImpositiva());
                    item.setCodGrpservicio(impuesto.getCodGRPServicio());
                } else {
                    List<GRPServicioConceptoDTO> grp = grpServicioConceptoBusiness
                            .find(new GRPServicioConceptoDTO().setIDConceptoObject(concepto.getId()).setSinFechaObject(Boolean.TRUE));
                    if (grp == null || grp.isEmpty()) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                "Falta grupo de servicios para el concepto: " + String.valueOf(concepto.getId()));
                    }
                    item.setCodGrpservicio(grp.get(0).getGrupoServicio().getId());
                    item.setCodZonaimpositiva(0l);
                    excentoImpuesto.add(item);
                }

                // Caso que sea un concepto de descuento.
                if (concepto.getTipConcepto().longValue() == TipoConcepto.DESCUENTO.getValue()) {
                    item.setFlagDto(1);
                    item.setValDto(item.getImpFacturable());
                    item.setNumUnidades(0d);
                } else {
                    item.setFlagDto(0);
                    item.setValDto(0d);
                    item.setPrcImpuesto(0d);
                }
                item.setFlagImpto(0);
                item.setTipImpuesto(0l);
                item.setPrcImpuesto(0d);
                item.setIndOrdenrel(0l);
                item.setIndFactura(1);
                item.setIndCobros(1);
                item.setIndContable(1);
                item.setCodConceptorel(0l);
                if (item.getOptCargos() == null || item.getOptCargos().intValue() < 0) {
                    item.setOptCargos(1); // referencia para q el proceso sepa quien lo crea
                }
                // cargo
                if (concepto.getIndDebe() != null && concepto.getIndDebe().intValue() == 1) {
                    item.setIndDebe(1);
                } else {
                    // Bonificacion
                    item.setIndDebe(0);
                }
                item.setOptServicios(0);
                item.setOptAbonos(0);
                item.setOptTrafico(0);
                item.setTxtRelacion(null);
                item.setFecDesde(null);
                item.setFecHasta(null);
                item.setFecSistema(new Date());

                if (impuesto != null) {
                    // Comprobamos si existe el iva, si no lo creamos
                    if (mimpuestos.containsKey(impuesto.getCodConcepto())) {
                        fconcepto = mimpuestos.get(impuesto.getCodConcepto());
                        fconcepto.setTxtRelacion(fconcepto.getTxtRelacion() + TOKEN_IMP + String.valueOf(item.getIndOrden()));
                    } else {
                        fconcepto = new FacturaConceptoBIDTO();
                        fconcepto.setFactura(dto);
                        fconcepto.setIndOrden(-1l); // le ponemos los id despues
                        fconcepto.setCodConcepto(impuesto.getCodConcepto());
                        fconcepto.setCodTipllamada(0l);
                        fconcepto.setTipConcepto(TipoConcepto.IMPUESTO.getValue());
                        concepto = conceptosBIBusiness.findById(new ConceptosBIDTO(impuesto.getCodConcepto()));
                        fconcepto.setDesConcepto(concepto.getName());
                        fconcepto.setCodProducto(
                                (concepto.getProducto() != null && concepto.getProducto().getId() != null) ? concepto.getProducto().getId().intValue()
                                        : null);
                        fconcepto.setImpConcepto(0.0);
                        fconcepto.setCodAbonado(0l);
                        fconcepto.setNumUnidades(0d);
                        fconcepto.setIndFacturable(1);
                        fconcepto.setFecValor(new Date());
                        fconcepto.setFecEfectividad(new Date());
                        fconcepto.setImpFacturable(item.getImpFacturable()); // será necesario actualizarlo despues en el calculo final
                        if (dto.getLocalidad() != null && dto.getLocalidad().getProvinciaGEDTO() != null) {
                            fconcepto.setCodProvincia(dto.getLocalidad().getProvinciaGEDTO().getId());
                        } else {
                            fconcepto.setCodProvincia(null);
                        }
                        fconcepto.setCodZonaimpositiva(impuesto.getCodZonaImpositiva());

                        List<GRPServicioConceptoDTO> lgrpcto = grpServicioConceptoBusiness
                                .find(new GRPServicioConceptoDTO().setIDConceptoObject(impuesto.getCodConcepto()).setSinFechaObject(Boolean.TRUE));
                        if (lgrpcto != null && !lgrpcto.isEmpty()) {
                            fconcepto.setCodGrpservicio(lgrpcto.get(0).getGrupoServicio().getId());
                        } else {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                    "No se pudo indentificar el grupo de servicio del impuesto: " + String.valueOf(impuesto.getCodImpuesto()));
                        }
                        fconcepto.setFlagDto(0);
                        fconcepto.setValDto(0d);
                        fconcepto.setFlagImpto(1);
                        fconcepto.setTipImpuesto(impuesto.getCodTipImpuesto());
                        fconcepto.setPrcImpuesto(impuesto.getNumPRCImpuesto());
                        fconcepto.setIndOrdenrel(0l);
                        fconcepto.setIndFactura(1);
                        fconcepto.setIndCobros(1);
                        fconcepto.setIndContable(1);
                        fconcepto.setCodConceptorel(0l);
                        fconcepto.setOptCargos(0);
                        fconcepto.setOptServicios(0);
                        fconcepto.setOptAbonos(0);
                        fconcepto.setOptTrafico(0);
                        fconcepto.setIndDebe(1);
                        fconcepto.setTxtRelacion(TOKEN_IMP + String.valueOf(item.getIndOrden()));
                        fconcepto.setFecDesde(null);
                        fconcepto.setFecHasta(null);
                        fconcepto.setFecSistema(new Date());
                        toCre.add(fconcepto);
                        mimpuestos.put(fconcepto.getCodConcepto(), fconcepto);
                    }
                }
                toCre.add(item);
            }
        }

        // Calculo de totales..
        BigDecimal neto = BigDecimal.ZERO;
        BigDecimal totalNeto = BigDecimal.ZERO;
        BigDecimal totalImpuesto = BigDecimal.ZERO;
        BigDecimal totalDescuento = BigDecimal.ZERO;

        String[] sorden = null;
        Long orden = null;
        boolean encontrado;
        FacturaConceptoBIDTO fconcep = null;
        for (Entry<Long, FacturaConceptoBIDTO> item : mimpuestos.entrySet()) {
            if (!StringUtils.isBlank(item.getValue().getTxtRelacion())) {
                sorden = item.getValue().getTxtRelacion().split(TOKEN_IMP);
                for (String so : sorden) {
                    if (!StringUtils.isBlank(so)) {
                        orden = Long.parseLong(so);
                        encontrado = false;

                        // buscar en los altas nuevas.
                        for (FacturaConceptoBIDTO fc : toCre) {
                            if (encontrado = orden.equals(fc.getIndOrden())) {
                                fconcep = fc;
                                break;
                            }
                        }

                        // buscar en los modificados
                        if (!encontrado) {
                            for (FacturaConceptoBIDTO fc : toUpd) {
                                if (encontrado = orden.equals(fc.getIndOrden())) {
                                    fconcep = fc;
                                    break;
                                }
                            }
                        }

                        // buscar en los no modificados
                        if (!encontrado) {
                            for (FacturaConceptoBIDTO fc : otros) {
                                if (encontrado = orden.equals(fc.getIndOrden())) {
                                    fconcep = fc;
                                    break;
                                }
                            }
                        }

                        if (encontrado) {
                            // suma
                            if (fconcep.getIndDebe() != null && fconcep.getIndDebe().intValue() == 1) {
                                neto = neto.add(new BigDecimal(fconcep.getImpFacturable()));
                            } else {
                                neto = neto.subtract(new BigDecimal(fconcep.getImpFacturable()));
                                totalDescuento = totalDescuento.add(new BigDecimal(fconcep.getImpFacturable()));
                            }
                        }
                    }
                }
                totalNeto = totalNeto.add(neto);
                // neto pasa a ser el porcentaje de impuesto, ya no lo necesitamos.
                neto = neto.multiply(new BigDecimal(item.getValue().getPrcImpuesto() / 100));
                item.getValue().setImpFacturable(neto.doubleValue());
                item.getValue().setImpConcepto(item.getValue().getImpFacturable());
                totalImpuesto = totalImpuesto.add(neto);
                neto = BigDecimal.ZERO;
            }
        }
        orden = null;
        sorden = null;
        fconcep = null;

        // BigDecimal totFactura = totalNeto.add(totalImpuesto);
        if (excentoImpuesto != null && !excentoImpuesto.isEmpty()) {
            for (FacturaConceptoBIDTO ele : excentoImpuesto) {
                if (ele.getIndDebe() != null && ele.getIndDebe().intValue() == 1) {
                    totalNeto = totalNeto.add(new BigDecimal(ele.getImpFacturable()));
                } else {
                    totalNeto = totalNeto.subtract(new BigDecimal(ele.getImpFacturable()));
                    totalDescuento = totalDescuento.add(new BigDecimal(ele.getImpFacturable()));
                }
            }
        }

        Double totFacturaViejo = dto.getTotFactura(); // almacenamos el valor de la factura viejo para verificar si tenemos que dejarla en cobros o
                                                      // quitarla
        dto.setTotNeto(totalNeto.setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        dto.setAcumIva(totalImpuesto.setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        dto.setTotFactura(dto.getTotNeto() + dto.getAcumIva());
        // dto.setTotFactura(totalNeto.add(totalImpuesto).setScale(2, RoundingMode.HALF_EVEN).doubleValue());
        dto.setTotPagar(dto.getTotFactura());

        // Sumamos los descuentos ya aplicados.
        if (descu != null && !descu.isEmpty()) {
            for (FacturaConceptoBIDTO d : descu) {
                totalDescuento = totalDescuento.add(new BigDecimal(d.getImpFacturable()));
            }
        }
        dto.setAcumDescuento(totalDescuento.setScale(2, RoundingMode.HALF_EVEN).doubleValue());

        if (!totFacturaViejo.equals(dto.getTotFactura())) {
            // si está en cobros la sacamos...
            // / 1 paso a cobros , 2 amortización deuda (abono)
            if (dto.getIndPacobros() != null && dto.getIndPacobros().intValue() > 0) {
                try {
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();
                    intro.setFactura(new FacturaBIDTO());
                    intro.getFactura().setId(dto.getId());
                    introCarteraCOBusiness.delete(intro);
                    intro = null;

                    CarteraCODTO cartera = new CarteraCODTO();
                    cartera.setFactura(new FacturaBIDTO());
                    cartera.getFactura().setId(dto.getId());
                    this.carteraCOBusiness.delete(cartera);
                    cartera = null;

                    CanceladoCODTO cancelado = new CanceladoCODTO();
                    cancelado.setNumFacInterno(dto.getId());
                    this.canceladoCOBusiness.delete(cancelado);
                    cancelado = null;
                    dto.setIndPacobros(0);
                } catch (RuleException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }

        } else {
            String titular = StringUtils.trim(dto.getName());
            if (!StringUtils.isBlank(dto.getTxtApellido())) {
                titular += " " + StringUtils.trim(dto.getTxtApellido());
            }
            if (!StringUtils.isBlank(dto.getTxtLastApellido())) {
                titular += " " + StringUtils.trim(dto.getTxtLastApellido());
            }
            introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).setNumFactura(dto.getNumFactura()));
            carteraCOBusiness.updateCambioFactura(new CarteraCODTO(dto.getId()).setNumFactura(dto.getNumFactura()).setTxtTitularObject(titular));
            canceladoCOBusiness
                    .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));
        }

        // eliminar conceptos
        if (toDel != null && !toDel.isEmpty()) {
            for (FacturaConceptoBIDTO item : toDel) {
                item.setFactura(dto);
                facturaConceptoBIBusiness.delete(item);
            }
        }

        // modificar conceptos
        if (toUpd != null && !toUpd.isEmpty()) {
            for (FacturaConceptoBIDTO item : toUpd) {
                facturaConceptoBIBusiness.modificarConcepto(item);
            }
        }

        long lineaBaseIva = linea;
        // crear conceptos. los creamos antes xsi creamos algun iva
        if (toCre != null && !toCre.isEmpty()) {
            for (FacturaConceptoBIDTO item : toCre) {
                if (item.getIndOrden().longValue() < 0) { // los impuestos van al final
                    item.setIndOrden(++linea);
                }
                facturaConceptoBIBusiness.create(item);
            }
        }

        // modificar iva
        if (mimpuestos != null && !mimpuestos.isEmpty()) {
            for (Entry<Long, FacturaConceptoBIDTO> item : mimpuestos.entrySet()) {
                if (item.getValue().getIndOrden() != null && item.getValue().getIndOrden() >= lineaBaseIva) {
                    item.getValue().setIndOrdenNuevo(item.getValue().getIndOrden());
                } else {
                    item.getValue().setIndOrdenNuevo(++linea);
                }
                facturaConceptoBIBusiness.modificarConcepto(item.getValue());
            }
        }

        // modificar
        try {
            if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() == 1) {
                dto.setIndPacontable(2);
            }
            if (dto.getIndLibroIva() != null && dto.getIndLibroIva().intValue() == EstadoIvaFactura.ENVIADO_SII.getValor()) {
                dto.setIndLibroIva(EstadoIvaFactura.MODIFICADO_SII.getValor());
            }
            dto.setIndModificada(1);
            doModify(dto);
        } catch (BusinessInternalException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR_FACTURA.name());
        logcc.setClase(FacturaBIBusiness.class);

        if (dto.getIndPacontable() != null && dto.getIndPacontable().intValue() == 2) {
            DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
            logcc.setDescription(" [" + String.valueOf(dto.getId()) + "] " + " - MODIFICACION DE FACTURA EN CONTABILIDAD. IMP_ANT/ IMP_ACT: "
                    + (totFacturaViejo != null ? df.format(totFacturaViejo) : null) + " / "
                    + (dto.getTotFactura() != null ? df.format(dto.getTotFactura()) : null));
        } else {
            DecimalFormat df = new DecimalFormat(DecimalNumberConverter.DEF_FORMATO);
            logcc.setDescription(" [" + String.valueOf(dto.getId()) + "] " + " -  IMP_ANT/ IMP_ACT: "
                    + (totFacturaViejo != null ? df.format(totFacturaViejo) : null) + " / "
                    + (dto.getTotFactura() != null ? df.format(dto.getTotFactura()) : null));
        }

        // detalle
        logcc.setTxtDetalle("<CPTOS_ANT>\n" + sbuild.toString() + "</CPTOS_ANT>");

        corig = facturaConceptoBIBusiness.find(new FacturaConceptoBIDTO(dto.getId()));
        sbuild = new StringBuilder();
        if (corig != null && !corig.isEmpty()) {
            for (FacturaConceptoBIDTO c : corig) {
                sbuild.append("{").append(toStringFacturaConceptos(c)).append("}\n");
                // sbuild.append("{").append(UtilsEnum.instance.toStringObject(c, false)).append("}\n");
            }
        }
        logcc.setTxtDetalle(logcc.getTxtDetalle() + "\n<CPTOS_ACT>\n" + sbuild.toString() + "</CPTOS_ACT>");
        sbuild = null;

        logCCBusiness.create(logcc);

    }

    private String toStringFacturaConceptos(FacturaConceptoBIDTO dto) {
        if (dto == null) {
            return "";
        }

        StringBuilder sbuild = new StringBuilder();
        // IND_ORDEN;COD_CONCEPTO;TIP_CONCEPTO;NUM_UNIDADES;IMP_CONCEPTO;IMP_FACTURABLE;IND_FACTURABLE;
        sbuild.append(String.valueOf(dto.getIndOrden())).append(";");
        sbuild.append(String.valueOf(dto.getCodConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getTipConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getNumUnidades())).append(";");
        sbuild.append(String.valueOf(dto.getImpConcepto())).append(";");
        sbuild.append(String.valueOf(dto.getImpFacturable())).append(";");

        // COD_TIPLLAMADA;FLAG_DTO;VAL_DTO;TIP_DTO;FLAG_IMPTO;TIP_IMPUESTO;
        sbuild.append(String.valueOf(dto.getCodTipllamada())).append(";");
        sbuild.append(String.valueOf(dto.getFlagDto())).append(";");
        sbuild.append(String.valueOf(dto.getValDto())).append(";");
        sbuild.append(String.valueOf(dto.getTipDto())).append(";");
        sbuild.append(String.valueOf(dto.getFlagImpto())).append(";");
        sbuild.append(String.valueOf(dto.getTipImpuesto())).append(";");

        // PRC_IMPUESTO;IND_ORDENREL;IND_FACTURA;IND_COBROS;IND_CONTABLE;COD_CONCEPTOREL;
        sbuild.append(String.valueOf(dto.getPrcImpuesto())).append(";");
        sbuild.append(String.valueOf(dto.getIndOrdenrel())).append(";");
        sbuild.append(String.valueOf(dto.getIndFactura())).append(";");
        sbuild.append(String.valueOf(dto.getIndCobros())).append(";");
        sbuild.append(String.valueOf(dto.getIndContable())).append(";");
        sbuild.append(String.valueOf(dto.getCodConceptorel())).append(";");

        // OPT_CARGOS;OPT_SERVICIOS;OPT_ABONOS;OPT_TRAFICO;IND_DEBE;TXT_RELACION;
        sbuild.append(String.valueOf(dto.getOptCargos())).append(";");
        sbuild.append(String.valueOf(dto.getOptServicios())).append(";");
        sbuild.append(String.valueOf(dto.getOptAbonos())).append(";");
        sbuild.append(String.valueOf(dto.getOptTrafico())).append(";");
        sbuild.append(String.valueOf(dto.getIndDebe())).append(";");
        sbuild.append(String.valueOf(dto.getTxtRelacion())).append(";");

        return sbuild.toString();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException {
        try {
            getDao().actualizarDatosFactura(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).setNumFactura(dto.getNumFactura()));
        carteraCOBusiness.updateCambioFactura(new CarteraCODTO(dto.getId()).setNumFactura(dto.getNumFactura())
                .setTxtTitularObject(StringUtils.trim(dto.getTxtNombre())
                        + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                        + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : "")));
        canceladoCOBusiness
                .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR_FACTURA.name());
        logcc.setClase(FacturaBIBusiness.class);
        logcc.setDescription("FACTURA [" + String.valueOf(dto.getId()) + "]");
        logCCBusiness.create(logcc);

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parmaetros");
        }
        try {
            return getDao().obtenerTipoDocumento(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findHeader(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteAbono(FacturaBIDTO dto) throws BusinessException, RuleException {
        if (dto == null || dto.getId() == null || dto.getTipDocum() == null || dto.getTotFactura() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos: revisar numfactinterno, tipdocum, total factura");
        }

        if (dto.getTipDocum() == TipoDocumentoEnum.ABONO.getId()) {
            // CASO 1: El abono no está en cobros.
            if (dto.getIndPacobros() == null || dto.getIndPacobros().intValue() == 0) {
                try {
                    facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                    facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                    doDelete(dto);
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                }
            } else {
                // CASO 2 : Abono en cobro, aquí se presentan varios casos..

                // Obtener registro de co_intro_cartera
                IntroCarteraCODTO abono = null;
                List<IntroCarteraCODTO> movimientos = introCarteraCOBusiness.find(new IntroCarteraCODTO(dto.getId()));
                if (movimientos != null && !movimientos.isEmpty()) {
                    if (movimientos.size() == 1) {
                        abono = movimientos.get(0);
                    } else {
                        for (IntroCarteraCODTO ele : movimientos) {
                            if (ele.getCodOrigenIntro() != null && ele.getCodOrigenIntro().longValue() == 1) {
                                abono = ele;
                            } else {
                                if (ele.getIndDesaplicado() == null || ele.getIndDesaplicado().longValue() != 1) {
                                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_ELIMINAR_ABONO_PAGO_PDTE,
                                            CodigoProcesoPagoEnum.inverser(ele.getCodOrigenIntro().intValue()).getName()));
                                }
                            }
                        }
                    }
                } else {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                            new Exception("No se encontró el paso a cobros: " + UtilsEnum.instance.toStringObject(dto)));
                }

                List<CanceladoCODTO> deudaCancelada = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(abono.getCodIntroCartera()));

                // CASO 2.1: El abono no ha cancelado ninguna factura.
                if (deudaCancelada == null || deudaCancelada.isEmpty()) {
                    CarteraCODTO c = new CarteraCODTO();
                    c.setId(abono.getCodIntroCartera());
                    carteraCOBusiness.deleteByIntroCartera(c);
                    c = null;
                    introCarteraCOBusiness.delete(abono);
                    facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                    facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                    try {
                        doDelete(dto);
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                    }

                } else {

                    // CASO 2.2: El abono ha canelado totalmente la factura sobre la que se hace.
                    if (dto.getTotFactura().equals(abono.getImpHaber()) && deudaCancelada.size() == 2) {
                        CanceladoCODTO pagoCancel = null;
                        CanceladoCODTO abCancel = deudaCancelada.get(0);
                        if (abCancel.getNumFacInterno().equals(dto.getId())) {
                            pagoCancel = deudaCancelada.get(1);
                        } else {
                            pagoCancel = abCancel;
                            abCancel = deudaCancelada.get(1);

                        }

                        IntroCarteraCODTO pasoAcobros = introCarteraCOBusiness
                                .findById(new IntroCarteraCODTO().setOBJCodIntroCartera(pagoCancel.getCodIntroCartera()));
                        CarteraCODTO cartera = null;

                        cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(pagoCancel.getCodIntroCartera()));
                        if (cartera != null && cartera.getId() != null) {
                            if (abono.getImpHaber() != null && abono.getImpHaber().doubleValue() > 0) {
                                if (cartera.getImpDebe() != null && cartera.getImpDebe().doubleValue() > 0) {
                                    // si hay debe el abono suma
                                    cartera.setImpDebe(cartera.getImpDebe() + abono.getImpHaber());
                                    cartera.setImpHaber(0d);
                                } else {
                                    // si hay haber el abono resta y hay que calcular
                                    double total = cartera.getImpHaber() - abono.getImpHaber();
                                    if (total > 0) {
                                        cartera.setImpHaber(total);
                                        cartera.setImpDebe(0d);
                                    } else {
                                        cartera.setImpDebe(Math.abs(total));
                                        cartera.setImpHaber(0d);
                                    }
                                }
                            } else {
                                // este caso solo se daría en caso de ser un abono sobre un la factura que saliera a devolver al cliente.
                                // si no hay haber hay debe

                                if (cartera.getImpHaber() != null && cartera.getImpHaber().doubleValue() > 0) {
                                    cartera.setImpDebe(cartera.getImpDebe() + abono.getImpDebe());
                                    cartera.setImpHaber(0d);
                                } else {
                                    double total = cartera.getImpDebe() - abono.getImpDebe();
                                    if (total > 0) {
                                        cartera.setImpDebe(total);
                                        cartera.setImpHaber(0d);
                                    } else {
                                        cartera.setImpDebe(0d);
                                        cartera.setImpHaber(Math.abs(total));
                                    }
                                }
                            }
                            cartera.setImpSaldo(null);
                            carteraCOBusiness.updateDevolucion(cartera);
                        } else {

                            cartera = new CarteraCODTO();

                            cartera.setId(pagoCancel.getCodIntroCartera());
                            cartera.setFactura(pasoAcobros.getFactura());

                            cartera.setCodAbonado(pasoAcobros.getCodAbonado());
                            cartera.setCodCentremi(pagoCancel.getCodCentremi());
                            cartera.setCodCliente(pasoAcobros.getCodCliente());
                            cartera.setCodConcepto(pagoCancel.getCodConcepto());
                            cartera.setFecAntiguedad(pasoAcobros.getFecIntro());
                            cartera.setFecGeneracion(new Date());
                            cartera.setFecVencimiento(new Date());
                            cartera.setFecEfectividad(new Date());
                            cartera.setImpDebe(pagoCancel.getImpDebe() != null ? pagoCancel.getImpDebe() : 0d);
                            cartera.setImpHaber(0d);
                            cartera.setImpSaldo(cartera.getImpDebe());
                            cartera.setIndFormapago(pasoAcobros.getIndFormapago());
                            cartera.setIndRemesaExpres(null);
                            cartera.setTipDocum(pasoAcobros.getTipDocum());
                            cartera.setTxtNumformatopago(pasoAcobros.getTxtNumformatopago());
                            cartera.setTxtTitular(StringUtils.trim(dto.getTxtNombre())
                                    + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                                    + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : ""));
                            carteraCOBusiness.create(cartera);
                        }

                        // LA BORRAMOS DE COBROS
                        carteraCOBusiness.delete(new CarteraCODTO(abono.getFactura().getId()));
                        introCarteraCOBusiness.delete(abono);
                        canceladoCOBusiness.delete(pagoCancel);
                        canceladoCOBusiness.delete(abCancel);

                        // LA BORRAMOS DE FACTURACIÓN
                        facturaAbonadoBIBusiness.delete(new FacturaAbonadoBIDTO(dto.getId()));
                        facturaConceptoBIBusiness.delete(new FacturaConceptoBIDTO(dto.getId()));
                        try {
                            doDelete(dto);
                        } catch (Exception ex) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                        }
                    }
                    // CASO 2.3: El abono no ha realizado una cancelación total de la factura sobre la que se hace o bien ha cancelado parcial/
                    // totalmente
                    // otra factura.
                    // --- no hacemos nada.
                }

            }

            LogCCDTO logDTO = new LogCCDTO();
            logDTO.setCodCliente(String.valueOf(dto.getCodCliente()));
            logDTO.setDescription("Factura [ " + String.valueOf(dto.getId()) + " ] [ABONO]");
            logDTO.setClase(this.getClass());
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name());
            logCCBusiness.create(logDTO);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean validarDescargaFactura(FacturaBIDTO dto) throws BusinessException {
        Long result = null;
        try {
            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 1125413452356L;

                @SuppressWarnings("unused")
                public final List<DomainDTO> getListadoDominio() {
                    return JSFUtils.instance.getUser().getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(f, dto);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            result = getDao().validarDescargaFactura(f);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return result != null && result.longValue() > 0;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        try {

            FacturaBIDTO f = new FacturaBIDTO() {
                private static final long serialVersionUID = 1125413452356L;

                @SuppressWarnings("unused")
                public final List<DomainDTO> getListadoDominio() {
                    return JSFUtils.instance.getUser().getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(f, dto);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            return getDao().findSearch(f);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerFacturaPorPeriodo(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * 
     * @param dto
     *            factura a modificar.
     * @param cliente
     *            cliente destino
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambioCliente(FacturaBIDTO factura, ClienteCCDTO cliente) throws BusinessException, RuleException {

        List<CanceladoCODTO> cancelado = canceladoCOBusiness.find(new CanceladoCODTO().setNumFacInternoObject(factura.getId()));
        if (cancelado == null || cancelado.isEmpty()) {
            List<CarteraCODTO> cartera = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(factura.getId())));
            if (cartera == null || cartera.isEmpty() || cartera.size() == 1) {
                if (cartera == null || cartera.isEmpty() || cartera.get(0).getImpSaldo().doubleValue() == factura.getTotFactura().doubleValue()) {
                    if (cartera != null && !cartera.isEmpty()) {
                        // Sacar de cobros.
                        try {
                            IntroCarteraCODTO intro = new IntroCarteraCODTO();
                            intro.setFactura(new FacturaBIDTO());
                            intro.getFactura().setId(factura.getId());
                            introCarteraCOBusiness.delete(intro);
                            intro = null;

                            this.carteraCOBusiness.delete(cartera.get(0));
                            cartera = null;
                        } catch (RuleException e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                        }
                    }

                    factura.setIndPacobros(0);
                    factura.setCodCliente(cliente.getId());

                    factura.setTxtNombre(cliente.getTxtNombre());
                    factura.setTxtApellido(cliente.getTxtApellido());
                    factura.setTxtLastApellido(cliente.getTxtLastApellido());
                    factura.setTxtIndfiscal(cliente.getTxtIndfiscal());
                    DireccionCCDTO direccion = null;
                    for (DireccionClienteCCDTO item : cliente.getDirecciones()) {
                        if (item.getDireccion().getTipoDireccion() != null && item.getDireccion().getTipoDireccion().getId() != null
                                && item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                            direccion = item.getDireccion();
                            break;
                        }
                    }

                    factura.setTxtPais(direccion.getLocalidad().getPaisGEDTO().getName());
                    factura.setTxtProvincia(direccion.getLocalidad().getProvinciaGEDTO().getName());
                    factura.setTxtLocalidad(direccion.getLocalidad().getName());
                    factura.setTxtCalle(direccion.getTxtFormatoCalle());
                    factura.setCodPostal(direccion.getCodPostal());
                    factura.setLocalidad(direccion.getLocalidad());

                    try {
                        getDao().actualizarCambioCliente(factura);

                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }

                } else {
                    // No se puede realizar el cambio de cliente, el importe de cartera no coincide con el total de la factura.
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_IMPORTE));
                }
            } else {
                // No se puede cambia de cliente la factura, hay más de un movimiento en cartera.
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_MOV));
            }
        } else {
            // No se puede cambiar una factura con un pago total o parcial
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_FACTURA_CAMBIO_CLIENTE_VAL_DEUDA_CANCELADA));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }
        try {
            getDao().actualizarPorDatosActuales(dto);

            introCarteraCOBusiness.updateCambioFactura(new IntroCarteraCODTO(dto.getId()).setNumFactura(dto.getNumFactura()));
            carteraCOBusiness.updateCambioFactura(new CarteraCODTO(dto).setTxtTitularObject(StringUtils.trim(dto.getTxtNombre())
                    + (!StringUtils.isBlank(dto.getTxtApellido()) ? " " + StringUtils.trim(dto.getTxtApellido()) : "")
                    + (!StringUtils.isBlank(dto.getTxtLastApellido()) ? " " + StringUtils.trim(dto.getTxtLastApellido()) : "")));
            canceladoCOBusiness
                    .updateCambioFactura(new CanceladoCODTO().setNumFacInternoObject(dto.getId()).setNumFactInternoObject(dto.getNumFactura()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getNumFactref() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros numref");
        }
        try {
            return getDao().obtenerAbonos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarPasoACobros(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros numref");
        }
        try {
            getDao().actualizarPasoACobros(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al actualizar fecha envio.");
        }
        try {
            getDao().actualizarFechaEnvio(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al actualizar fecha envio.");
        }
        try {
            getDao().actualizarB2BrouterInvoiceId(dto);
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().obtenerFacturaDelAbono(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * Pasa un abono a cobro al crearse. Se implementa para mantener la compatibilidad con la funcionalidad del binario. Si tiene activo
     * PASO_COBRO_AL_FACTURAR pasa a cobro automáticamente, en otro caso, si existe la factura origen en cartera y su importe es igual o mayor al del
     * abono se pasá a cobro y se amortiza.
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void pasoACobrosAbono(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_AL_FACTURAR);
            boolean pasoCobro = param != null && !StringUtils.isBlank(param.getValor()) && "1".equals(param.getValor());

            FacturaBIDTO abono = findHeader(dto);
            if (abono != null && abono.getTipDocum() != null && abono.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                // deuda factura origen
                CarteraCODTO deudaFacturaOrigen = null;

                List<CarteraCODTO> listaCartera = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(abono.getNumFactref())));
                if (listaCartera != null && !listaCartera.isEmpty() && listaCartera.size() == 1) {
                    deudaFacturaOrigen = listaCartera.get(0);
                }
                listaCartera = null;

                if (!pasoCobro && abono.getNumFactref() != null && deudaFacturaOrigen != null) {
                    pasoCobro = Math.abs(Math.round(deudaFacturaOrigen.getImpDebe() * Constantes.Redondeo.DOS_DECIMALES)) >= Math
                            .abs(Math.round(abono.getTotFactura() * Constantes.Redondeo.DOS_DECIMALES));
                }

                if (pasoCobro) {
                    moverFacturaACobros(abono, new Date());

                    if (deudaFacturaOrigen != null) {
                        CollectionsCODTO c = new CollectionsCODTO();
                        c.setCodCliente(deudaFacturaOrigen.getCodCliente());
                        c.setNumfactinterno(deudaFacturaOrigen.getFactura().getId());
                        c.setNumFact(deudaFacturaOrigen.getFactura().getNumFactura());
                        c.setTipDocum(deudaFacturaOrigen.getTipDocum());
                        c.setCodIntroCartera(deudaFacturaOrigen.getId());
                        c.setSoloAbonoFactura(Boolean.TRUE);
                        collectionCOBusiness.amortizar(c);
                    }

                    LogCCDTO logcc = new LogCCDTO();
                    logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
                    logcc.setCodAbonado(null);
                    logcc.setTxtOperacion(LogCCBusiness.OPERACION.PASO_COBRO_CREAR_ABONO.name());
                    logcc.setClase(FacturaBIBusiness.class);
                    logcc.setDescription("PASO A COBRO ABONO [" + String.valueOf(dto.getId()) + "]");
                    logCCBusiness.create(logcc);
                }
            }

        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void pasoACobros(FacturaBIDTO dto) throws BusinessException {
        this.pasoACobros(dto, new Date());
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void pasoACobros(FacturaBIDTO dto, Date fechaGeneracion) throws BusinessException {
        logger.info(String.format("Paso a cobro [ %s ] Inicio", String.valueOf(Thread.currentThread().getId())));
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        }

        try {
            if (dto.getId() != null) {
                logger.info(String.format("Paso a cobro [ %s ] Factura: %s ", String.valueOf(Thread.currentThread().getId()),
                        String.valueOf(dto.getId())));
                pasarFacturaACobros(getDao().findHeader(dto), fechaGeneracion);

                LogCCDTO logcc = new LogCCDTO();
                logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
                logcc.setCodAbonado(null);
                logcc.setTxtOperacion(LogCCBusiness.OPERACION.PASO_COBRO.name());
                logcc.setClase(FacturaBIBusiness.class);
                logcc.setDescription("PASO A COBRO FACTURA  [" + String.valueOf(dto.getId()) + "]");
                logCCBusiness.create(logcc);
            } else {
                logger.info(String.format("Paso a cobro [ %s ] Periodo: %s ", String.valueOf(Thread.currentThread().getId()),
                        String.valueOf(dto.getCodPeriodo())));
                if (dto.getCodPeriodo() != null) {
                    synchronized (getClass()) {
                        pasoACobrosCiclo(dto);
                    }
                }
            }
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (RuleException re) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
        }
        logger.info(String.format("Paso a cobro [ %s ] Fin", String.valueOf(Thread.currentThread().getId())));
    }

    /**
     * Pasa a cobro todas las facturas de un derminado ciclo.
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     * @throws BusinessException
     * @throws RuleException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    private void pasoACobrosCiclo(FacturaBIDTO dto) throws SQLException, GossanMapperException, BusinessException, RuleException {
        FacturaBIDTO filter = new FacturaBIDTO();
        filter.setIndPacobros(0);
        filter.setCodPeriodo(dto.getCodPeriodo());
        filter.setCodCliente(dto.getCodCliente());
        filter.setCodClienteDesde(dto.getCodClienteDesde());
        filter.setCodClienteHasta(dto.getCodClienteHasta());
        List<FacturaBIDTO> listadoFactura = getDao().obtenerFacturaPorPeriodo(filter);
        if (listadoFactura != null && !listadoFactura.isEmpty()) {
            for (FacturaBIDTO f : listadoFactura) {
                pasarFacturaACobros(f, new Date());
            }
        }

        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(String.valueOf(dto.getCodCliente()));
        logcc.setCodAbonado(null);
        logcc.setTxtOperacion(LogCCBusiness.OPERACION.PASO_COBRO.name());
        logcc.setClase(FacturaBIBusiness.class);
        logcc.setDescription("PASO A COBRO PERIODO [" + String.valueOf(dto.getCodPeriodo()) + "]");
        logCCBusiness.create(logcc);
    }

    /**
     * Pasa una factura a cobro. Crear el primer movimiento en co_intro_cartera en introduce la deuda en cartera.
     * 
     * @param factura
     * @return
     * @throws BusinessException
     */
    private CarteraCODTO moverFacturaACobros(FacturaBIDTO factura, Date fechaGeneracion) throws BusinessException {
        CarteraCODTO cartera = null;
        TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(factura.getTipDocum());
        if (tdoc.equals(TipoDocumentoEnum.INSTANTANEA) || tdoc.equals(TipoDocumentoEnum.CICLICA)
                || tdoc.equals(TipoDocumentoEnum.OTRA_LINEA_FACTURACION) || tdoc.equals(TipoDocumentoEnum.ABONO)) {
            try {
                IntroCarteraCODTO intro = null;
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PASO_COBRO_MODIFICA_TIPDOCUM);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    if (factura.getTipDocum() != null && factura.getTipDocum().longValue() == TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId()) {
                        factura.setTipDocum(TipoDocumentoEnum.CICLICA.getId());
                    }
                }
                param = null;

                intro = crearIntroCartera(factura);
                introCarteraCOBusiness.create(intro);
                cartera = carteraCOBusiness.create(crearCartera(intro, factura, fechaGeneracion));
                getDao().actualizarPasoACobros(factura);

                createMessagePasoACobros(factura);

            } catch (RuleException | SQLException | GossanMapperException ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Tipo no soportado");
        }
        return cartera;
    }

    /**
     * Geenra el movimiento de paso a cobro en co_intro_cartera, en la gestión de cobro trabajmos solo con dos decimales
     * 
     * @param factura
     * @return
     */
    private IntroCarteraCODTO crearIntroCartera(FacturaBIDTO factura) {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodAbonado(null);
        intro.setCodCabeceraCaja(null);
        intro.setCodCliente(factura.getCodCliente());
        intro.setCodIncidencia(null);
        intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PASO_COBROS.getId());
        intro.setCodRemesa(null);
        intro.setFactura(factura);
        intro.setFecDesaplicacion(null);
        intro.setFecIntro(new Date());
        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            intro.setImpDebe(0d);
            intro.setImpHaber(
                    (double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES) / Constantes.Redondeo.DOS_DECIMALES);
            intro.setImpImporte(intro.getImpHaber());
        } else {
            if (factura.getTotFactura() >= 0) {
                intro.setImpDebe((double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES)
                        / Constantes.Redondeo.DOS_DECIMALES);
                intro.setImpHaber(0d);
                intro.setImpImporte(intro.getImpDebe());
            } else {
                intro.setImpDebe(0d);
                intro.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES)
                        / Constantes.Redondeo.DOS_DECIMALES);
                intro.setImpImporte(intro.getImpHaber());
            }
        }
        intro.setIndContable(null);
        intro.setIndDesaplicado(0l);
        intro.setIndFormapago(factura.getIndFormapago());

        String nombre = "";
        if (!StringUtils.isBlank(factura.getTxtNombre())) {
            nombre = StringUtils.trim(factura.getTxtNombre());
        }
        if (!StringUtils.isBlank(factura.getTxtApellido())) {
            nombre = nombre + " " + StringUtils.trim(factura.getTxtApellido());
        }
        if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
            nombre = nombre + " " + StringUtils.trim(factura.getTxtLastApellido());
        }
        intro.setTxtTitular(nombre);
        intro.setIndRefinanciacion(0l);
        intro.setTipDocum(factura.getTipDocum());
        intro.setTxtFicheroConta(null);
        intro.setTxtNumformatopago(factura.getTxtNumformatopago());
        intro.setTxtObservaciones(null);
        //
        return intro;
    }

    /***
     * a partir de una factura y el paso a cobro genera la deuda.
     * 
     * @param item
     * @param factura
     * @return
     */
    private CarteraCODTO crearCartera(IntroCarteraCODTO item, FacturaBIDTO factura, Date fechaGeneracion) {
        CarteraCODTO cartera = new CarteraCODTO();

        cartera.setId(item.getCodIntroCartera());
        cartera.setCodCliente(factura.getCodCliente());
        cartera.setCodAbonado(null);
        cartera.setFactura(factura);
        cartera.setTipDocum(factura.getTipDocum());
        cartera.setCodCentremi(null);
        if (factura.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
            cartera.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber(
                    (double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES) / Constantes.Redondeo.DOS_DECIMALES);
            cartera.setImpSaldo(cartera.getImpHaber());
        } else {
            if (factura.getTotFactura() >= 0) {
                cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                cartera.setImpDebe((double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES)
                        / Constantes.Redondeo.DOS_DECIMALES);
                cartera.setImpHaber(0d);
                cartera.setImpSaldo(cartera.getImpDebe());
            } else {
                cartera.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
                cartera.setImpDebe(0d);
                cartera.setImpHaber((double) Math.round(Math.abs(factura.getTotFactura()) * Constantes.Redondeo.DOS_DECIMALES)
                        / Constantes.Redondeo.DOS_DECIMALES);
                cartera.setImpSaldo(cartera.getImpHaber());
            }
        }
        cartera.setFecEfectividad(new Date());
        cartera.setFecAntiguedad(new Date());
        cartera.setFecVencimiento(factura.getFecVencimiento());

        // GregorianCalendar gc = new GregorianCalendar();
        // gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
        cartera.setFecGeneracion(fechaGeneracion);

        cartera.setTxtTitular(item.getTxtTitular());
        if (StringUtils.isBlank(cartera.getTxtTitular())) {
            if (!StringUtils.isBlank(factura.getTxtNombre())) {
                cartera.setTxtTitular(StringUtils.trim(factura.getTxtNombre()));
            }
            if (!StringUtils.isBlank(factura.getTxtApellido())) {
                cartera.setTxtTitular(cartera.getTxtTitular() + " " + StringUtils.trim(factura.getTxtApellido()));
            }
            if (!StringUtils.isBlank(factura.getTxtLastApellido())) {
                cartera.setTxtTitular(cartera.getTxtTitular() + " " + StringUtils.trim(factura.getTxtLastApellido()));
            }
        }

        cartera.setIndFormapago(factura.getIndFormapago());
        cartera.setTxtNumformatopago(factura.getTxtNumformatopago());

        return cartera;
    }

    /**
     * Pasa una factura a cobro. Si no es un abono y se ha configurado la factura se pagará automáticamente, si no se paga se intenta amortizar.
     * 
     * @param factura
     * @throws BusinessException
     */
    private void pasarFacturaACobros(FacturaBIDTO factura, Date fechaGeneracion) throws BusinessException {
        TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(factura.getTipDocum());

        if ((factura.getIndPacobros() == null || factura.getIndPacobros().intValue() < 1)
                && (tdoc.equals(TipoDocumentoEnum.INSTANTANEA) || tdoc.equals(TipoDocumentoEnum.CICLICA)
                        || tdoc.equals(TipoDocumentoEnum.OTRA_LINEA_FACTURACION) || tdoc.equals(TipoDocumentoEnum.ABONO))) {
            try {
                CarteraCODTO cartera = moverFacturaACobros(factura, fechaGeneracion);
                // no abono
                if (!tdoc.equals(TipoDocumentoEnum.ABONO)) {

                    boolean pagoCobrado = false;
                    List<DatosGeneralesCODTO> list = datosGeneralesCOBusiness.findAll(null);
                    if (list != null && !list.isEmpty() && list.get(0).getIndPagoManualCobrado() != null
                            && list.get(0).getIndPagoManualCobrado().intValue() == 1 && factura.getIndFormapago() != null) {
                        FormaPagoCODTO fpago = formaPagoCOBusiness.findById(new FormaPagoCODTO(factura.getIndFormapago()));

                        if (fpago.getIndPagoCobrado() != null && fpago.getIndPagoCobrado().intValue() == 1 && fpago.getCodN19() != null
                                && fpago.getCodN19() == 0) {
                            pagoCobrado = true;

                            Double importePago;
                            if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                                importePago = Math.abs(cartera.getImpHaber()) * -1;
                            } else {
                                importePago = cartera.getImpDebe();
                            }

                            pasarFacturaACobrosPago(cartera.getId(), //
                                    cartera.getCodCliente(), //
                                    cartera.getIndFormapago(), //
                                    cartera.getTxtNumformatopago(), //
                                    cartera.getTipDocum(), //
                                    importePago, //
                                    cartera.getFactura(), //
                                    CodigoProcesoPagoEnum.PAGO_MANUAL);
                        }
                    }

                    if (!pagoCobrado) {
                        ParamGSDTO paramSubvencionSerie = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SUBVENCION_COD_SERIE);
                        ParamGSDTO paramSubvencionSerieMetodoPagoPasoCobroPago = paramGSBusiness
                                .obtenerParametro(FinalParamGSEnum.SUBVENCION_METODO_PAGO_PASO_COBRO_PAGO);

                        if (paramSubvencionSerie != null //
                                && paramSubvencionSerieMetodoPagoPasoCobroPago != null //
                                && cartera.getFactura() != null//
                                && cartera.getFactura().getNumSerieBIDTO() != null//
                                && cartera.getFactura().getNumSerieBIDTO().getId() != null//
                                && cartera.getFactura().getNumSerieBIDTO().getId() == Long.parseLong(paramSubvencionSerie.getValor())) {

                            Double importePago;
                            if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                                importePago = cartera.getFactura().getTotNeto() * -1;
                            } else {
                                importePago = cartera.getFactura().getTotNeto();
                            }

                            pasarFacturaACobrosPago(cartera.getId(), //
                                    cartera.getCodCliente(), //
                                    cartera.getIndFormapago(), //
                                    cartera.getTxtNumformatopago(), //
                                    cartera.getTipDocum(), //
                                    importePago, //
                                    cartera.getFactura(), //
                                    CodigoProcesoPagoEnum.inverser(Integer.parseInt(paramSubvencionSerieMetodoPagoPasoCobroPago.getValor())));
                        }

                        BonoSocial bonoSocial = bonoSocialBIBusiness.getBonoSocial(cartera.getCodCliente());
                        if (tdoc.equals(TipoDocumentoEnum.CICLICA) && bonoSocial != null
                                && bonoSocial.esAplicable(new RangoFechas(factura.getFecVencimiento(), factura.getFecVencimiento()))) {
                            pasarFacturaACobrosPago(cartera.getId(), //
                                    cartera.getCodCliente(), //
                                    cartera.getIndFormapago(), //
                                    cartera.getTxtNumformatopago(), //
                                    cartera.getTipDocum(), //
                                    bonoSocial.calculaImporteSobreTotalAPagar(factura.getTotPagar()), //
                                    cartera.getFactura(), //
                                    bonoSocial.getCodigoProcesoPago());
                        }

                        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DESACTIVAR_AMORTIZACION_EN_PAGO_MANUAL);
                        if (param == null || !StringUtils.equals("1", param.getValor())) {
                            CollectionsCODTO c = new CollectionsCODTO();
                            c.setCodCliente(cartera.getCodCliente());
                            c.setNumfactinterno(cartera.getFactura().getId());
                            c.setNumFact(cartera.getFactura().getNumFactura());
                            c.setTipDocum(factura.getTipDocum());
                            c.setCodIntroCartera(cartera.getId());
                            collectionCOBusiness.amortizar(c);
                        }
                    }
                }
            } catch (BonoSocialException | RuleException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }

        }

    }

    private void pasarFacturaACobrosPago(Long codCartera, Long codCliente, Long indFormaPago, String txtNumformatopago, Long codTipDocum,
            Double importe, FacturaBIDTO factura, CodigoProcesoPagoEnum codigoProcesoPago) throws BusinessException, RuleException {
        CollectionsCODTO c = new CollectionsCODTO();
        c.setCodCliente(codCliente);
        c.setCodFormaPago(indFormaPago);
        c.setTxtFormaPago(txtNumformatopago);
        if (factura != null) {
            c.setNumfactinterno(factura.getId());
            c.setNumFact(factura.getNumFactura());
        }
        c.setCodtipdocum(codTipDocum != null ? codTipDocum.intValue() : null);
        c.setImporte(importe);
        c.setFecCargo(new Date());
        c.setFecIntro(new Date());
        c.setRealizaPago(3);
        c.setCodProceso(codigoProcesoPago.getId());
        c.setCodIntroCartera(codCartera);

        GosUser gosUser = JSFUtils.instance.getUser();
        Long codCabeceraCaja = null;
        if (gosUser != null && !StringUtils.isBlank(gosUser.getUsername())) {
            CajasUsuariosCODTO filtro = new CajasUsuariosCODTO();
            filtro.setTxtUsuario(gosUser.getUsername());
            List<CajasUsuariosCODTO> ilist = cajasUsuariosCOBusiness.find(filtro);
            filtro = null;
            if (ilist != null && !ilist.isEmpty()) {
                CabecerasCajaCODTO cabecera = new CabecerasCajaCODTO();
                cabecera.setCaja(new CajasCODTO(ilist.get(0).getCodCaja()));
                cabecera.setActiva(true);
                List<CabecerasCajaCODTO> clist = cabecerasCajaCOBusiness.find(cabecera);
                if (clist != null && !clist.isEmpty()) {
                    codCabeceraCaja = clist.get(0).getId();
                } else {
                    codCabeceraCaja = null;
                }
            }
        }

        c.setCodCabeceraCaja(codCabeceraCaja);

        collectionCOBusiness.vfnPagos(c);
    }

    @Override
    public List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecEmisionDesde() == null || dto.getFecEmisionHasta() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros numref");
        }
        try {
            return getDao().facturasFormatoM340(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws BusinessException {
        if (dto == null || dto.getFecEmisionDesde() == null || dto.getFecEmisionHasta() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros numref");
        }
        try {
            getDao().actualizarFacturasFormatoM340(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().facturasFormatoSII(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long totalFacturasFormatoSII(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().totalFacturasFormatoSII(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int actualizarFacturasLibroIva(FacturaBIDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().actualizarFacturasLibroIva(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws BusinessException {
        try {
            return getDao().totalesFacturas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean facturacionCiclica(FacturaBIDTO factura, boolean simulacion) throws BusinessException {
        synchronized (getClass()) {
            if (!isActiveProcFacturacion() && !isActiveProcCobro())
                return facturacionCiclicaMultiProceso(factura, simulacion);
            else
                return false;
        }
    }

    public boolean isActiveProcFacturacion() {
        synchronized (lockProcesosFacturacionActivos) {
            return PROCESO_FACTURACION_ON;
        }
    }

    public boolean isActiveProcCobro() {
        synchronized (lockProcesosPasoCobrosActivos) {
            return PROCESO_PASO_COBROS_ON;
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean facturacionCiclicaMultiProceso(FacturaBIDTO factura, boolean simulacion) throws BusinessException {
        int error = -1;
        String params = "";

        procesoFacturacionON();

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE_SIM)
                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE)) {
            simulacion = true;
        }

        List<String> list = paramsFacturador(factura, simulacion);
        params = list.toString();
        try {
            error = sshBusiness.ejecutarComando(FinalParamGSEnum.BI_CLIENTESTART, list.toArray(new String[list.size()]));
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } finally {
            procesoFacturacionOFF();
        }

        try {
            procesoPasoCobrosON();

            logFacturacion(factura.getNomUsuarora(), simulacion, params);

            if (!simulacion && factura.getIndPacobros() != null && factura.getIndPacobros().intValue() == 1 && factura.getCodPeriodo() != null) {
                pasoACobrosCiclo(factura);
            }
        } catch (SQLException | GossanMapperException | RuleException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        } finally {
            procesoPasoCobrosOFF();
        }

        // error=0 no hay error, otro valor error en la ejecución del proceso.
        return error == 0;
    }

    private List<String> paramsFacturador(FacturaBIDTO factura, boolean simulacion) {
        List<String> list = new ArrayList<>();
        list.add("-f" + factura.getCodPeriodo());

        if (factura.getCodCliente() != null) {
            list.add("-c" + factura.getCodCliente());
        } else {

            if (factura.getCodClienteDesde() != null //
                    && factura.getCodClienteHasta() != null //
                    && factura.getCodClienteDesde().equals(factura.getCodClienteHasta())) {

                list.add("-c" + factura.getCodClienteDesde());
            } else {
                if (factura.getCodClienteDesde() != null) {
                    list.add("-d" + factura.getCodClienteDesde());
                }

                if (factura.getCodClienteHasta() != null) {
                    list.add("-h" + factura.getCodClienteHasta());
                }
            }
        }

        if (factura.getIndFormapago() != null) {
            list.add("-o" + factura.getIndFormapago());
        }

        if (simulacion) {
            list.add("-s1");
        }

        if (factura.getFecEmision() != null) {
            // YYYYMMDD
            list.add("-e " + (new SimpleDateFormat("yyyyMMdd")).format(factura.getFecEmision()));
        }

        if (factura.getNumSerieBIDTO() != null && factura.getNumSerieBIDTO().getId() != null) {
            list.add("-r" + factura.getNumSerieBIDTO().getId());
        }

        if (factura.getCodClienteFacturaGsParam() != null) {
            list.add("-w" + factura.getCodClienteFacturaGsParam());
        }

        return list;
    }

    private void logFacturacion(String nomUsuarora, boolean simulacion, String params) throws BusinessException, RuleException {
        LogCCDTO logcc = new LogCCDTO();
        logcc.setCodCliente(null);
        logcc.setCodAbonado(null);
        logcc.setTxtUsuario(nomUsuarora);
        if (simulacion) {
            logcc.setTxtOperacion(LogCCBusiness.OPERACION.FACTURACION_SIMULACION.name());
            logcc.setDescription("FACTURACION_SIMULACION [" + params + "]");
        } else {
            logcc.setTxtOperacion(LogCCBusiness.OPERACION.FACTURACION.name());
            logcc.setDescription("FACTURACION [" + params + "]");
        }
        logcc.setClase(FacturaBIBusiness.class);
        logCCBusiness.create(logcc);
    }

    private void procesoFacturacionON() {
        synchronized (lockProcesosFacturacionActivos) {
            if (procesosFacturacionActivos == 0)
                PROCESO_FACTURACION_ON = true;

            procesosFacturacionActivos++;
        }
    }

    private void procesoFacturacionOFF() {
        synchronized (lockProcesosFacturacionActivos) {
            procesosFacturacionActivos--;

            if (procesosFacturacionActivos == 0)
                PROCESO_FACTURACION_ON = false;
        }
    }

    private void procesoPasoCobrosON() {
        synchronized (lockProcesosPasoCobrosActivos) {
            if (procesosPasoCobrosActivos == 0)
                PROCESO_PASO_COBROS_ON = true;

            procesosPasoCobrosActivos++;
        }
    }

    private void procesoPasoCobrosOFF() {
        synchronized (lockProcesosPasoCobrosActivos) {
            procesosPasoCobrosActivos--;

            if (procesosPasoCobrosActivos == 0)
                PROCESO_PASO_COBROS_ON = false;
        }
    }

    private void createMessagePasoACobros(FacturaBIDTO factura) throws BusinessException, RuleException {
        try {
            TipoDocumentoEnum tdoc = TipoDocumentoEnum.inverse(factura.getTipDocum());
            boolean create;
            ParamGSDTO param;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREATE_MESSAGE_PASO_A_COBROS_ALL_TIPO_DOCUMENTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                create = true;
            } else {
                // Alfredo comenta que sólo notifiquemos los pasos a cobros de las facturas inmediatas o abonos
                create = tdoc.equals(TipoDocumentoEnum.INSTANTANEA) || tdoc.equals(TipoDocumentoEnum.ABONO);
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePasoACobrosDTO messagePasoACobrosManual = new MessagePasoACobrosDTO();
                messagePasoACobrosManual.setCodEjecucion(0);
                messagePasoACobrosManual.setNumFactInterno(factura.getId());

                messageMQBusiness.create(
                        new MessageMQDTO(mapper.writeValueAsString(messagePasoACobrosManual), new QueueMQDTO(ConstantesMQ.Queues.PASO_A_COBROS)));
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the facturaAbonadoBIBusiness
     */
    public IFacturaAbonadoBIBusiness getFacturaAbonadoBIBusiness() {
        return facturaAbonadoBIBusiness;
    }

    /**
     * @param facturaAbonadoBIBusiness
     *            the facturaAbonadoBIBusiness to set
     */
    public void setFacturaAbonadoBIBusiness(IFacturaAbonadoBIBusiness facturaAbonadoBIBusiness) {
        this.facturaAbonadoBIBusiness = facturaAbonadoBIBusiness;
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
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the canceladoCOBusiness
     */
    public ICanceladoCOBusiness getCanceladoCOBusiness() {
        return canceladoCOBusiness;
    }

    /**
     * @param canceladoCOBusiness
     *            the canceladoCOBusiness to set
     */
    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    /**
     * @return the acumuladoRABusiness
     */
    public IAcumuladoRABusiness getAcumuladoRABusiness() {
        return acumuladoRABusiness;
    }

    /**
     * @param acumuladoRABusiness
     *            the acumuladoRABusiness to set
     */
    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    /**
     * @return the cargosBIBusiness
     */
    public ICargosBIBusiness getCargosBIBusiness() {
        return cargosBIBusiness;
    }

    /**
     * @param cargosBIBusiness
     *            the cargosBIBusiness to set
     */
    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    /**
     * @return the abonadosBIBusiness
     */
    public IAbonadosBIBusiness getAbonadosBIBusiness() {
        return abonadosBIBusiness;
    }

    /**
     * @param abonadosBIBusiness
     *            the abonadosBIBusiness to set
     */
    public void setAbonadosBIBusiness(IAbonadosBIBusiness abonadosBIBusiness) {
        this.abonadosBIBusiness = abonadosBIBusiness;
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
     * @return the conceptosBIBusiness
     */
    public IConceptosBIBusiness getConceptosBIBusiness() {
        return conceptosBIBusiness;
    }

    /**
     * @param conceptosBIBusiness
     *            the conceptosBIBusiness to set
     */
    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    /**
     * @return the impuestoBIBusiness
     */
    public IImpuestoBIBusiness getImpuestoBIBusiness() {
        return impuestoBIBusiness;
    }

    /**
     * @param impuestoBIBusiness
     *            the impuestoBIBusiness to set
     */
    public void setImpuestoBIBusiness(IImpuestoBIBusiness impuestoBIBusiness) {
        this.impuestoBIBusiness = impuestoBIBusiness;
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
     * @return the formaPagoCOBusiness
     */
    public final IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    /**
     * @param formaPagoCOBusiness
     *            the formaPagoCOBusiness to set
     */
    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    /**
     * @return the cabecerasCajaCOBusiness
     */
    public final ICabecerasCajaCOBusiness getCabecerasCajaCOBusiness() {
        return cabecerasCajaCOBusiness;
    }

    /**
     * @param cabecerasCajaCOBusiness
     *            the cabecerasCajaCOBusiness to set
     */
    public final void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    /**
     * @return the cajasUsuariosCOBusiness
     */
    public final ICajasUsuariosCOBusiness getCajasUsuariosCOBusiness() {
        return cajasUsuariosCOBusiness;
    }

    /**
     * @param cajasUsuariosCOBusiness
     *            the cajasUsuariosCOBusiness to set
     */
    public final void setCajasUsuariosCOBusiness(ICajasUsuariosCOBusiness cajasUsuariosCOBusiness) {
        this.cajasUsuariosCOBusiness = cajasUsuariosCOBusiness;
    }

    /**
     * @return the datosGeneralesCOBusiness
     */
    public final IDatosGeneralesCOBusiness getDatosGeneralesCOBusiness() {
        return datosGeneralesCOBusiness;
    }

    /**
     * @param datosGeneralesCOBusiness
     *            the datosGeneralesCOBusiness to set
     */
    public final void setDatosGeneralesCOBusiness(IDatosGeneralesCOBusiness datosGeneralesCOBusiness) {
        this.datosGeneralesCOBusiness = datosGeneralesCOBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IGRPServicioConceptoBusiness getGrpServicioConceptoBusiness() {
        return grpServicioConceptoBusiness;
    }

    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

    public IProcessBusiness getProcessBusiness() {
        return processBusiness;
    }

    public void setProcessBusiness(IProcessBusiness processBusiness) {
        this.processBusiness = processBusiness;
    }

    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public IBonoSocialBIBusiness getBonoSocialBIBusiness() {
        return bonoSocialBIBusiness;
    }

    public void setBonoSocialBIBusiness(IBonoSocialBIBusiness bonoSocialBIBusiness) {
        this.bonoSocialBIBusiness = bonoSocialBIBusiness;
    }

}