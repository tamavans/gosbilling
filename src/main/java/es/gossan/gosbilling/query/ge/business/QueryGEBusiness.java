package es.gossan.gosbilling.query.ge.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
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

    private static final int MAX_LENGTH_NAME = 200;
    private static final int MAX_LENGTH_TXT_QUERY = 4000;
    private static final int MAX_LENGTH_TXT_FIELD = 4000;
    private static final int MAX_LENGTH_TXT_PARAM = 4000;
    private static final int MAX_LENGTH_DESCRIPCION = 500;
    private static final int MAX_LENGTH_TXT_PERMISO = 50;

    @Override
    public void init() {
        // No hacemos nada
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
     * @throws BusinessException
     */
    private void validar(QueryGEDTO dto) throws RuleException, BusinessException {
        int stringLength;

        // Obligatorios
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_NAME)));
        }

        if (StringUtils.isBlank(dto.getTxtQuery())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_QUERY)));
        }

        if (StringUtils.isBlank(dto.getTxtField())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_FIELD)));
        }

        if (dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TIPO)));
        }

        // Tamaño
        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > MAX_LENGTH_NAME) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_NAME), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_NAME)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtQuery())) > MAX_LENGTH_TXT_QUERY) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_QUERY), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_QUERY)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtField())) > MAX_LENGTH_TXT_FIELD) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_FIELD), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_FIELD)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtParam())) > MAX_LENGTH_TXT_PARAM) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_PARAM), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_PARAM)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getDescription())) > MAX_LENGTH_DESCRIPCION) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_DESCRIPCION), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_DESCRIPCION)));
        }

        if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtPermiso())) > MAX_LENGTH_TXT_PERMISO) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_FIELD_TXT_PERMISO), String.valueOf(stringLength),
                    String.valueOf(MAX_LENGTH_TXT_PERMISO)));
        }

        // Sólo permitimos SELECT
        ClaseQueryEnum clase = ParserQueryEnum.instance.getClaseQuery(dto.getTxtQuery());
        if (clase != null) {
            dto.setCodClase(clase.getValor());
        }

        if (dto.getCodClase() == null || dto.getCodClase() != ClaseQueryEnum.SELECT.getValor()) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_SELECT));
        }

        // Tiene que tener la clausula FROM
        if (!ParserQueryEnum.instance.tieneFrom(dto.getTxtQuery())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_NO_FROM));
        }

        // No se permite * en la clausula SELECT
        if (ParserQueryEnum.instance.tieneSelectAsterico(dto.getTxtQuery())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_QUERY_VALIDAR_SELECT_PLUS));
        }

        // Seteamos valores por defecto
        if (dto.getTipo().getId().longValue() == TipoQueryEnum.PROCEDIMIENTO_VERIFICACION.getValor()) {
            if (dto.getCodOrden() == null) {
                try {
                    dto.setCodOrden(getDao().obtenerOrdenMaximo(dto));
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }
            }

            if (dto.getCodProceso() == null) {
                dto.setCodProceso(1l);
            }
        } else {
            dto.setCodProceso(null);
        }

        dto.setTxtPermiso(StringUtils.upperCase(dto.getTxtPermiso()));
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