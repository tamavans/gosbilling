package es.gossan.gosbilling.param.sp.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTrabajosSP {

    @Autowired(required = true)
    private ITrabajosSPBusiness trabajosSPBusiness;

    @Test
    public void t00Create() {
        TrabajosSPDTO item = null;
        try {
            item = trabajosSPBusiness.create(new TrabajosSPDTO(0L, "TestPrueba" + (new Date()).toString(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        TrabajosSPDTO item = null;
        try {
            item = trabajosSPBusiness.create(new TrabajosSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null, null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setOrder(15);
            item.setPresetTime(510);
            item = trabajosSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getOrder());
        Assert.assertNotNull(item.getPresetTime());
    }

    @Test
    public void t20Delete() {
        TrabajosSPDTO item = null;
        try {
            item = trabajosSPBusiness.create(new TrabajosSPDTO(0L, "TO DEL " + (new Date()).toString(), null, null));
            trabajosSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<TrabajosSPDTO> list = null;
        try {
            list = trabajosSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TrabajosSPDTO> list = null;
        try {
            list = trabajosSPBusiness.find(new TrabajosSPDTO(null, "%t%", null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TrabajosSPDTO item = null;
        TrabajosSPDTO searchit = null;
        try {
            item = trabajosSPBusiness.create(new TrabajosSPDTO(0L, "SEARCH BY ID " + (new Date()).toString(), 1, null));

            searchit = trabajosSPBusiness.findById(new TrabajosSPDTO(item.getId(), null, null, null));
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
     * @return the trabajosSPBusiness
     */
    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

}
