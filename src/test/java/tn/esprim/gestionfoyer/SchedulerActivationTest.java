package tn.esprim.gestionfoyer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifie que @EnableScheduling + @Scheduled declenchent bien le service automatiquement. */
@SpringBootTest(properties = "foyer.scheduler.pourcentage-chambre.cron=* * * * * *")
@ExtendWith(OutputCaptureExtension.class)
class SchedulerActivationTest {

    @Test
    void pourcentageChambreParTypeChambre_estDeclencheParLeScheduler(CapturedOutput output) throws InterruptedException {
        long limite = System.currentTimeMillis() + 5000;
        while (!output.getOut().contains("Nombre total des chambre:") && System.currentTimeMillis() < limite) {
            Thread.sleep(200);
        }
        assertThat(output.getOut()).contains("Nombre total des chambre:").contains("scheduling-1");
    }
}
