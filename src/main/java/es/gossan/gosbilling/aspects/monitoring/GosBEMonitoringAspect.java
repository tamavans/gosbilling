package es.gossan.gosbilling.aspects.monitoring;

import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.mail.business.IMailBusiness;

/*
 * TODO: Pendiente de ver los aspcectos en tomcat.
 * se comenta su uso temporalmente hasta ver que se aplican los aspectos en tomcat
 */
//@Aspect
public class GosBEMonitoringAspect {

    private static Logger logger = Logger.getLogger(GosBEMonitoringAspect.class);

    private IMailBusiness mailBusiness;

    // @AfterThrowing(value = "execution(* es.gossan.gosbilling.*.business.*.*(..))", throwing = "businessException")
    // public void manageBusinessException(JoinPoint joinPoint, BusinessException businessException) {
    // System.out.println(">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>Se ha lanzado la excepcion...: "
    // + businessException.getMessage());
    // }

    // @AfterThrowing(pointcut = "* es.gossan.gosbilling..IViewFacturaBIBusiness.find*(..)", throwing = "be")
    // @AfterThrowing(value = "execution(* es.gossan.gosbilling..*.*(..))", throwing = "be")

    // @AfterThrowing(value = "execution(* es.gossan.gosbilling..business.I*.*(..))", throwing = "be")
    public void manageBusinessException(BusinessException be) {
        try {
            mailBusiness.sendMailError(be);
        } catch (MailBusinessException e) {
            logger.error(e);
        }
    }

    /**
     * @return the mailBusiness
     */
    public IMailBusiness getMailBusiness() {
        return mailBusiness;
    }

    /**
     * @param mailBusiness
     *            the mailBusiness to set
     */
    public void setMailBusiness(IMailBusiness mailBusiness) {
        this.mailBusiness = mailBusiness;
    }

}
