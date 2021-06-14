package es.gossan.gosbilling.factura.bi.test;

import java.util.Date;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestFacturasSimuladas {

    @Autowired(required = true)
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;

    public TestFacturasSimuladas() {
    }

    @Test
    public void t50find() {
        try {
            FacturaSimulacionBIDTO dto = new FacturaSimulacionBIDTO();
            dto.setTxtNombre("%");
            dto.setTxtApellido("%");
            dto.setTxtLastApellido("%");
            dto.setNumFactura("%");
            dto.setEstado(3);
            dto.setImporteMin(0d);
            dto.setImporteMax(9999999999999999999d);
            dto.setCodPeriodo(1l);
            dto.setIndFormapago(1l);
            dto.setFecEmisionDesde(new Date());
            dto.setFecEmisionHasta(new Date());
            dto.setFecVencimientoDesde(new Date());
            dto.setFecVencimientoHasta(new Date());
            facturaSimulacionBIBusiness.find(dto);
            dto = new FacturaSimulacionBIDTO();
            facturaSimulacionBIBusiness.find(dto);
            Assert.assertFalse(false);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertFalse(true);
        }
    }
}
