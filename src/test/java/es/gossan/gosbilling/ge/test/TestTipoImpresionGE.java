package es.gossan.gosbilling.ge.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.ge.business.ITipoImpresionGEBusiness;
import es.gossan.gosbilling.ge.dto.TipoImpresionGEDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipoImpresionGE {

    @Autowired(required = true)
    private ITipoImpresionGEBusiness tipoImpresionGEBusiness;

    @Test
    public void t40FindAll() {
        List<TipoImpresionGEDTO> list = null;
        try {
            list = tipoImpresionGEBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TipoImpresionGEDTO> list = null;
        try {
            TipoImpresionGEDTO dto = new TipoImpresionGEDTO();
            dto.setName("%a%");
            list = tipoImpresionGEBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TipoImpresionGEDTO item = null;
        try {
            item = new TipoImpresionGEDTO(1l, null);
            item = tipoImpresionGEBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
