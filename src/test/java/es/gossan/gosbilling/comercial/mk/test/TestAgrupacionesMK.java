package es.gossan.gosbilling.comercial.mk.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.comercial.mk.business.IAgrupacionesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAgrupacionesMK {

    @Autowired(required = true)
    private IAgrupacionesMKBusiness agrupacionesMKBusiness;

    @Test
    public void t40FindAll() {
        List<AgrupacionesMKDTO> list = null;
        try {
            list = agrupacionesMKBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<AgrupacionesMKDTO> list = null;
        try {
            AgrupacionesMKDTO dto = new AgrupacionesMKDTO();
            dto.setName("%a%");
            list = agrupacionesMKBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        AgrupacionesMKDTO item = null;
        try {
            item = new AgrupacionesMKDTO(1l, null);
            item = agrupacionesMKBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t40ObtenerOfertas() {
        AgrupacionesMKDTO dto = null;
        List<AgrupacionesMKDTO> list = null;
        try {
            dto = new AgrupacionesMKDTO();
            dto.setCodPaquete(5l);
            list = agrupacionesMKBusiness.obtenerOfertas(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
    }
}
