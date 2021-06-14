package es.gossan.gosbilling.comercial.mk.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPaquetesServicios {

    @Autowired(required = true)
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;

    @Test
    public void t401FindAll() {
        List<PaqueteServicioMKDTO> list = null;
        try {
            list = paqueteServicioMKBusiness.findAll(null);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t402Find() {
        List<PaqueteServicioMKDTO> list = null;
        try {
            PaqueteServicioMKDTO dto = new PaqueteServicioMKDTO();
            dto.setName("%a%");
            list = paqueteServicioMKBusiness.find(dto);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t403FindById() {
        PaqueteServicioMKDTO item = null;
        try {
            item = new PaqueteServicioMKDTO();
            item.setId(4l);
            item.setServicio(new ServiciosMKDTO(10l, null));
            item.setPaquete(new PaquetesMKDTO(109l));
            item = paqueteServicioMKBusiness.findById(item);
        } catch (Exception e) {
            Assert.assertTrue(e.getMessage(), false);
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
    }
}
