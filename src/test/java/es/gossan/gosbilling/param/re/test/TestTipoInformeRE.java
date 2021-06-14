/**
 * 
 */
package es.gossan.gosbilling.param.re.test;

import java.util.Date;
import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.param.re.business.ITipoInformeREBusiness;
import es.gossan.gosbilling.param.re.dto.TipoInformeREDTO;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestTipoInformeRE {

    @Autowired(required = true)
    private ITipoInformeREBusiness tipoInformeREBusiness;

    @Test
    public void t00Create() {
        TipoInformeREDTO item = null;
        try {
            item = tipoInformeREBusiness.create(new TipoInformeREDTO(0L, "TestPrueba" + (new Date()).toString()));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t10Update() {
        TipoInformeREDTO item = null;
        try {
            item = tipoInformeREBusiness.create(new TipoInformeREDTO(0L, "Antes de Actualizar_" + (new Date()).toString()));
            item.setName("Despues de actualizar" + (new Date()).toString());
            item = tipoInformeREBusiness.modify(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
        Assert.assertNotNull(item.getId());
        Assert.assertNotNull(item.getName());
    }

    @Test
    public void t20Delete() {
        TipoInformeREDTO item = null;
        try {
            item = tipoInformeREBusiness.create(new TipoInformeREDTO(0L, "TO DEL " + (new Date()).toString()));
            tipoInformeREBusiness.delete(item);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(item);
    }

    @Test
    public void t40FindAll() {
        List<TipoInformeREDTO> list = null;
        try {
            list = tipoInformeREBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<TipoInformeREDTO> list = null;
        try {
            list = tipoInformeREBusiness.find(new TipoInformeREDTO(null, "%t%"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40FindById() {
        TipoInformeREDTO item = null;
        TipoInformeREDTO searchit = null;
        try {
            item = tipoInformeREBusiness.create(new TipoInformeREDTO(0L, "SEARCH BY ID " + (new Date()).toString()));

            searchit = tipoInformeREBusiness.findById(new TipoInformeREDTO(item.getId(), null));
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertNotNull(searchit);
        Assert.assertNotNull(searchit.getId());
        Assert.assertNotNull(searchit.getName());

        Assert.assertTrue(searchit.getId().equals(item.getId()));
        Assert.assertTrue(searchit.getName().equals(item.getName()));

    }

    /**
     * @return the tipoInformeREBusiness
     */
    public ITipoInformeREBusiness getTipoInformeREBusiness() {
        return tipoInformeREBusiness;
    }

    /**
     * @param tipoInformeREBusiness
     *            the tipoInformeREBusiness to set
     */
    public void setTipoInformeREBusiness(ITipoInformeREBusiness tipoInformeREBusiness) {
        this.tipoInformeREBusiness = tipoInformeREBusiness;
    }

}
