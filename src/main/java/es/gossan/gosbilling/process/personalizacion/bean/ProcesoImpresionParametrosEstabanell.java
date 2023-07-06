package es.gossan.gosbilling.process.personalizacion.bean;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IFacturaConceptoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;

public class ProcesoImpresionParametrosEstabanell implements IProcesoImpresionParametros {

    private static final long COD_CONCEPTO_LLAMADAS = 2000L;
    private IParamGSBusiness paramGSBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private IFacturaConceptoBIBusiness facturaConceptosBIBusiness;

    @Override
    public void init() {
        // Inicializacion

        if (ContextLoader.getCurrentWebApplicationContext() != null) {
            paramGSBusiness = (IParamGSBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS);
            clientesBIBusiness = (IClientesBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_BI_BUSINESS);
            facturaBIBusiness = (IFacturaBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.FACTURAS_BUSINESS);
            facturaConceptosBIBusiness = (IFacturaConceptoBIBusiness) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.FACTURAS_CONCEPTOS_BUSINESS);
        }
    }

    public ProcesoImpresionParametrosEstabanell(IParamGSBusiness paramGSBusiness, IClientesBIBusiness clientesBIBusiness,
            IFacturaBIBusiness facturaBIBusiness, IFacturaConceptoBIBusiness facturaConceptosBIBusiness) {
        super();
        this.paramGSBusiness = paramGSBusiness;
        this.clientesBIBusiness = clientesBIBusiness;
        this.facturaBIBusiness = facturaBIBusiness;
        this.facturaConceptosBIBusiness = facturaConceptosBIBusiness;
    }

    @Override
    public void update(Locale locale, FacturaBIDTO f, Map<String, String> map) throws BusinessException, RuleException {
        SimpleDateFormat formatMonthName = new SimpleDateFormat("MMMMM", locale);

        map.put("mes", StringUtils.capitalize(formatMonthName.format(f.getFecEmision()).toLowerCase()));

        FacturaConceptoBIDTO facturaConceptoConsumoFiltro = new FacturaConceptoBIDTO();
        facturaConceptoConsumoFiltro.setFactura(new FacturaBIDTO(f.getId()));
        facturaConceptoConsumoFiltro.setListConceptos(Arrays.asList(COD_CONCEPTO_LLAMADAS));
        List<FacturaConceptoBIDTO> listFacturasConceptoConsumo = facturaConceptosBIBusiness.find(facturaConceptoConsumoFiltro);

        Double importeConsumos = 0d;
        if (listFacturasConceptoConsumo != null) {
            for (FacturaConceptoBIDTO facturaConceptoConsumo : listFacturasConceptoConsumo) {
                if (facturaConceptoConsumo.getImpConcepto() != null) {
                    importeConsumos += facturaConceptoConsumo.getImpConcepto();
                }
            }
        }

        map.put("consumos", NumberFormat.getCurrencyInstance().format(importeConsumos));

        ClientesBIDTO clienteBI = null;

        if (f.getCodCliente() != null) {
            ClientesBIDTO filterdto = new ClientesBIDTO(f.getCodCliente());
            filterdto.setCodPeriodo(f.getCodPeriodo());
            List<ClientesBIDTO> clientesbiList = clientesBIBusiness.find(filterdto);

            if (clientesbiList != null && clientesbiList.size() == 1) {
                clienteBI = clientesbiList.get(0);
            } else {
                clienteBI = clientesBIBusiness.findById(filterdto);
            }
        }

        String catCliente = StringUtils.EMPTY;
        if (clienteBI != null && clienteBI.getCatCliente() != null && clienteBI.getCatCliente().getId() != null) {
            catCliente = String.valueOf(clienteBI.getCatCliente().getId());
        }

        map.put("cat", catCliente);

        FacturaBIDTO factura = facturaBIBusiness.findById(f);

        map.put("direccion", factura.getTxtCalle());
        map.put("importe", NumberFormat.getCurrencyInstance().format(factura.getTotFactura()));

        map.put("inline-logo", "/home/gossan/resources/impresion/MAIL/logoEstabanell.png");
        map.put("inline-PUAM_Cat", "/home/gossan/resources/impresion/MAIL/PUAM_Cat.png");
        map.put("inline-PUAM_Cast", "/home/gossan/resources/impresion/MAIL/PUAM_Cast.png");
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public IFacturaBIBusiness getFacturaBIBusiness() {
        return facturaBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public IFacturaConceptoBIBusiness getFacturaConceptosBIBusiness() {
        return facturaConceptosBIBusiness;
    }

    public void setFacturaConceptosBIBusiness(IFacturaConceptoBIBusiness facturaConceptosBIBusiness) {
        this.facturaConceptosBIBusiness = facturaConceptosBIBusiness;
    }

}
