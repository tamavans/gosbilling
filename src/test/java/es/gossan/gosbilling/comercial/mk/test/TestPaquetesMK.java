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

import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;

/**
 * @author jmsanchezmartagon
 * 
 */

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPaquetesMK {

    @Autowired(required = true)
    private IPaquetesMKBusiness paquetesMKBusiness;

    @Test
    public void t40FindAll() {
        List<PaquetesMKDTO> list = null;
        try {
            list = paquetesMKBusiness.findAll(null);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<PaquetesMKDTO> list = null;
        try {
            PaquetesMKDTO dto = new PaquetesMKDTO();
            dto.setName("%a%");
            list = paquetesMKBusiness.find(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        PaquetesMKDTO item = null;
        try {
            item = new PaquetesMKDTO(1l);
            item = paquetesMKBusiness.findById(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
