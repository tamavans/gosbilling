/**
 * 
 */
package es.gossan.gosbilling.facturas.bi.test;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.dto.FacturaSimulacionBIDTO;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class EliminarFacturasSimuladasTest {

    @Autowired(required = true)
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;

    @Test
    public void eliminarTodasFacturasSimuladas() {
        try {
            facturaSimulacionBIBusiness.borrarTodasSimulaciones();
            Long value = facturaSimulacionBIBusiness.facturasProcesadas(new FacturaSimulacionBIDTO());
            Assert.assertTrue(value == null || value.longValue() == 0);
        } catch (Exception ex) {
            Assert.assertTrue(false);
            ex.printStackTrace();
        }
    }

}
