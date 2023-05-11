package es.gossan.core.test.mail;

import java.util.Arrays;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import junit.framework.Assert;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class ClientTestMail {

    @Autowired(required = true)
    private IClienteMailBusiness clienteMailBusiness;

    @Test
    public void t00SendAdjuntoMail() {
        try {
            AttachementDTO attach = new AttachementDTO();
            // attach.setName("File");
            // File f = new File("C:/Users/jmsanchezmartagon/Documents/Tecnicos/JSF/primefaces_users_guide_3_5.pdf");
            // attach.setStream(new FileInputStream(f));
            Map<String, String> map = new java.util.HashMap<String, String>();
            map.put(Constantes.Mail.Body.Facturas.EMPRESA, "Gossan SW");
            map.put(Constantes.Mail.Body.Facturas.MES_ANIO, "01-13");
            map.put(Constantes.Mail.Body.Facturas.ADOBE_LOGO, "http://www.google.com/images/srpr/logo4w.png");
            MailDTO mdto = new MailDTO();
            mdto.setSubject("test");
            mdto.setMails(Arrays.asList("jmsanchez@gossan.es"));
            clienteMailBusiness.sendMail(mdto, map, attach);
            Assert.assertTrue(true);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }
}
