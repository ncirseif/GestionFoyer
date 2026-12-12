package tn.esprim.gestionfoyer.aspects;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

// Partie 6 : AOP - affichage du temps d'execution de la methode ajouterReservation
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    @Around("execution(* tn.esprim.gestionfoyer.services.ReservationServiceImpl.ajouterReservation(..))")
    public Object profile(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long elapsedTime = System.currentTimeMillis() - start;
            log.info("Temps d'execution de la methode {} : {} ms", pjp.getSignature().getName(), elapsedTime);
        }
    }
}
