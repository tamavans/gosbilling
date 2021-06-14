package es.gossan.gosbilling.factura.bi.test;

import java.util.Date;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestFacturasBI {

    @Autowired(required = true)
    private IFacturaBIBusiness facturaBIBusiness;

    public TestFacturasBI() {
    }
 
    @Test
    public void t50find() {
        try {
            FacturaBIDTO dto = new FacturaBIDTO();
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
            facturaBIBusiness.find(dto);
            dto = new FacturaBIDTO();
            facturaBIBusiness.find(dto);
            Assert.assertFalse(false);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertFalse(true);
        }
    }

}
