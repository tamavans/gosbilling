package es.gossan.gosbilling.param.sp.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPrioridadesSP {

    @Autowired(required = true)
    private IPrioridadesSPBusiness prioridadesSPBusiness;

    @Test
    public void t00Create() {
        PrioridadesSPDTO item = null;
        try {
            item = prioridadesSPBusiness.create(new PrioridadesSPDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        PrioridadesSPDTO item = null;
        try {
            item = prioridadesSPBusiness.create(new PrioridadesSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setOrder(15);
            item = prioridadesSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getOrder());
    }

    @Test
    public void t20Delete() {
        PrioridadesSPDTO item = null;
        try {
            item = prioridadesSPBusiness.create(new PrioridadesSPDTO(0L, "TO DEL " + (new Date()).toString(), null));
            prioridadesSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<PrioridadesSPDTO> list = null;
        try {
            list = prioridadesSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<PrioridadesSPDTO> list = null;
        try {
            list = prioridadesSPBusiness.find(new PrioridadesSPDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        PrioridadesSPDTO item = null;
        PrioridadesSPDTO searchit = null;
        try {
            item = prioridadesSPBusiness.create(new PrioridadesSPDTO(0L, "SEARCH BY ID " + (new Date()).toString(), 1));

            searchit = prioridadesSPBusiness.findById(new PrioridadesSPDTO(item.getId(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getOrder());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getOrder().equals(item.getOrder()));

    }

    /**
     * @return the prioridadesSPBusiness
     */
    public IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    /**
     * @param prioridadesSPBusiness
     *            the prioridadesSPBusiness to set
     */
    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

}
