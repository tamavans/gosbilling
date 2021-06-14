package es.gossan.gosbilling.direcciones;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.cc.business.ICallejeroCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.CallejeroCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCallejero {

    @Autowired(required = true)
    private ICallejeroCCBusiness callejeroCCBusiness;

    private CallejeroCCDTO createElment() {
        CallejeroCCDTO c = new CallejeroCCDTO();
        c.setCodLocalidad(30600l);
        return c;
    }

    @Test
    public void t40FindAll() {
        List<CallejeroCCDTO> list = null;
        try {
            list = callejeroCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<CallejeroCCDTO> list = null;
        try {
            list = callejeroCCBusiness.find(createElment());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }
}
