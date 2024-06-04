package es.gossan.gosbilling.param.re.business;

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
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.re.dto.BKInformesREDTO;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.mapper.InformesREMapper;

public class InformesREBusiness extends AdapterBasicBusiness<InformesREDTO, InformesREMapper> implements IInformesREBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 5511271116533359955L;

    private static final Logger logger = Logger.getLogger(InformesREBusiness.class);

    private IBKInformesREBusiness bkInformesREBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(InformesREDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getIndDescatalogado() == null) {
            dto.setIndDescatalogado(0);
        }
        validateRE(dto);
    }

    @Override
    protected void beforeModify(InformesREDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getFichero())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_NAME));
        }
    }

    @Override
    protected void beforeFindById(InformesREDTO dto) throws RuleException, BusinessException {
        if (dto.getFichero() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se informado el nombre del fichero en la consulta al dao: "
                    + getDao().getClass().getName());
        }
    }

    /**
     * validar informes antes de la persistencia.
     * 
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    private void validateRE(InformesREDTO dto) throws RuleException, BusinessException {

        if (StringUtils.isBlank(dto.getFichero())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_NAME));
        }

        if (StringUtils.isBlank(dto.getDescription())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_DESCRIPTION));
        }

        if (dto.getInforme() == null) {
            // TODO: Pendiente de definir la extensión del archivo.
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_FILE));
        }

        if (dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_TYPE));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    protected void beforeDelete(InformesREDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RESTRIC_INFORMES));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al procesar la query - dao: "
                    + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterDelete(InformesREDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        BKInformesREDTO bkInfo = new BKInformesREDTO();
        try {
            BeanUtils.copyProperties(bkInfo, dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        bkInfo.setFechOperacion(new Date());
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null && !StringUtils.isBlank(user.getUsername())) {
            bkInfo.setUsername(user.getUsername());
        } else {
            logger.error("Usuario no encontrado al copiar el informe a bkups.");
            bkInfo.setUsername("Desconocido");
        }

        bkInformesREBusiness.create(bkInfo);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void anadirPermiso(InformesREDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getFichero())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parámetros");
        }

        if (StringUtils.isBlank(dto.getTxtPermiso())) {
            // El campo Permiso es obligatorio
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_BUS_VAL_PERMISO_OBL));
        }

        if (StringUtils.contains(dto.getTxtPermiso().trim(), " ")) {
            // El campo Permiso no puede tener espacios.
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_RE_INF_BUS_VAL_PERMISO_FORMATO));
        }
        try {
            getDao().anadirPermiso(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarPermiso(InformesREDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getFichero())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan Parámetros");
        }

        try {
            dto.setTxtPermiso("");
            getDao().anadirPermiso(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<String> listarPermisos() throws BusinessException {
        try {
            return getDao().listarPermisos();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @return the bkInformesREBusiness
     */
    public IBKInformesREBusiness getBkInformesREBusiness() {
        return bkInformesREBusiness;
    }

    /**
     * @param bkInformesREBusiness
     *            the bkInformesREBusiness to set
     */
    public void setBkInformesREBusiness(IBKInformesREBusiness bkInformesREBusiness) {
        this.bkInformesREBusiness = bkInformesREBusiness;
    }

}
