package es.gossan.gosbilling.almacen.cc.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVArticulosCCMapper;
import es.gossan.gosbilling.cobros.co.bean.ConceptoCobroEnum;
import es.gossan.gosbilling.cobros.co.dto.ConceptosCODTO;
import es.gossan.gosbilling.comercial.mk.business.IGRPServicioConceptoBusiness;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioBIDTO;
import es.gossan.gosbilling.comercial.mk.dto.GRPServicioConceptoDTO;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IDatosGeneralesBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.DatosGeneralesBIDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class IVArticulosCCBusiness extends AdapterBasicBusiness<IVArticulosCCDTO, IVArticulosCCMapper> implements IIVArticulosCCBusiness {

    private static final int MAX_TXT_CONCEPTO = 100;

    /**
     * 
     */
    private static final long serialVersionUID = -3278420746598357556L;
    private IDatosGeneralesBIBusiness datosGeneralesBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IGRPServicioConceptoBusiness grpServicioConceptoBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void securityCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_ARTICULO)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_ARTICULO)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        dto.setFecActualizacion(new Date());
        validateCC(dto);

        crearConceptos(dto);

        if (dto.getIdentificadorAbonado() == null) {
            dto.setIdentificadorAbonado(0);
        }

        if (dto.isBidentificadorAbonado()) {
            dto.setNumAtributos(1l);
        }

        if (dto.getNumAtributos() == null) {
            dto.setNumAtributos(1l);
        }
    }

    @Override
    protected void beforeModify(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        dto.setFecActualizacion(new Date());
        validateCC(dto);

        modificarConceptos(dto);

        if (dto.getNumAtributos() == null) {
            dto.setNumAtributos(1l);
        }
    }

    @Override
    protected void beforeDelete(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_DELETE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    private void validateCC(IVArticulosCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtMarca())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_MARCA));
        }

        if (StringUtils.isBlank(dto.getTxtModelo())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_MODELO));
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_NAME));
        }

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ARTICULO_ACTIVAR_VAL_UNICO_MARCA_MODELO);
            if (param == null || StringUtils.isBlank(param.getValor())) {
                if (getDao().exists(dto) > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_EXISTS));
                }
            } else {

                if (getDao().existsMarcaModelo(dto) > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_ARTICULO_VAL_EXISTS));
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    public List<IVArticulosCCDTO> getComboArticulosCC() throws RuleException, BusinessException {
        List<IVArticulosCCDTO> result = null;
        try {
            result = getDao().getComboAll();
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
        return result;
    }

    @Override
    public IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().buscarPorConcepto(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getName() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().findArticuloMarcaModelo(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public IVArticulosCCDTO findByIdMin(IVArticulosCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().getByIdMin(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private String generarNombreConceptoCargo(IVArticulosCCDTO dto) {
        String nombre = "";

        if (StringUtils.isBlank(dto.getConcepto().getName())) {
            if (!StringUtils.isBlank(dto.getName())) {
                nombre = dto.getName();
            }
            if (!StringUtils.isBlank(dto.getTxtMarca())) {
                nombre += " " + StringUtils.trim(dto.getTxtMarca());
            }
            if (!StringUtils.isBlank(dto.getTxtModelo())) {
                nombre += " " + StringUtils.trim(dto.getTxtModelo());
            }
            nombre = StringUtils.substring(nombre, 0, MAX_TXT_CONCEPTO);
        } else {
            nombre = dto.getConcepto().getName();
        }

        return nombre.trim();
    }

    private String generarNombreConceptoCargoDevolucion(String nombre) {
        nombre = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DEVOLUCION_CARGO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    private String generarNombreConceptoDescuento(String nombre) {
        nombre = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    private String generarNombreConceptoDescuentoDevolucion(String nombre) {
        nombre = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_SERVICIOS_DESCUENTO_DEV, nombre);
        if (nombre.length() > MAX_TXT_CONCEPTO) {
            nombre = nombre.substring(0, MAX_TXT_CONCEPTO - 1);
        }
        return nombre;
    }

    private void crearConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException {
        if (dto.getConcepto() == null || dto.getConcepto().getId() == null) {
            // Validar que se informa grpServicio.
            if (dto.getCodGrupoServicio() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_IV_ARTICULO_VAL_GRP_SERVICIO));
            }

            // obtener datos generales
            DatosGeneralesBIDTO datosGenerales = datosGeneralesBIBusiness.obtenerDatosGenerales();
            ConceptosBIDTO concepto = null;
            GRPServicioConceptoDTO grp = null;
            GregorianCalendar gc = new GregorianCalendar();
            gc.add(GregorianCalendar.YEAR, -1);
            List<ConceptosBIDTO> list = new ArrayList<>();

            concepto = new ConceptosBIDTO();

            // nombre del concepto
            String name = generarNombreConceptoCargo(dto);

            // Concepto cargo ########################################
            concepto.setName(name);

            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 1 Cargo a cliente debe pagar
            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);// El cliente paga

            concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);
            concepto.setImporte(dto.getImpVenta());

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto devolución cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoCargoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConcepto.CARGOS.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setImporte(dto.getImpVenta());
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuento(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            concepto.setIndDebe(0l);
            concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // ##### Concepto Devolucion Descuento cargo ########################################
            concepto = new ConceptosBIDTO();
            concepto.setName(generarNombreConceptoDescuentoDevolucion(name));
            concepto.setProducto(new ProductoGEDTO(dto.getCodProducto()));

            // 3, --Cargo; 2 - descuento
            concepto.setIndDebe(1l);

            concepto.setTipConcepto(TipoConcepto.DESCUENTO.getValue());
            concepto.setCodCtacontable(dto.getCodCtacontable());
            concepto.setCodModulo(3l);
            concepto.setIndActivo(1l);
            concepto.setImporte(dto.getImpVenta());
            // concepto.setIndAdelantado(datosGenerales.getConceptoIndAdelantado());
            concepto.setIndAdelantado(1l); // modo cobro
            concepto.setConceptoCobros(
                    new ConceptosCODTO((concepto.getIndDebe() != null && concepto.getIndDebe().longValue() == 1) ? ConceptoCobroEnum.CARGO.getValue()
                            : ConceptoCobroEnum.ABONO.getValue()));
            concepto.setIndRedondeoFinal(datosGenerales.getNumMonedaPrecision());
            concepto.setIndSinprorrateo(null);

            grp = new GRPServicioConceptoDTO();
            grp.setConcepto(concepto);
            grp.setGrupoServicio(new GRPServicioBIDTO());
            grp.getGrupoServicio().setId(dto.getCodGrupoServicio());
            grp.setFecDesde(gc.getTime());

            concepto.setGrpservicios(Arrays.asList(grp));

            list.add(concepto);

            // crear los cuatro conceptos.
            Long idConceptoOrigen = null;
            if (!list.isEmpty()) {
                // persistimos los conceptos creados.
                for (ConceptosBIDTO item : list) {
                    if (idConceptoOrigen == null) {
                        conceptosBIBusiness.create(item);
                        idConceptoOrigen = item.getId();
                    } else {
                        item.setCodConceptoOrig(idConceptoOrigen);
                        conceptosBIBusiness.create(item);
                    }
                }

                // informamos el concpeto al que pertenecerá el artículo.
                dto.setConcepto(list.get(0));
            }
        }
    }

    private void modificarConceptos(IVArticulosCCDTO dto) throws BusinessException, RuleException {
        ConceptosBIDTO conceptoCargo = conceptosBIBusiness.findById(dto.getConcepto());

        GRPServicioConceptoDTO grpServicioConceptoFind = new GRPServicioConceptoDTO();
        grpServicioConceptoFind.setConcepto(conceptoCargo);

        conceptoCargo.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));
        conceptoCargo.setName(generarNombreConceptoCargo(dto));
        conceptoCargo.setImporte(dto.getImpVenta());

        conceptosBIBusiness.modify(conceptoCargo);

        ConceptosBIDTO conceptoFind = new ConceptosBIDTO();
        conceptoFind.setCodConceptoOrig(conceptoCargo.getId());

        List<ConceptosBIDTO> otrosConceptos = conceptosBIBusiness.find(conceptoFind);

        for (ConceptosBIDTO conceptoLoop : otrosConceptos) {

            grpServicioConceptoFind.setConcepto(conceptoLoop);

            conceptoLoop.setGrpservicios(grpServicioConceptoBusiness.find(grpServicioConceptoFind));

            if (conceptoLoop.getTipConcepto() == TipoConcepto.CARGOS.getValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoCargoDevolucion(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConcepto.DESCUENTO.getValue() && conceptoLoop.getIndDebe() == 0) {
                conceptoLoop.setName(generarNombreConceptoDescuento(conceptoCargo.getName()));
            } else if (conceptoLoop.getTipConcepto() == TipoConcepto.DESCUENTO.getValue() && conceptoLoop.getIndDebe() == 1) {
                conceptoLoop.setName(generarNombreConceptoDescuentoDevolucion(conceptoCargo.getName()));
            }

            conceptoLoop.setImporte(conceptoCargo.getImporte());
            conceptosBIBusiness.modify(conceptoLoop);
        }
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

    public IGRPServicioConceptoBusiness getGrpServicioConceptoBusiness() {
        return grpServicioConceptoBusiness;
    }

    public void setGrpServicioConceptoBusiness(IGRPServicioConceptoBusiness grpServicioConceptoBusiness) {
        this.grpServicioConceptoBusiness = grpServicioConceptoBusiness;
    }

}
