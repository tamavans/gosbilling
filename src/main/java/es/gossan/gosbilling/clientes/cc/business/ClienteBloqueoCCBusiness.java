package es.gossan.gosbilling.clientes.cc.business;

import java.util.Date;

import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteBloqueoCCMapper;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;

public class ClienteBloqueoCCBusiness extends AdapterBasicBusiness<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper> implements IClienteBloqueoCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -644435315195896567L;

    private ILogCCBusiness logCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = JSFUtils.instance.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void afterCreate(ClienteBloqueoCCDTO dto, ClienteBloqueoCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + String.valueOf(dto.getCodCliente()) + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.BLOQUEAR_CLIENTE.name());
        log.setClase(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);
    }

    @Override
    protected void afterDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription("Cliente [ id: " + String.valueOf(dto.getCodCliente()) + "] ");
        log.setTxtOperacion(LogCCBusiness.OPERACION.DESBLOQUEAR_CLIENTE.name());
        log.setClase(ClienteBloqueoCCBusiness.class);
        logCCBusiness.create(log);

    }

    @Override
    protected void beforeModify(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (dto.getCodTipoBloqueo() == null || dto.getCodTipoBloqueo() < 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_TIPO_BLOQUEO));
        }

        if (dto.getCodCliente() == null || dto.getCodCliente() < 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_CLIENTE));
        }

        dto.setFecAlta(new Date());

        GosUserDTO gu = JSFUtils.instance.getUser();
        if (gu != null) {
            dto.setUsuario(gu.getUsername());
        } else {
            dto.setUsuario("");
        }
    }

    @Override
    protected void beforeDelete(ClienteBloqueoCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        long value = 0;
        try {
            value = getDao().bloqueoPorFallecimiento(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (value > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CLIENTE_BLOQUEO_FALLECIMIENTO));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public long bloqueado(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            return getDao().bloqueado(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bloquearPorIncidencia(ClienteBloqueoCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodIncidencia() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            Long existe = getDao().bloqueado(dto);

            if (existe == null || existe.longValue() <= 0) {
                dto.setCodTipoBloqueo(3l);
                getDao().guardarBloqueo(dto);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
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

}