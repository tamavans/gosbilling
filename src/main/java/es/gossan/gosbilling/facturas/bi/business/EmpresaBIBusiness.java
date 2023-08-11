package es.gossan.gosbilling.facturas.bi.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.dto.EmpresaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.EmpresaBIMapper;

public class EmpresaBIBusiness extends AdapterBasicBusiness<EmpresaBIDTO, EmpresaBIMapper> implements IEmpresaBIBusiness {

    private static final long serialVersionUID = 6369479330993314307L;

    private static final String CIF_ES = "ES";
    private static final int MAX_LENGTH_1 = 1;
    private static final int MAX_LENGTH_10 = 10;
    private static final int MAX_LENGTH_20 = 20;
    private static final int MAX_LENGTH_200 = 200;
    private static final int MAX_LENGTH_500 = 500;

    @Override
    public void init() {
        // No es necesario hacer nada
    }

    private void validate(EmpresaBIDTO dto) throws RuleException, BusinessException {
        try {
            int stringLength;

            if (StringUtils.isBlank(dto.getName())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getName())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NAME), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));
            }

            if (StringUtils.isBlank(dto.getCif())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_CIF)));
            }

            if (dto.getCif().indexOf(CIF_ES, 0) == -1) {
                dto.setCif(CIF_ES.concat(dto.getCif()));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCif())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_CIF), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if (StringUtils.isBlank(dto.getDomicilio())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_DOMICILIO)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getDomicilio())) > MAX_LENGTH_500) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_DOMICILIO), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_500)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getWeb())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_WEB), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getMail())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_MAIL), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTelefono())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_TELEFONO), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getFax())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_FAX), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getPersonaContacto())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_PERSONA_CONTACTO),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getLogo())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_LOGO), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));
            }

            if (dto.getTipoResidencia() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_TIPO_RESIDENCIA)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getNombreCorporativo())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_NOMBRE_CORPORATIVO),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_200)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCalle())) > MAX_LENGTH_200) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_CALLE), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_200)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtTipoPersona())) > MAX_LENGTH_1) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_TIPO_RESIDENCIA),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_1)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getCodigoPostal())) > MAX_LENGTH_10) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_CODIGO_POSTAL),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_10)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getProvincia())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_PROVINCIA), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getLocalidad())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_LOCALIDAD), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getPais())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_PAIS), String.valueOf(stringLength),
                        String.valueOf(MAX_LENGTH_20)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtXmlConfigMail())) > MAX_LENGTH_500) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_CONFIGURACION_MAIL),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_500)));
            }

            if (dto.getTipoPersona() == null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_TIPO_PERSONA)));
            }

            if ((stringLength = UtilsEnum.instance.stringLengthUTF8(dto.getTxtTipoResidencia())) > MAX_LENGTH_20) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_LENGTH,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EMPRESAS_FIELD_TIPO_PERSONA),
                        String.valueOf(stringLength), String.valueOf(MAX_LENGTH_20)));
            }

            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_YA_EXISTE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    protected void beforeCreate(EmpresaBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validate(dto);
    }

    @Override
    protected void beforeModify(EmpresaBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validate(dto);
    }

    @Override
    protected void beforeDelete(EmpresaBIDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

}
