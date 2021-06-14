package es.gossan.gosbilling.cajas.co.test;

import java.util.List;
import java.util.UUID;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;

/**
 * Test de cajas
 * 
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCajasCO {

    @Autowired(required = true)
    private ICajasCOBusiness cajasCOBusiness;

    @Test
    public void t00Create() {
        CajasCODTO item = null;
        try {
            item = cajasCOBusiness.create(crearItem());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getFecCreacion());
    }

    @Test
    public void t10Update() {
        CajasCODTO item = null;
        try {
            item = cajasCOBusiness.create(crearItem());
            item.setIndDefecto(10);
            item.setName("Update " + String.valueOf(System.currentTimeMillis()));
            item = cajasCOBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }

    @Test
    public void t20Delete() {
        CajasCODTO item = null;
        try {
            item = cajasCOBusiness.create(crearItem());
            cajasCOBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40Find() {
        List<CajasCODTO> list = null;
        try {
            CajasCODTO dto = new CajasCODTO();
            dto.setName("%a%");
            list = cajasCOBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindAll() {
        List<CajasCODTO> list = null;
        try {
            list = cajasCOBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    private CajasCODTO crearItem() {
        CajasCODTO item = new CajasCODTO();
        item.setDescription("Descripción: " + UUID.randomUUID().toString());
        item.setName("Caja " + String.valueOf(System.nanoTime()));
        item.setIndDefecto(null);
        return item;
    }
}
