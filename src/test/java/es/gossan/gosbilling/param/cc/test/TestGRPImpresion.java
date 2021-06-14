/**
 * 
 */
package es.gossan.gosbilling.param.cc.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestGRPImpresion {

    @Autowired(required = true)
    private IGRPImpresionBusiness grpImpresionBusiness;

    @Test
    public void t00Create() {
        GRPImpresionDTO item = null;
        try {
            item = grpImpresionBusiness.create(new GRPImpresionDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        GRPImpresionDTO item = null;
        try {
            item = grpImpresionBusiness.create(new GRPImpresionDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setOrder(15);
            item = grpImpresionBusiness.modify(item);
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
        GRPImpresionDTO item = null;
        try {
            item = grpImpresionBusiness.create(new GRPImpresionDTO(0L, "TO DEL " + (new Date()).toString(), null));
            grpImpresionBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<GRPImpresionDTO> list = null;
        try {
            list = grpImpresionBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<GRPImpresionDTO> list = null;
        try {
            list = grpImpresionBusiness.find(new GRPImpresionDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        GRPImpresionDTO item = null;
        GRPImpresionDTO searchit = null;
        try {
            item = grpImpresionBusiness.create(new GRPImpresionDTO(0L, "SEARCH BY ID " + (new Date()).toString(), 1));

            searchit = grpImpresionBusiness.findById(new GRPImpresionDTO(item.getId(), null, null));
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

}
