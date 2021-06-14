package es.gossan.gosbilling.bi.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.ICatImpositivaBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestCatImpositivaBI {

    @Autowired(required = true)
    private ICatImpositivaBIBusiness catImpositivaBIBusiness;

    @Test
    public void t40FindAll() {
        List<CatImpositivaBIDTO> list = null;
        try {
            list = catImpositivaBIBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<CatImpositivaBIDTO> list = null;
        try {
            CatImpositivaBIDTO dto = new CatImpositivaBIDTO();
            dto.setName("%o%");
            list = catImpositivaBIBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        CatImpositivaBIDTO item = null;
        try {
            item = new CatImpositivaBIDTO(1l);
            item = catImpositivaBIBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
