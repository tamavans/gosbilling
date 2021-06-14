package es.gossan.gosbilling.comercial.mk.business;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.bean.ConceptoCobroEnum;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioBIDTO;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.comercial.mk.mapper.ServiciosMKMapper;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IDatosGeneralesBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.DatosGeneralesBIDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ServiciosMKBusiness extends AdapterBasicBusiness<ServiciosMKDTO, ServiciosMKMapper> implements IServiciosMKBusiness {

    private static final Logger logger = Logger.getLogger(ServiciosMKBusiness.class);

    private static final String TOKEN_MONTH = "%MONTH%";
    private static final String TOKEN_MONTH3 = "%MONTH3%";
    private static final String TOKEN_TXT_TERMINAL = "%TXT_TERMINAL%";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2475513908939583331L;

    private IConceptosBIBusiness conceptosBIBusiness;
    // private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;
    private IParamGSBusiness paramGSBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ServiciosMKDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        DatosGeneralesBIDTO datosGenerales = null;

        validarYLimpiarDatosObl(dto);

        // obtener datos generales
        datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();

        // crear los cuatro conceptos
        crearConceptos(dto, datosGenerales);

        Long codCtacontable = null;
        if (dto.getCodCtacontable() != null) {
            codCtacontable = dto.getCodCtacontable();
        } else {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CTA_CONTABLE_DEFECTO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    codCtacontable = Long.parseLong(param.getValor());
                } catch (Exception ex) {
                    codCtacontable = null;
                    logger.warn(ex.getMessage());
                }
            }
        }
        // crear los cuatro conceptos.
        dto.getConceptoCargo().setCodCtacontable(codCtacontable);
        conceptosBIBusiness.create(dto.getConceptoCargo());

        dto.getConceptoCargoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoCargoDevolucion().setCodCtacontable(codCtacontable);

        dto.getConceptoDescuento().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuento().setCodCtacontable(codCtacontable);

        dto.getConceptoDescuentoDevolucion().setCodConceptoOrig(dto.getConceptoCargo().getId());
        dto.getConceptoDescuentoDevolucion().setCodCtacontable(codCtacontable);

        conceptosBIBusiness.create(dto.getConceptoCargoDevolucion());
        conceptosBIBusiness.create(dto.getConceptoDescuento());
        conceptosBIBusiness.create(dto.getConceptoDescuentoDevolucion());

        // GRPServicioConceptoDTO servicioConcepto = new GRPServicioConceptoDTO();
        //
        // // cargo
        // servicioConcepto.setConcepto(dto.getConceptoCargo());
        // servicioConcepto.setCodSec(1l);
        // servicioConcepto.setGrupoServicio(new GRPServicioBIDTO());
        // servicioConcepto.getGrupoServicio().setId(dto.getCodGrupoServicio());
        // servicioConcepto.setFecDesde(dto.getFecDesde());
        // servicioConcepto.setFecHasta(dto.getFecHasta());
        // grpServicioConceptoBusiness.create(servicioConcepto);
        //
        // // Devolucion cargo
        // servicioConcepto = new GRPServicioConceptoDTO();
        // servicioConcepto.setConcepto(dto.getConceptoCargoDevolucion());
        // servicioConcepto.setCodSec(1l);
        // servicioConcepto.setGrupoServicio(new GRPServicioBIDTO());
        // servicioConcepto.getGrupoServicio().setId(dto.getCodGrupoServicio());
        // servicioConcepto.setFecDesde(dto.getFecDesde());
        // servicioConcepto.setFecHasta(dto.getFecHasta());
        // grpServicioConceptoBusiness.create(servicioConcepto);
        //
        // // descuento
        // servicioConcepto = new GRPServicioConceptoDTO();
        // servicioConcepto.setConcepto(dto.getConceptoDescuento());
        // servicioConcepto.setCodSec(1l);
        // servicioConcepto.setGrupoServicio(new GRPServicioBIDTO());
        // servicioConcepto.getGrupoServicio().setId(dto.getCodGrupoServicio());
        // servicioConcepto.setFecDesde(dto.getFecDesde());
        // servicioConcepto.setFecHasta(dto.getFecHasta());
        // grpServicioConceptoBusiness.create(servicioConcepto);
        //
        // // devolucion descuento
        // servicioConcepto = new GRPServicioConceptoDTO();
        // servicioConcepto.setConcepto(dto.getConceptoDescuentoDevolucion());
        // servicioConcepto.setCodSec(1l);
        // servicioConcepto.setGrupoServicio(new GRPServicioBIDTO());
        // servicioConcepto.getGrupoServicio().setId(dto.getCodGrupoServicio());
        // servicioConcepto.setFecDesde(dto.getFecDesde());
        // servicioConcepto.setFecHasta(dto.getFecHasta());
        // grpServicioConceptoBusiness.create(servicioConcepto);

        dto.setIndProvisonable(0);
        // dto.setIndActivo(1);

        if (dto.getIndVisibleFactura() == null) {
            dto.setIndVisibleFactura(0);
        }
    }

    @Override
    protected void beforeModify(ServiciosMKDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validarYLimpiarDatosObl(dto);
        if (dto.getIndVisibleFactura() == null) {
            dto.setIndVisibleFactura(0);
        }
    }

    @Override
    protected void afterModify(ServiciosMKDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        // dto.getIndFacturacion()

        boolean modificado = false;

        for (ConceptosBIDTO concepto : Arrays.asList(dto.getConceptoCargo(), dto.getConceptoDescuento(), dto.getConceptoCargoDevolucion(),
                dto.getConceptoDescuentoDevolucion())) {
            modificado = false;

            boolean actualizarNombres = !StringUtils.isBlank(dto.getOldName())
                    && !StringUtils.equalsIgnoreCase(dto.getName().trim(), dto.getOldName().trim());
            if (concepto != null && concepto.getId() != null) {
                concepto = conceptosBIBusiness.findById(concepto);

                if (dto.getCodCtacontable() != null && dto.getCodCtacontable().longValue() > 0) {
                    concepto.setCodCtacontable(dto.getCodCtacontable());
                    modificado = true;
                }

                if (dto.getIndAdelantado() != null
                        && (concepto.getIndAdelantado() == null || !dto.getIndAdelantado().equals(concepto.getIndAdelantado().intValue()))) {
                    concepto.setIndAdelantado(dto.getIndAdelantado().longValue());
                    modificado = true;
                }

                if (dto.getIndFacturacion() != null && dto.getIndFacturacion().intValue() == 1) {
                    if (Boolean.TRUE.equals(dto.getAnadirEtiquetaMes())) {
                        if (!StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                            concepto.setName(concepto.getName().trim() + " " + TOKEN_MONTH);
                            modificado = true;
                        }
                    } else {
                        if (StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                            concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH, StringUtils.EMPTY).trim());
                            modificado = true;
                        }
                    }

                    if (Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes())) {
                        if (!StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                            concepto.setName(concepto.getName().trim() + " " + TOKEN_MONTH3);
                            modificado = true;
                        }
                    } else {
                        if (StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                            concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH3, StringUtils.EMPTY).trim());
                            modificado = true;
                        }
                    }
                } else {
                    // eliminamos la etiqueta
                    if (StringUtils.contains(concepto.getName(), TOKEN_MONTH)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH, StringUtils.EMPTY).trim());
                        modificado = true;
                    }

                    // eliminamos la etiqueta
                    if (StringUtils.contains(concepto.getName(), TOKEN_MONTH3)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_MONTH3, StringUtils.EMPTY).trim());
                        modificado = true;
                    }
                }

                if (Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado())) {
                    if (!StringUtils.contains(concepto.getName(), TOKEN_TXT_TERMINAL)) {
                        concepto.setName(concepto.getName().trim() + " " + TOKEN_TXT_TERMINAL);
                        modificado = true;
                    }
                } else {
                    if (StringUtils.contains(concepto.getName(), TOKEN_TXT_TERMINAL)) {
                        concepto.setName(StringUtils.replace(concepto.getName(), TOKEN_TXT_TERMINAL, StringUtils.EMPTY).trim());
                        modificado = true;
                    }
                }

                if (actualizarNombres && StringUtils.containsIgnoreCase(concepto.getName(), dto.getOldName())) {
                    concepto.setName(StringUtils.replaceOnce(concepto.getName(), dto.getOldName().trim(), dto.getName().trim()).trim());
                    modificado = true;
                }

                if (modificado) {
                    conceptosBIBusiness.actualizarPorServicio(concepto);
                }
            }

            if (dto.getProducto() != null && dto.getProducto().getId() != null
                    && (concepto.getProducto() == null || !dto.getProducto().getId().equals(concepto.getProducto().getId()))) {
                concepto.setProducto(dto.getProducto());
                conceptosBIBusiness.actualizarProducto(concepto);
            }
        }
    }

    /**
     * @param dto
     * @throws RuleException
     */
    private void validarYLimpiarDatosObl(ServiciosMKDTO dto) throws RuleException {
        if (dto == null || StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_NOMBRE));
        }

        if (dto.getProducto() == null || dto.getProducto().getId() == null || dto.getProducto().getId() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_PRODUCTO));
        }

        if (dto.getFecDesde() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_FIELD_FEC_DESDE));
        }

        dto.setName(StringUtils.trim(dto.getName()));
    }

    /**
     * @param dto
     * @param datosGenerales
     */
    private void crearConceptos(ServiciosMKDTO dto, DatosGeneralesBIDTO datosGenerales) {
        ConceptosBIDTO concepto = null;
        GRPServicioConceptoDTO grp = null;

        // Concepto cargo ########################################
        concepto = new ConceptosBIDTO();
        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaMes())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(dto.getName().trim().substring(0, 92) + " " + TOKEN_MONTH);
            } else {
                concepto.setName(dto.getName().trim() + " " + TOKEN_MONTH);
            }
        } else {
            concepto.setName(dto.getName());
        }

        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaTriMes())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(dto.getName().trim().substring(0, 92) + " " + TOKEN_MONTH3);
            } else {
                concepto.setName(dto.getName().trim() + " " + TOKEN_MONTH3);
            }
        }

        if (Boolean.TRUE.equals(dto.getAnadirEtiquetaAbonado())) {
            if (dto.getName().trim().length() > 92) {
                concepto.setName(concepto.getName().trim().substring(0, 92) + " " + TOKEN_TXT_TERMINAL);
            } else {
                concepto.setName(concepto.getName().trim() + " " + TOKEN_TXT_TERMINAL);
            }
        }

        concepto.setProducto(dto.getProducto());

        // 1 Cargo a cliente debe pagar
        // 3, --Cargo; 2 - descuento
        concepto.setTipConcepto(dto.getTipoConcepto());
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {
            concepto.setIndDebe(1l);// El cliente paga
        } else {
            // 0 Se Abona al cliente
            concepto.setIndDebe(0l);
        }

        concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        concepto.setIndAdelantado(dto.getIndAdelantado().longValue()); // modo cobro
        concepto.setConceptoCobros(new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1)
                ? ConceptoCobroEnum.CARGO.getValue() : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));
        dto.setConceptoCargo(concepto);

        // ##### Concepto devolución cargo ########################################
        concepto = new ConceptosBIDTO();
        concepto.setName(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {
            concepto.setIndDebe(0l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(1l);
        }

        concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
        concepto.setIndAdelantado(dto.getIndAdelantado().longValue()); // modo cobro
        concepto.setConceptoCobros(new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1)
                ? ConceptoCobroEnum.CARGO.getValue() : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoCargoDevolucion(concepto);

        // ##### Concepto Descuento cargo ########################################
        concepto = new ConceptosBIDTO();
        concepto.setName(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {
            concepto.setIndDebe(0l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(1l);
        }

        concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
        concepto.setIndAdelantado(dto.getIndAdelantado().longValue()); // modo cobro
        concepto.setConceptoCobros(new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1)
                ? ConceptoCobroEnum.CARGO.getValue() : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoDescuento(concepto);

        // ##### Concepto Devolucion Descuento cargo ########################################
        concepto = new ConceptosBIDTO();
        concepto.setName(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, dto.getName()));
        if (concepto.getName().trim().length() > 100) {
            concepto.setName(concepto.getName().trim().substring(0, 99));
        }
        concepto.setProducto(dto.getProducto());

        // 3, --Cargo; 2 - descuento
        if (dto.getTipoConcepto() != null && dto.getTipoConcepto().longValue() == TipoConcepto.CARGOS.getValue()) {
            concepto.setIndDebe(1l);
        } else {
            // 0 Abono ; 1 Cargo a cliente (debe pagarnos)
            concepto.setIndDebe(0l);
        }

        concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
        concepto.setCodCtacontable(null);
        concepto.setCodModulo(3l);
        concepto.setIndActivo(1l);
        // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
        concepto.setIndAdelantado(dto.getIndAdelantado().longValue()); // modo cobro
        concepto.setConceptoCobros(new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1)
                ? ConceptoCobroEnum.CARGO.getValue() : ConceptoCobroEnum.ABONO.getValue()));
        concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
        concepto.setIndSinprorrateo(null);

        grp = new GRPServicioConceptoDTO();
        grp.setConcepto(concepto);
        grp.setGrupoServicio(new GRPServicioBIDTO());
        grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
        grp.setFecDesde(dto.getFecDesde());

        concepto.setGrpservicios(Arrays.asList(grp));

        dto.setConceptoDescuentoDevolucion(concepto);

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void modifyAll(List<ServiciosMKDTO> servicios) throws RuleException, BusinessException {
        if (servicios != null && !servicios.isEmpty()) {
            for (ServiciosMKDTO item : servicios) {
                modify(item);
            }
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> obtenerPaquetes(ServiciosMKDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan de parametros");
        }

        try {
            return getDao().obtenerPaquetes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void afterFindById(ServiciosMKDTO dto) throws RuleException, BusinessException {
        super.afterFindById(dto);
        // if (dto != null) {
        // if (dto.getConceptoCargo() != null && dto.getConceptoCargo().getId() != null) {
        // dto.setConceptoCargo(conceptosBIBusiness.findById(dto.getConceptoCargo()));
        // }
        // }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerServiciosVigentes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws BusinessException {
        try {
            return getDao().obtenerServiciosSinAsignar();
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void afterDelete(ServiciosMKDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        CuadrantesDescuentoMKDTO c = new CuadrantesDescuentoMKDTO();
        c.setServicio(dto);
        cuadrantesDescuentoMKBusiness.eliminarPorServicio(c);
        c = null;

        if (dto.getConceptoCargo() != null && dto.getConceptoCargo().getId() != null && !conceptosBIBusiness.enUso(dto.getConceptoCargo()))
            conceptosBIBusiness.delete(dto.getConceptoCargo());

        if (dto.getConceptoCargoDevolucion() != null && dto.getConceptoCargoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoCargoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoCargoDevolucion());

        if (dto.getConceptoDescuento() != null && dto.getConceptoDescuento().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuento()))
            conceptosBIBusiness.delete(dto.getConceptoDescuento());

        if (dto.getConceptoDescuentoDevolucion() != null && dto.getConceptoDescuentoDevolucion().getId() != null
                && !conceptosBIBusiness.enUso(dto.getConceptoDescuentoDevolucion()))
            conceptosBIBusiness.delete(dto.getConceptoDescuentoDevolucion());

        LogCCDTO logDTO = new LogCCDTO();
        logDTO.setCodAbonado(null);
        logDTO.setCodCliente(null);
        logDTO.setDescription("Servicio [id: " + String.valueOf(dto.getId()) + "] ");
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR_SERVICIO.name());
        logDTO.setTxtDetalle(UtilsEnum.instance.toStringObject(dto, false));
        logDTO.setClase(ServiciosMKBusiness.class);
        logCCBusiness.create(logDTO);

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
     * @return the datosGeneralesBIBusiness
     */
    public IDatosGeneralesBIBusiness getDatosGeneralesBIBusiness() {
        return datosGeneralesBIBusiness;
    }

    /**
     * @param datosGeneralesBIBusiness
     *            the datosGeneralesBIBusiness to set
     */
    public void setDatosGeneralesBIBusiness(IDatosGeneralesBIBusiness datosGeneralesBIBusiness) {
        this.datosGeneralesBIBusiness = datosGeneralesBIBusiness;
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
     * @return the logCCBusiness
     */
    public final ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public final void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    /**
     * @return the cuadrantesDescuentoMKBusiness
     */
    public final ICuadrantesDescuentoMKBusiness getCuadrantesDescuentoMKBusiness() {
        return cuadrantesDescuentoMKBusiness;
    }

    /**
     * @param cuadrantesDescuentoMKBusiness
     *            the cuadrantesDescuentoMKBusiness to set
     */
    public final void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }

}