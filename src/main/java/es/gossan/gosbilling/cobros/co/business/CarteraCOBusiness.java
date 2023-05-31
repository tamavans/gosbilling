package es.gossan.gosbilling.cobros.co.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraUpdatePayInfoDTO;
import es.gossan.gosbilling.cobros.co.mapper.CarteraCOMapper;

public class CarteraCOBusiness extends AdapterBasicBusiness<CarteraCODTO, CarteraCOMapper> implements ICarteraCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 8421190037635521664L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CarteraCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getCodAbonado() == null) {
            dto.setCodAbonado(0l);
        }
    }

    @Override
    protected void beforeModify(CarteraCODTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        Long codN19;
        try {
            codN19 = getDao().obtenerCodN19FormaPago(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (codN19 != null && codN19.longValue() > 0) {
            if (StringUtils.isBlank(dto.getTxtNumformatopago())) {
                String ccc;
                try {
                    ccc = getDao().obtenerCCCPorDefecto(dto);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
                if (StringUtils.isBlank(ccc)) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_VALIDAR_CCC));
                } else {
                    dto.setTxtNumformatopago(ccc.replaceAll("-", ""));
                }
            } else {
                dto.setTxtNumformatopago(dto.getTxtNumformatopago().replaceAll("-", ""));
            }
        }

    }

    @Override
    protected void beforeDelete(CarteraCODTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void update(List<CarteraCODTO> dto) throws RuleException, BusinessException {
        if (dto != null && !dto.isEmpty()) {
            for (CarteraCODTO cartera : dto) {
                modify(cartera);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> findCSBExtraordinario(CarteraCODTO dto) throws BusinessException {
        try {
            return getDao().findCSBExtraordinario(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCSBExtra(List<CarteraCODTO> list) throws BusinessException {
        if (list != null && !list.isEmpty()) {
            for (CarteraCODTO dto : list) {
                if (dto.getId() == null) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
                }
                try {
                    if (UtilsEnum.instance.compararFechas(dto.getFecGeneracion(), new Date()) > 0) {
                        dto.setFecGeneracion(UtilsEnum.instance.limpiarFecha(new Date()));
                    }
                    getDao().updateCSBExtra(dto);
                } catch (SQLException e) {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
                } catch (GossanMapperException e) {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double deudaTotalCliente(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().deudaTotalCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double obtenerImporteClienteCartera(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().obtenerImporteClienteCartera(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateDevolucion(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateDevolucion(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteByIntroCartera(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            getDao().deleteByIntroCartera(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateCambioFactura(CarteraCODTO dto) throws BusinessException {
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
    public void updateImporte(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            getDao().updateImporte(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> obtenerDatosPago(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parámetros");
        }
        try {
            CarteraCODTO intro = new CarteraCODTO() {
                private static final long serialVersionUID = 809299527642237642L;

                @SuppressWarnings("unused")
                public final List<DomainDTO> getListadoDominio() {
                    return JSFUtils.instance.getUser().getDominios();
                }
            };

            try {
                BeanUtils.copyProperties(intro, dto);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
            return getDao().obtenerDatosPago(intro);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerIdentificadorRefinanciacion() throws BusinessException {
        try {
            return getDao().obtenerIdentifRefinanciacion();
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long existeEnCarteraPorNumFactInterno(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().existeEnCarteraPorNumFactInterno(dto);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> obtenerAbonoCarteraPorIDFactura(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getFactura() == null || dto.getFactura().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().obtenerAbonoCarteraPorIDFactura(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> obtenerAbonoCarteraPorCliente(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().obtenerAbonoCarteraPorCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> obtenerDarkSideCarteraPorCliente(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().obtenerDarkSideCarteraPorCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> sepa(CarteraCODTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().sepa(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> remesaStripe(CarteraCODTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }
        try {
            return getDao().remesaStripe(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<CarteraCODTO> enviarFacturasElectronicas(CarteraCODTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DTO"));

        try {
            return getDao().enviarFacturasElectronicas(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateFechaGeneracionCartera(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            getDao().updateFechaGeneracionCartera(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void changeIBAN(CarteraUpdatePayInfoDTO dto) throws BusinessException {
        try {
            getDao().changeIBAN(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void changeFormaPago(CarteraUpdatePayInfoDTO dto) throws BusinessException {
        try {
            getDao().changeFormaPago(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void addCargo(CarteraCODTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null || dto.getImpDebe() == null) {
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

    @Override
    protected void afterFindById(CarteraCODTO dto) throws RuleException, BusinessException {
    }
}