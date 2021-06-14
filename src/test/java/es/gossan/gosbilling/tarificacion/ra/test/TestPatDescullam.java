package es.gossan.gosbilling.tarificacion.ra.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPatDescullam {

    @Autowired(required = true)
    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;

    @Test
    public void t40FindAll() {
        List<PatDescuLlamMKRADTO> list = null;
        try {
            list = patDescuLlamMKRABusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<PatDescuLlamMKRADTO> list = null;
        try {
            PatDescuLlamMKRADTO dto = new PatDescuLlamMKRADTO();
            dto.setName("%a%");
            list = patDescuLlamMKRABusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        PatDescuLlamMKRADTO item = null;
        try {
            item = new PatDescuLlamMKRADTO(1l, null);

            item = patDescuLlamMKRABusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getName());
    }
}
