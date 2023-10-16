package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness.Filters;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public abstract class DevolucionAbstractDecorator implements IDevolucionesBancarias {

    private static final Logger logger = Logger.getLogger(DevolucionAbstractDecorator.class);

    protected IParamGSBusiness paramGSBusiness;
    protected IFacturaBIBusiness facturaBIBusiness;
    protected IClienteCCBusiness clienteCCBusiness;

    private IDevolucionesBancarias componenteDevolucion;

    protected List<Long> seriesFacturacionListaNegra = new ArrayList<>();

    protected void comprobarRequisitosDecorador(DevolucionDTO dto) throws RuleException {
    }

    protected abstract ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException;

    /**
     * Carga los parámetros de la funcionalidad atendiendo a las característica de la devolución
     */
    protected abstract void cargarParametros(Filters paramFilters);

    @Override
    public void comprobarRequisitos(DevolucionDTO dto) throws RuleException {
        this.componenteDevolucion.comprobarRequisitos(dto);
        comprobarRequisitosDecorador(dto);
    }

    @Override
    public ErroresRecepcionCSBDTO aplicarDevolucion(DevolucionDTO dto) throws BusinessException, RuleException {
        ErroresRecepcionCSBDTO error = componenteDevolucion.aplicarDevolucion(dto);

        if (error == null) {
            NumSerieBIDTO serie = null;
            FacturaBIDTO factura = null;
            ClienteCCDTO cliente = null;

            if (dto.getCartera() != null && dto.getCartera().getId() != null) {
                cliente = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCartera().getCodCliente()));

                // Si la factura está informada obtenemos la serie de esta, en otro caso la obtenemos del cliente
                if (dto.getCartera().getFactura() != null && dto.getCartera().getFactura().getId() != null) {
                    factura = facturaBIBusiness.findById(dto.getCartera().getFactura());
                    serie = factura.getNumSerieBIDTO();
                } else {
                    serie = cliente.getNumSerie();
                }
            }

            if (!enSeriesFacturacionListaNegra(serie)) {
                Filters paramFilters = null;

                if (serie != null) {
                    paramFilters = new Filters();
                    paramFilters.setCodNumSerie(serie.getId());
                }

                if (factura != null) {
                    if (paramFilters == null)
                        paramFilters = new Filters();

                    paramFilters.setIndTipoDocumento(factura.getTipDocum());
                    paramFilters.setFechaEmision(factura.getFecEmision());
                }

                if (cliente != null) {
                    if (paramFilters == null)
                        paramFilters = new Filters();

                    paramFilters.setCodCatCliente(cliente.getCatCliente().getId());
                }

                cargarParametros(paramFilters);

                error = aplicarDevolucionDecorador(dto);
            }
        }

        return error;
    }

    protected void cargarSeriesFacturacionListaNegra(FinalParamGSEnum finalParam) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(finalParam);
            if (param != null) {
                String[] valorMultiple = param.getValorMultiple();

                if (valorMultiple != null) {
                    for (String valor : valorMultiple) {
                        seriesFacturacionListaNegra.add(Long.parseLong(valor.trim()));
                    }
                }
            }
        } catch (Exception ex) {
            logger.warn(ex.getMessage(), ex);
        }
    }

    /**
     * Indica si una serie de facturación está en la lista negra del decorador
     * 
     * @param serie
     *            Serie de facturación
     * @return True si está en la lista negra y false en caso contrario
     */
    private boolean enSeriesFacturacionListaNegra(NumSerieBIDTO serie) {
        if (!seriesFacturacionListaNegra.isEmpty() && serie != null) {
            return seriesFacturacionListaNegra.contains(serie.getId());
        }

        return false;
    }

    public void setComponenteDevolucion(IDevolucionesBancarias componenteDevolucion) {
        this.componenteDevolucion = componenteDevolucion;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }
}
