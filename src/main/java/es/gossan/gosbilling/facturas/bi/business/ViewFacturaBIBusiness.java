package es.gossan.gosbilling.facturas.bi.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ViewFacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ViewFacturaBIMapper;

public class ViewFacturaBIBusiness extends AdapterBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> implements IViewFacturaBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -5203983206708615196L;

    private ICarteraCOBusiness carteraCOBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(ViewFacturaBIDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getNumFactinterno() == null || dto.getTipoFactura() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    public List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException {
        List<ViewFacturaBIDTO> list = null;
        List<CarteraCODTO> carteraList = null;

        if (dto != null && dto.getCodCliente() != null) {
            try {
                list = getDao().findFacturasByCliente(dto);

                for (ViewFacturaBIDTO viewFacturaLoop : list) {
                    carteraList = carteraCOBusiness.find(new CarteraCODTO(new FacturaBIDTO(viewFacturaLoop.getNumFactinterno())));

                    viewFacturaLoop.setImporteEnCartera(0d);

                    for (CarteraCODTO carteraLoop : carteraList) {
                        viewFacturaLoop.setImporteEnCartera(viewFacturaLoop.getImporteEnCartera() + carteraLoop.getImpDebe());
                    }
                }
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), new Exception("findFacturasByCliente"));
        }
        return list;
    }

    public final ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public final void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }
}