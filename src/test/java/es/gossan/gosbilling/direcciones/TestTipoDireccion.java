package es.gossan.gosbilling.direcciones;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.cc.business.ITipoDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipoDireccion {

    @Autowired(required = true)
    private ITipoDireccionCCBusiness tipoDireccionCCBusiness;

    private TipoDireccionCCDTO createElment() {
        return new TipoDireccionCCDTO(null, "%");
    }

    @Test
    public void t40FindAll() {
        List<TipoDireccionCCDTO> list = null;
        try {
            list = tipoDireccionCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TipoDireccionCCDTO> list = null;
        try {
            list = tipoDireccionCCBusiness.find(createElment());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TipoDireccionCCDTO searchit = null;
        try {

            searchit = tipoDireccionCCBusiness.findById(new TipoDireccionCCDTO(1l, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
    }
}
