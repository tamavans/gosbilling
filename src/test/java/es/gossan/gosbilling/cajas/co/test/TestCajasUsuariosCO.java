package es.gossan.gosbilling.cajas.co.test;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasUsuariosCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.cajas.co.dto.CajasUsuariosCODTO;

/**
 * Test de cajas
 * 
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCajasUsuariosCO {

    @Autowired(required = true)
    private ICajasCOBusiness cajasCOBusiness;

    @Autowired(required = true)
    private ICajasUsuariosCOBusiness cajasUsuariosCOBusiness;
    private CajasCODTO cajaUno;

    @Before
    public void init() {
        cajaUno = new CajasCODTO();
        cajaUno.setName("Caja Test Usuarios Uno");
        try {
            cajasCOBusiness.create(cajaUno);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }
    }

    @Test
    public void t00Create() {
        CajasUsuariosCODTO item = null;
        try {
            item = new CajasUsuariosCODTO();
            item.setCodCaja(cajaUno.getId());
            item.setTxtUsuario("root");
            item = cajasUsuariosCOBusiness.create(item);
            item.setTxtUsuario("test");
            item = cajasUsuariosCOBusiness.create(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getCodCaja());
        Assert.assertNotNull(item.getTxtUsuario());
    }

    @Test
    public void t20Delete() {
        CajasUsuariosCODTO item = null;
        try {
            item = new CajasUsuariosCODTO();
            item.setCodCaja(cajaUno.getId());
            item.setTxtUsuario("test");
            cajasUsuariosCOBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

}
