package es.gossan.gosbilling.co.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.core.utils.validate.ValidateCIFNIF;
import es.gossan.gosbilling.co.bean.FormaPagoEnum;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.co.mapper.FormaPagoCOMapper;

public class FormaPagoCOBusiness extends AdapterBasicBusiness<FormaPagoCODTO, FormaPagoCOMapper> implements IFormaPagoCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7134277375246350528L;

    @Override
    public void init() {
    	// No hacemos nada
    }

    @Override
    protected void beforeCreate(FormaPagoCODTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        
        validate(dto);

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION.getId() && dto.getIndTipo() != FormaPagoEnum.DEFECTO.getId()) {
            dto.setCodN19(0);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_NOMBRE));
        }

        if (dto.getCodN19() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_COD_N19));
        }

        if (dto.getIndPagoCobrado() == null) {
            dto.setIndPagoCobrado(1);
        }
        if (dto.getCodBancoN19() == null) {
            dto.setCodBancoN19(0);
        }
        if (dto.getCodOficinaN19() == null) {
            dto.setCodOficinaN19(0);
        }
        if (dto.getIndTipo() == null) {
            dto.setIndTipo(0);
        }

        if (dto.getCodN19().longValue() > 0 &&  (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));
            
        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getId() && StringUtils.isBlank(dto.getCodCCCCobro())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_IBAN_TRANSFERENCIA));
        }
    }

    @Override
    protected void beforeDelete(FormaPagoCODTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        try {
            if (getDao().erasable(dto).intValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeModify(FormaPagoCODTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        
        validate(dto);

        if (dto.getIndTipo() == null) {
            dto.setIndTipo(0);
        }

        if (dto.getIndTipo() != FormaPagoEnum.DOMICILIACION.getId() && dto.getIndTipo() != FormaPagoEnum.DEFECTO.getId()) {
            dto.setCodN19(0);
        }

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_NOMBRE));
        }

        if (dto.getCodN19() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_COD_N19));
        }

        if (dto.getCodN19().longValue() > 0 &&  (StringUtils.isBlank(dto.getTxtDescripcionDefecto()))) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_DESC));
            
        }

        if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getId() && StringUtils.isBlank(dto.getCodCCCCobro())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_OBL_IBAN_TRANSFERENCIA));
        }
    }
    
    private void validate(FormaPagoCODTO dto) throws RuleException {
    	if (dto.getIndTipo() == FormaPagoEnum.DEFECTO.getId() || dto.getIndTipo() == FormaPagoEnum.DOMICILIACION.getId()) {
    		
    		if (!validateIBAN(dto.getCodCCCCobro())) {
    			throw new RuleException(UtilsMessagesEnum.instance.getMessage( //
	    				FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID,  //
	    				UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FORMA_PAGO_FIELD_CCC)));
    		}
	    	
    		if (!validateIndFiscal(dto.getIndFiscal())) {
    			throw new RuleException(UtilsMessagesEnum.instance.getMessage( //
	    				FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID,  //
	    				UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_IND_FISCAL)));
    		}
    		
	    	if (!StringUtils.isBlank(dto.getIndFiscalAlter()) && !validateIndFiscal(dto.getIndFiscalAlter())) {
	    		throw new RuleException(UtilsMessagesEnum.instance.getMessage( //
	    				FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID,  //
	    				UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_IND_FISCAL_ALTER)));
	    	}
    	}
    	
    	if (dto.getIndTipo() == FormaPagoEnum.TRANSFERENCIA.getId() && !validateIBAN(dto.getCodCCCCobro())) {
    		throw new RuleException(UtilsMessagesEnum.instance.getMessage( //
    				FinalKeyPropertiesEnum.MESSAGE_FORMA_PAGO_FIELD_INVALID,  //
    				UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FORMA_PAGO_FIELD_TRANSFERENCIA_IBAN)));
    	}
    }
    
    private boolean validateIndFiscal(String indFiscal) {
    	indFiscal = UtilsEnum.cleanSpacesAndDashes(indFiscal);
    	
        return (ValidateCIFNIF.instance.validateNIF(indFiscal) || //
    		ValidateCIFNIF.instance.validateCIF(indFiscal) || //
    		ValidateCIFNIF.instance.validateNIE(indFiscal));
	}

	private boolean validateIBAN(String iban) {
		iban = UtilsEnum.cleanSpacesAndDashes(iban);
		
		return ValidateCCCIBAN.instance.validarIBAN(iban);
	}
}