package es.gossan.gosbilling.incidencias.sp.business;

import java.sql.SQLException;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasSPMapper;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class IncidenciasSPBusiness extends AdapterBasicBusiness<IncidenciasSPDTO, IncidenciasSPMapper> implements IIncidenciasSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2238245135474445773L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IncidenciasSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    protected void beforeModify(IncidenciasSPDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        if (dto.getIndBloqueo() == null) {
            dto.setIndBloqueo(0);
        }
    }

    @Override
    public List<IncidenciasSPDTO> incidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto != null) {
            try {
                return getDao().incidenciasPendientes(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getAbonado() == null || dto.getAbonado().getId() == null || dto.getCliente() == null
                || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long tieneIncidencias(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidencias(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long tieneIncidenciasPendientes(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            return getDao().tieneIncidenciasPendientes(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void updateAbono(IncidenciasSPDTO dto) throws BusinessException {
        if (dto == null || dto.getCliente() == null || dto.getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parametros");
        }

        try {
            getDao().updateAbono(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }
}