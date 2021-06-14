package es.gossan.gosbilling.almacen.cc.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOAbonadoCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOCCMapper;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;

public class IVCTOCCBusiness extends AdapterBasicBusiness<IVCTOCCDTO, IVCTOCCMapper> implements IIVCTOCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 5221124888924950906L;
    private static final Logger logger = Logger.getLogger(IVCTOCCBusiness.class);

    private IDireccionCCBusiness direccionCCBusiness;
    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    private IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness;

    @Override
    public void init() {
    }

    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    @Override
    protected void beforeCreate(IVCTOCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        validar(dto);

        direccionCCBusiness.create(dto.getDireccion());
    }

    @Override
    protected void afterCreate(IVCTOCCDTO dto, IVCTOCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        IVCTOModeloCCDTO modelo = ivCTOModeloCCBusiness.findById(dto.getModelo());
        if (modelo == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_MODELO));
        }
        IVCTOAbonadoCCDTO ctoAbonado = null;
        for (int i = 1; i <= modelo.getNumPuertos(); i++) {
            ctoAbonado = new IVCTOAbonadoCCDTO();
            ctoAbonado.setCto(created);
            ctoAbonado.setPuerto(i);
            ctoAbonado.setAbonado(new AbonadosCCDTO());
            ivCTOAbonadoCCBusiness.create(ctoAbonado);
        }
        ctoAbonado = null;
    }

    @Override
    protected void beforeModify(IVCTOCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);
        validar(dto);
        direccionCCBusiness.modify(dto.getDireccion());
    }

    @Override
    protected void beforeDelete(IVCTOCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        try {
            if (getDao().enUso(dto) > 0)
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_EN_USO));
        } catch (RuleException re) {
            throw re;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        ivCTOAbonadoCCBusiness.delete(new IVCTOAbonadoCCDTO(dto));
    }

    @Override
    public Integer equiposDisponibles() throws BusinessException {
        try {
            return getDao().equiposDisponibles();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void validar(IVCTOCCDTO dto) throws RuleException {
        if (StringUtils.isBlank(dto.getTxtReferencia())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA));
        }
        if (dto.getModelo() == null || dto.getModelo().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_MODELO));
        }
        if (dto.getDireccion() == null || dto.getDireccion().getLocalidad() == null || dto.getDireccion().getLocalidad().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_DIRECCION));
        }
        if (dto.getTipoInstalacion() == null || dto.getTipoInstalacion().getId() == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_TIPO));
        }
        if (StringUtils.isBlank(dto.getTxtFibra())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_FIBRA));
        }

        try {
            if (getDao().consultaReferencia(dto) > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA));
            }
        } catch (RuleException re) {
            throw re;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_CTO_MODELO_REQ_REFERENCIA_UNICA), ex);
        }
    }

    public List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws BusinessException {
        try {
            return getDao().findAvailable(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    public IIVCTOModeloCCBusiness getIvCTOModeloCCBusiness() {
        return ivCTOModeloCCBusiness;
    }

    public void setIvCTOModeloCCBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        this.ivCTOModeloCCBusiness = ivCTOModeloCCBusiness;
    }

    public IIVCTOAbonadoCCBusiness getIvCTOAbonadoCCBusiness() {
        return ivCTOAbonadoCCBusiness;
    }

    public void setIvCTOAbonadoCCBusiness(IIVCTOAbonadoCCBusiness ivCTOAbonadoCCBusiness) {
        this.ivCTOAbonadoCCBusiness = ivCTOAbonadoCCBusiness;
    }

}