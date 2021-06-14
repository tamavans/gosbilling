package es.gossan.gosbilling.direcciones;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipoCalle {

    @Autowired(required = true)
    private ITipoCalleCCBusiness tipoCalleCCBusiness;

    private TipoCalleCCDTO createElment() {
        return new TipoCalleCCDTO(null, "%");
    }

    @Test
    public void t40FindAll() {
        List<TipoCalleCCDTO> list = null;
        try {
            list = tipoCalleCCBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TipoCalleCCDTO> list = null;
        try {
            list = tipoCalleCCBusiness.find(createElment());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TipoCalleCCDTO searchit = null;
        try {

            searchit = tipoCalleCCBusiness.findById(new TipoCalleCCDTO(1l, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
    }
}
