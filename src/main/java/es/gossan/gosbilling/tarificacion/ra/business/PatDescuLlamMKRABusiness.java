package es.gossan.gosbilling.tarificacion.ra.business;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.mapper.PatDescuLlamMKRAMapper;

public class PatDescuLlamMKRABusiness extends AdapterBasicBusiness<PatDescuLlamMKRADTO, PatDescuLlamMKRAMapper> implements IPatDescuLlamMKRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -390815363009537251L;

    private IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PatDescuLlamMKRADTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getImpPrecio() == null || dto.getImpPrecio().doubleValue() < 0) {
            dto.setImpPrecio(0d);
        }
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }
    }

    @Override
    protected void afterCreate(PatDescuLlamMKRADTO dto, PatDescuLlamMKRADTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                item.setPatronDescuento(dto);
                descuLlamadaMKRABusiness.create(item);
            }
        }
    }

    @Override
    protected void beforeModify(PatDescuLlamMKRADTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        DescuLlamadaMKRADTO ele = new DescuLlamadaMKRADTO();
        ele.setPatronDescuento(dto);
        this.descuLlamadaMKRABusiness.delete(ele); // limpiamos y seteamos lo nuevo.

        if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
            for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                item.setPatronDescuento(dto);
                descuLlamadaMKRABusiness.create(item);
            }
        }
        if (dto.getImpPrecio() == null || dto.getImpPrecio().doubleValue() < 0) {
            dto.setImpPrecio(0d);
        }
        if (dto.getIndVisible() == null) {
            dto.setIndVisible(1);
        }
    }

    /**
     * @return the descuLlamadaMKRABusiness
     */
    public IDescuLlamadaMKRABusiness getDescuLlamadaMKRABusiness() {
        return descuLlamadaMKRABusiness;
    }

    /**
     * @param descuLlamadaMKRABusiness
     *            the descuLlamadaMKRABusiness to set
     */
    public void setDescuLlamadaMKRABusiness(IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness) {
        this.descuLlamadaMKRABusiness = descuLlamadaMKRABusiness;
    }

}