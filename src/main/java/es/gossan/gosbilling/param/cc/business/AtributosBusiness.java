package es.gossan.gosbilling.param.cc.business;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.mapper.AtributosMapper;
import jakarta.faces.model.SelectItem;

public class AtributosBusiness extends AdapterBasicBusiness<AtributosDTO, AtributosMapper> implements IAtributosBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -3951669836137559489L;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(AtributosDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validateAtributeCC(dto);
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(0);
            dto.setIndObligatorio(0);
        } else {
            if (dto.getIndObligatorio() == null) {
                dto.setIndObligatorio(0);
            }
        }

        // no es un combo
        if (dto.getIndTipoCampo() != null && dto.getIndTipoCampo().intValue() != 1) {
            dto.setTxtValores(null);
        }

    }

    @Override
    protected void beforeModify(AtributosDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validateAtributeCC(dto);
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(0);
            dto.setIndObligatorio(0);
        } else {
            if (dto.getIndObligatorio() == null) {
                dto.setIndObligatorio(0);
            }
        }
    }

    @Override
    protected void beforeDelete(AtributosDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        Integer referencias = null;
        try {
            referencias = getDao().validarBorrar(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (referencias != null && referencias.intValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_NO_BORRAR,
                    dto.getName() != null ? dto.getName() : ""));
        }
    }

    /**
     * @param dto
     * @throws RuleException
     * @throws BusinessException
     */
    private void validateAtributeCC(AtributosDTO dto) throws RuleException, BusinessException {
        List<SelectItem> valoresCombo = null;
        Boolean valorComboEncontrado = false;
        SimpleDateFormat sdf_DDMMYYYY = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_NAME));
        }

        if (dto.getHistorico() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_HIST));
        }

        if (!StringUtils.isBlank(dto.getDefecto())) {

            dto.setDefecto(dto.getDefecto().trim());

            switch (dto.getIndTipoCampo()) {
                case 0: // texto
                    /*
                     * En este caso no importa el contenido
                     */
                    break;
                case 1: // combo
                    valoresCombo = dto.getValores();

                    for (SelectItem valor : valoresCombo) {
                        if (StringUtils.equalsIgnoreCase(valor.getValue().toString(), dto.getDefecto())) {
                            valorComboEncontrado = true;
                            break;
                        }
                    }

                    if (!valorComboEncontrado) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_DEFECTO_NO_VALIDO));
                    }
                    break;
                case 2: // fecha
                    if (StringUtils.equalsIgnoreCase(dto.getDefecto(), "SYSDATE")) {
                        dto.setDefecto(dto.getDefecto().toUpperCase());
                    } else {
                        try {
                            dto.setDefecto(sdf_DDMMYYYY.format(sdf_DDMMYYYY.parse(dto.getDefecto())));
                        } catch (Exception e) {
                            throw new RuleException(
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ATRIBUTOS_DEFECTO_NO_VALIDO));
                        }
                    }

                    break;
                default:
                    dto.setDefecto(null);
                    break;
            }
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATRIBUTOS_CC_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }
}
