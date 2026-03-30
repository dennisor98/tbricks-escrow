package tbricks.escrow.aspects;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tbricks.escrow.exceptions.MissingAuthHeadersException;
import tbricks.escrow.models.Merchant;
import tbricks.escrow.repository.MerchantRepository;

import java.util.Optional;

@Slf4j
@Component
@Aspect
public class MerchantTxInitAspect {
    @Autowired
    private MerchantRepository merchantRepository;

    @Around("@annotation(tbricks.escrow.annotations.PaymentInitFilter)")
    public Object beforeControllerMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
                .getRequest();

        String merchantKey = request.getHeader("X-API-KEY");
        String merchantSecret = request.getHeader("X-API-SECRET");

        if (merchantKey != null && merchantSecret != null) {
            Optional<Merchant> merchantOptional =  merchantRepository.findMerchantByMerchantKeyAndMerchantSecret(merchantKey,merchantSecret);
            if(merchantOptional.isEmpty()){
                return new ResponseEntity<>("X-API-KEY or X-API-SECRET  is missing", HttpStatus.BAD_REQUEST);
            }

            Merchant merchant = merchantOptional.get();

            //inject merchant into security context of the request
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    merchant, null, null);

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authToken);

            log.info("Security context {}",SecurityContextHolder.getContext().getAuthentication().getPrincipal());

            return joinPoint.proceed();

        }

        return new MissingAuthHeadersException("X-API-KEY or X-API-SECRET headers missing");

    }

}
