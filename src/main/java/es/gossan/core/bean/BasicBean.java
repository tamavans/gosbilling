/**
 * 
 */
package es.gossan.core.bean;

import java.io.Serializable;

/**
 * @author jmsanchezmartagon
 * 
 */
public abstract class BasicBean implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6079176046673663365L;

    /**
     * inicializa las propiedades del bean.
     */
    public abstract void init();

}
