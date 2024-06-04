package es.gossan.gosbilling.cobros.co.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.cobros.co.mapper.IntroCarteraCOMapper;

public class IntroCarteraCOBusiness extends AdapterBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> implements IIntroCarteraCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -8233481955079301451L;
    private static final Logger logger = Logger.getLogger(IntroCarteraCOBusiness.class);

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null) {
            dto.setCodAbonado(0l);
        }
        if (StringUtils.isBlank(dto.getUsuario())) {
            GosUserDTO gu = JSFUtils.instance.getUser();
            if (gu != null)
                dto.setUsuario(gu.getUsername());
            else
                dto.setUsuario("SISTEMA");
        }
        if (dto.getFecIntro() == null) {
            dto.setFecIntro(new Date());
        }
        if (dto.getIndDesaplicado() == null) {
            dto.setIndDesaplicado(0l);
        }
        if (dto.getIndRefinanciacion() == null) {
            dto.setIndRefinanciacion(0l);
        }
    }

    @Override
    protected void beforeFindById(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeDelete(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if ((dto.getFactura() == null || dto.getFactura().getId() == null) && dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(IntroCarteraCODTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getCodIntroCartera().intValue() <= 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException {
        if (dto != null && dto.getFactura() != null && dto.getFactura().getId() != null) {
            try {
                return getDao().obtenerCodIncidencias(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros para realizar la consulta.");
        }

    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException {
        List<IntroCarteraCODTO> list = null;

        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "El código de factura es obligatorio.");
        } else {
            try {
                IntroCarteraCODTO intro = new IntroCarteraCODTO() {
                    private static final long serialVersionUID = 809299527642237642L;

                    @SuppressWarnings("unused")
                    public final List<DomainDTO> getListadoDominio() {
                        return JSFUtils.instance.getUser().getDominios();
                    }
                };

                try {
                    BeanUtils.copyProperties(intro, dto);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
                list = getDao().obtenerDatosPago(intro);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return list;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException {
        List<IntroCarteraCODTO> list = null;

        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "El código de factura es obligatorio.");
        } else {
            try {
                list = getDao().obtenerDatosDesaplicarPago(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().updateIncidencia(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().actualizarCaja(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException {
        Long cod = null;
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            cod = getDao().obtenerIndDesaplicado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
        return cod;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().updateIntroCarteraDesplicar(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().obtenerImporteIncidencia(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null || StringUtils.isBlank(dto.getFactura().getNumFactura())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateCambioFactura(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getIndRefinanciacion() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateRefinanciacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void addCargo(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null || dto.getImpImporte() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().addCargo(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    // actualiza el campo observaciones
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().fixTxtObsDesaplicado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long totalMovimientos() throws BusinessException {
        try {
            return getDao().totalMovimientos();
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException {

        if (dto == null || dto.getCodIntroCartera() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().findPagoRemesa(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

}