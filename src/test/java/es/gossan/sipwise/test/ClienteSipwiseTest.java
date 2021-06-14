package es.gossan.sipwise.test;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

//import es.gossan.gosbilling.integration.sipwise.GosClientSipwise;
//import es.gossan.gosbilling.integration.sipwise.business.ISipwiseBusiness;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class ClienteSipwiseTest {

    // @Autowired(required = true)
    // private GosClientSipwise gosClientSipwise;
    //
    // @Autowired(required = true)
    // private ISipwiseBusiness sipwiseBusiness;

    // private IParamGSBusiness paramGSBusiness;

    /*
     * @Test public void sendRequest() { GosClientSipwise cliente = new GosClientSipwise(); ParamGSDTO param = null;
     * 
     * try { String usr = "", pass = ""; URL url = null;
     * 
     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SIPWISE_APACHE_URL); url = new URL(param.getValor());
     * 
     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SIPWISE_APACHE_USER); usr = param.getValor();
     * 
     * param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SIPWISE_APACHE_PASS); pass = param.getValor();
     * 
     * cliente.init(url, usr, pass);
     * 
     * RequestSipwiseBean req = new RequestSipwiseBean(); HashMap<String, Object> values = new HashMap<String, Object>(); values.put("webusername",
     * "userweb"); values.put("domain", "192.168.1.104"); values.put("webpassword", "userweb"); req.setParametros(values);
     * req.setOperacion("XMLRPC.Provisioning.authenticate_webuser");
     * 
     * cliente.send(req);
     * 
     * } catch (Exception ex) { ex.printStackTrace(); } }
     */

    @Test
    public void doaction() {
        // try {
        // sipwiseBusiness.createVoipAccount();
        // } catch (BusinessException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // }
    }

    // @Test
    public void sendRequest() {
        // try {
        // RequestSipwiseBean req = new RequestSipwiseBean();
        // HashMap<String, Object> values = new HashMap<String, Object>();
        // values.put("webusername", "userweb");
        // values.put("domain", "192.168.1.104");
        // values.put("webpassword", "userweb");
        // req.setParametros(values);
        // req.setOperacion("XMLRPC.Provisioning.authenticate_webuser");
        //
        // gosClientSipwise.send(req);
        //
        // } catch (Exception ex) {
        // ex.printStackTrace();
        // }
    }
}
