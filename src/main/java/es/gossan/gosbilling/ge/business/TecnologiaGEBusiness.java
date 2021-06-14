package es.gossan.gosbilling.ge.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.ge.dto.TecnologiaAtributoGEDTO;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.ge.mapper.TecnologiaGEMapper;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;

public class TecnologiaGEBusiness extends AdapterBasicBusiness<TecnologiaGEDTO, TecnologiaGEMapper> implements ITecnologiaGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7400621026585697142L;

    private ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void afterCreate(TecnologiaGEDTO dto, TecnologiaGEDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AtributosDTO atr : dto.getAtributos()) {
                tecnologiaAtributoGEBusiness.create(new TecnologiaAtributoGEDTO(created.getId(), atr.getId()));
            }
        }
    }

    @Override
    protected void beforeDelete(TecnologiaGEDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        tecnologiaAtributoGEBusiness.delete(new TecnologiaAtributoGEDTO().setCodTecnologiaObject(dto.getId()));

    }

    @Override
    protected void afterModify(TecnologiaGEDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        tecnologiaAtributoGEBusiness.delete(new TecnologiaAtributoGEDTO().setCodTecnologiaObject(dto.getId()));

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (AtributosDTO atr : dto.getAtributos()) {
                tecnologiaAtributoGEBusiness.create(new TecnologiaAtributoGEDTO(dto.getId(), atr.getId()));
            }
        }
    }

    public ITecnologiaAtributoGEBusiness getTecnologiaAtributoGEBusiness() {
        return tecnologiaAtributoGEBusiness;
    }

    public void setTecnologiaAtributoGEBusiness(ITecnologiaAtributoGEBusiness tecnologiaAtributoGEBusiness) {
        this.tecnologiaAtributoGEBusiness = tecnologiaAtributoGEBusiness;
    }

}
