package es.gossan.gosbilling.ge.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.ge.business.IProductoGEBusiness;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestProductoGE {

    @Autowired(required = true)
    private IProductoGEBusiness productoGEBusiness;

    @Test
    public void t40FindAll() {
        List<ProductoGEDTO> list = null;
        try {
            list = productoGEBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<ProductoGEDTO> list = null;
        try {
            ProductoGEDTO dto = new ProductoGEDTO();
            dto.setName("%a%");
            list = productoGEBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        ProductoGEDTO item = null;
        try {
            item = new ProductoGEDTO(2l, null);
            item = productoGEBusiness.findById(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }
}
