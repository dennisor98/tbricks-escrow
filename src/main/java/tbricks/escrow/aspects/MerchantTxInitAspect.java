package tbricks.escrow.aspects;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tbricks.escrow.exceptions.MissingAuthHeadersException;

@Component
@Aspect
public class MerchantTxInitAspect {
//    @Autowired

    @Before("@annotation(tbricks.escrow.annotations.PaymentInitFilter)")
    public void beforeControllerMethodExecution() throws Exception {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();

        String merchantKey = request.getHeader("X-API-KEY");
        String merchantSecret =  request.getHeader("X-API-SECRET");

        if(merchantKey !=null && merchantSecret !=null){

        }

         throw new MissingAuthHeadersException("X-API-KEY or X-API-SECRET headers missing");

    }

}
