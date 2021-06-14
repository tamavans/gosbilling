/**
 * 
 */
package es.gossan.gosbilling.param.sp.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTiposSP {

    @Autowired(required = true)
    private ITiposSPBusiness tiposSPBusiness;

    @Test
    public void t00Create() {
        TiposSPDTO item = null;
        try {
            item = tiposSPBusiness.create(new TiposSPDTO(0L, "TestPrueba" + (new Date()).toString(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        TiposSPDTO item = null;
        try {
            item = tiposSPBusiness.create(new TiposSPDTO(0L, "Antes de Actualizar_" + (new Date()).toString(), null));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item.setDescription("Actualizando la desc de null  a texto");
            item = tiposSPBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
        Assert.assertNotNull(item.getDescription());
    }

    @Test
    public void t20Delete() {
        TiposSPDTO item = null;
        try {
            item = tiposSPBusiness.create(new TiposSPDTO(0L, "TO DEL " + (new Date()).toString(), null));
            tiposSPBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<TiposSPDTO> list = null;
        try {
            list = tiposSPBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TiposSPDTO> list = null;
        try {
            list = tiposSPBusiness.find(new TiposSPDTO(null, "%t%", null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TiposSPDTO item = null;
        TiposSPDTO searchit = null;
        try {
            item = tiposSPBusiness.create(new TiposSPDTO(0L, "SEARCH BY ID " + (new Date()).toString(), "descripción"));

            searchit = tiposSPBusiness.findById(new TiposSPDTO(item.getId(), null, null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());
        Assert.assertNotNull(searchit.getDescription());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));
        Assert.assertTrue(searchit.getDescription().equals(item.getDescription()));

    }

    /**
     * @return the tiposSPBusiness
     */
    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    /**
     * @param tiposSPBusiness
     *            the tiposSPBusiness to set
     */
    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

}
