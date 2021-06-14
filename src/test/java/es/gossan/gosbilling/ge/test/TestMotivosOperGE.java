package es.gossan.gosbilling.ge.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.ge.business.IMotivosOperGEBusiness;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestMotivosOperGE {

    @Autowired(required = true)
    private IMotivosOperGEBusiness motivosOperGEBusiness;

    @Test
    public void t40FindAll() {
        List<MotivosOperGEDTO> list = null;
        try {
            list = motivosOperGEBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<MotivosOperGEDTO> list = null;
        try {
            MotivosOperGEDTO dto = new MotivosOperGEDTO();
            dto.setCodOperacion(1l);
            list = motivosOperGEBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        MotivosOperGEDTO item = null;
        try {
            item = new MotivosOperGEDTO();
            item.setId(1l);
            item = motivosOperGEBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
