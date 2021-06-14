/**
 * 
 */
package es.gossan.gosbilling.comercial.mk.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.comercial.mk.business.IServiciosMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestServiciosMK {

    @Autowired(required = true)
    private IServiciosMKBusiness serviciosMKBusiness;

    @Test
    public void t40FindAll() {
        List<ServiciosMKDTO> list = null;
        try {
            list = serviciosMKBusiness.findAll(null);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ServiciosMKDTO> list = null;
        try {
            ServiciosMKDTO dto = new ServiciosMKDTO();
            dto.setName("%a%");
            list = serviciosMKBusiness.find(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        ServiciosMKDTO item = null;
        try {
            item = new ServiciosMKDTO(1l, null);
            item = serviciosMKBusiness.findById(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
