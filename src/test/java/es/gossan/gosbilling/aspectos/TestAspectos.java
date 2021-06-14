package es.gossan.gosbilling.aspectos;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IViewFacturaBIBusiness;

/**
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAspectos {

    @Autowired(required = true)
    private IViewFacturaBIBusiness viewFacturaBIBusiness;

    public TestAspectos() {
    }

    @Test
    public void t40FindAll() {
        try {
            viewFacturaBIBusiness.findFacturasByCliente(null);
            Assert.assertFalse(true);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertFalse(false);
        }

    }
}
