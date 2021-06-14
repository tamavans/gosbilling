package es.gossan.gosbilling.query.ge.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.query.ge.bean.ClaseQueryEnum;
import es.gossan.gosbilling.query.ge.bean.ParserQueryEnum;
import es.gossan.gosbilling.query.ge.bean.TipoQueryEnum;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.mapper.QueryGEMapper;

public class QueryGEBusiness extends AdapterBasicBusiness<QueryGEDTO, QueryGEMapper> implements IQueryGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4903082348830910277L;

    // private IQueryControlGEBusiness queryControlGEBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(QueryGEDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);
    }

    @Override
    protected void beforeModify(QueryGEDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
    }

    /**
     * @param dto
     * @throws RuleException
     */
    private void validar(QueryGEDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            // EL nombre es obligatorio
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NOMBRE));
        }

        if (StringUtils.isBlank(dto.getTxtQuery())) {
            // laquery
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_QUERY));
        }

        if (dto.getTipo() == null || dto.getTipo().getId() == null) {
            // es obligatorio
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_TIPO));
        }

        if (dto.getTipo().getId().longValue() != TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor()) {

            if (StringUtils.isBlank(dto.getTxtField())) {
                // es obligatorio especificar los campos de la query
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_CAMPOS));
            }

            dto.setCodClase(ClaseQueryEnum.SELECT.getValor());
            dto.setCodProceso(null);
        } else {
            if (dto.getCodOrden() == null) {
                try {
                    dto.setCodOrden(getDao().obtenerOrdenMaximo(dto));
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
                // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_ORDEN));
            }
            ClaseQueryEnum clase = ParserQueryEnum.instance.getClaseQuery(dto.getTxtQuery());
            if (clase != null) {
                dto.setCodClase(clase.getValor());
            }

            if ((clase == null || clase.getValor() == ClaseQueryEnum.SELECT.getValor()) && StringUtils.isBlank(dto.getTxtField())) {
                // es obligatorio especificar los campos de la query
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_CAMPOS));
            }

            if (dto.getCodProceso() == null)
                dto.setCodProceso(1l);
        }

        if (dto.getCodClase() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_SELECT));
        }

        if (dto.getTipo().getId().longValue() != TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor()
                || (dto.getTipo().getId().longValue() == TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor()
                        && dto.getCodClase().intValue() == ClaseQueryEnum.SELECT.getValor())) {
            if (!ParserQueryEnum.instance.tieneSelect(dto.getTxtQuery())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_SELECT));
            }

            if (!ParserQueryEnum.instance.tieneFrom(dto.getTxtQuery())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_FROM));
            }

            if (ParserQueryEnum.instance.tieneSelectAsterico(dto.getTxtQuery())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_SELECT_PLUS));
            }
        }

        if (!StringUtils.isBlank(dto.getTxtPermiso())) {
            dto.setTxtPermiso(StringUtils.upperCase(dto.getTxtPermiso()));
        }
    }

    @Override
    protected void securityFindId(QueryGEDTO dto) throws RuleException, BusinessException {
        super.securityFindId(dto);
        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.PROCEDIMIENTO_VERIFICACION)
                && (dto == null || dto.getTipo() == null || dto.getTipo().getId() == null || (dto.getTipo() != null && dto.getTipo().getId() != null
                        && dto.getTipo().getId().longValue() == TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor()))) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    public List<String> permisosQuerys() throws BusinessException {
        try {
            return getDao().permisosQuerys();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}