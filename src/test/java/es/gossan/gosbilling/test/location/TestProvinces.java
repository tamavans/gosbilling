/**
 * 
 */
package es.gossan.gosbilling.test.location;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestProvinces {

    @Autowired(required = true)
    private IProvinciaGEBusiness provinceBusiness;

    @Test
    public void findAll() {
        List<ProvinciaGEDTO> list = null;
        try {
            list = provinceBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
        Assert.assertNotNull(list.get(0).getPaisGEDTO());
        Assert.assertNotNull(list.get(0).getPaisGEDTO().getId());
    }

    @Test
    public void find() {
        List<ProvinciaGEDTO> list = null;
        try {
            list = provinceBusiness.find(new ProvinciaGEDTO(null, "%se%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
        Assert.assertNotNull(list.get(0).getPaisGEDTO());
        Assert.assertNotNull(list.get(0).getPaisGEDTO().getId());
    }

    @Test
    public void findById() {
        ProvinciaGEDTO item = null;
        try {
            item = provinceBusiness.findById(new ProvinciaGEDTO(1L, null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getPaisGEDTO());
        Assert.assertNotNull(item.getPaisGEDTO().getName());
    }

    /**
     * @return the provinceBusiness
     */
    public IProvinciaGEBusiness getProvinceBusiness() {
        return provinceBusiness;
    }

    /**
     * @param provinceBusiness
     *            the provinceBusiness to set
     */
    public void setProvinceBusiness(IProvinciaGEBusiness provinceBusiness) {
        this.provinceBusiness = provinceBusiness;
    }

}
