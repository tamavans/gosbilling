package es.gossan.gosbilling.abonado.cc.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoAtributoCCMapper;

public class AbonadoAtributoCCBusiness extends AdapterBasicBusiness<AbonadoAtributoCCDTO, AbonadoAtributoCCMapper>
        implements IAbonadoAtributoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -1783810353215145464L;

    private static final Logger logger = Logger.getLogger(AbonadoAtributoCCBusiness.class);

    @Override
    public void init() {
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public AbonadoAtributoCCDTO persistir(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        if (dto.getAtributo() != null) {
            // comprobar si existe
            // obtener la secuencia máxima. --> exists (codCliente, y codAtributo)
            //
            long sec = -1;
            try {
                logger.debug(
                        "------------------------------------------ Añadiendo Atributo ----------------------------------------------------------");
                logger.debug("##>>> Abonado " + String.valueOf(dto.getAbonado().getId()));
                logger.debug("##>>> Atributo " + String.valueOf(dto.getAtributo().getId()));
                sec = getDao().exists(dto);
                logger.debug("##>>> SECUENCIA " + String.valueOf(sec));

                if (sec <= 0) {
                    dto.setId(1l);
                    this.create(dto);
                } else {
                    if (dto.getAtributo().getHistorico() != null && dto.getAtributo().getHistorico().intValue() == 1) {
                        // crear
                        dto.setId(sec + 1l);
                        this.create(dto);
                    } else {
                        // TODO eliminar cuando solo exista una versión, se hace por compatibilidad
                        if (dto.getId() == null) {
                            dto.setId(sec);
                        }
                        // modificar
                        this.modify(dto);
                    }
                }

            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return dto;
    }

    @Override
    protected void beforeCreate(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        GosUser user = JSFUtils.instance.getUser();
        if (user != null)
            dto.setUsername(user.getUsername());

        if (dto.getId() == null)
            dto.setId(1l);
        dto.setFecSistema(new Date());
    }

    @Override
    protected void beforeModify(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        GosUser user = JSFUtils.instance.getUser();
        if (user != null)
            dto.setUsername(user.getUsername());

        dto.setFecSistema(new Date());
    }

    @Override
    protected void beforeFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
    }

    @Override
    protected void afterFindById(AbonadoAtributoCCDTO dto) throws RuleException, BusinessException {
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        List<AbonadoAtributoCCDTO> resultado = null;
        try {
            if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        new Exception("obtenerAtributosCliente(AbonadoAtributoCCDTO dto): no id cliente"));
            }

            resultado = getDao().obtenerAtributosAbonado(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return resultado;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deleteAllByAttrib(AbonadoAtributoCCDTO dto) throws BusinessException, RuleException {
        try {
            if (dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getAbonado().getId() <= 0 || dto.getAtributo() == null
                    || dto.getAtributo().getId() == null) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        new Exception("obtenerAtributosCliente(AbonadoAtributoCCDTO dto): no id cliente"));
            }

            getDao().deleteAllByAttrib(dto);
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws BusinessException {
        List<AbonadoAtributoCCDTO> list = null;

        if (dto == null || dto.getAtributo() == null || dto.getAtributo().getId() == null || dto.getAbonado() == null
                || dto.getAbonado().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Paramaetros");
        }
        try {
            list = getDao().obtenerHistoricoAtributosAbonado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return list;
    }
}