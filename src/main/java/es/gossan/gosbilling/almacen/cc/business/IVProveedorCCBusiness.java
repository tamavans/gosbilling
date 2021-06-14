package es.gossan.gosbilling.almacen.cc.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.almacen.cc.dto.IVProveedorCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVProveedorCCMapper;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class IVProveedorCCBusiness extends AdapterBasicBusiness<IVProveedorCCDTO, IVProveedorCCMapper> implements IIVProveedorCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 6697851450253869643L;

    private IDireccionCCBusiness direccionCCBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void securityCreate(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_PROVEEDOR)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_PROVEEDOR)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validate(dto);
        if (dto.getDireccion() != null && dto.getDireccion().getLocalidad() != null && dto.getDireccion().getLocalidad().getId() != null
                && dto.getDireccion().getLocalidad().getId().longValue() > 0) {
            direccionCCBusiness.create(dto.getDireccion());
        }
    }

    @Override
    protected void beforeModify(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validate(dto);
        if (dto.getDireccion() != null && dto.getDireccion().getLocalidad() != null && dto.getDireccion().getLocalidad().getId() != null
                && dto.getDireccion().getLocalidad().getId().longValue() > 0) {
            if (dto.getDireccion().getId() != null && dto.getDireccion().getId().longValue() > 0) {
                direccionCCBusiness.modify(dto.getDireccion());
            } else {
                direccionCCBusiness.create(dto.getDireccion());
            }

        }
    }

    @Override
    protected void beforeDelete(IVProveedorCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_VAL_DELETE));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    private void validate(IVProveedorCCDTO dto) throws RuleException, BusinessException {

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_CC_VAL_NAME));
        }

        // if (!StringUtils.isBlank(dto.getTxtCcc())) {
        // String nc = StringUtils.replace(StringUtils.replace(dto.getTxtCcc(), "-", ""), " ", "");
        // if (!ValidateCCCIBAN.instance.validarIBAN(nc)) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_CC_VAL_CCC));
        // } else {
        // dto.setTxtCcc(nc);
        // }
        // }

        if (!StringUtils.isBlank(dto.getTxtCcc())) {
            String ccc = StringUtils.upperCase(StringUtils.replace(StringUtils.replace(dto.getTxtCcc(), " ", ""), "-", ""));

            if (!StringUtils.isBlank(ccc) && ccc.length() == 20 && ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                ccc = ValidateCCCIBAN.instance.getIBAN(ccc);
            }

            if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_CC_VAL_CCC));
            } else {
                dto.setTxtCcc(ccc);
            }
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IV_PROVEEDOR_CC_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

    }

    /**
     * @return the direccionCCBusiness
     */
    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    /**
     * @param direccionCCBusiness
     *            the direccionCCBusiness to set
     */
    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }
}
