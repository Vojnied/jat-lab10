package cz.vsb.fei.jat.jms;

import cz.vsb.fei.jat.entities.Child;
import cz.vsb.fei.jat.entities.Tricycle;
import cz.vsb.fei.jat.repositoris.ChildRepository;
import cz.vsb.fei.jat.repositoris.TricycleRepository;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.inject.Inject;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import lombok.extern.log4j.Log4j;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
    @ActivationConfigProperty(propertyName = "destination", propertyValue = "queue/myResponseQueue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
@Log4j
public class MessageDrivenBean implements MessageListener {

    @Inject
    private ChildRepository childRepository;

    @Inject
    private TricycleRepository tricycleRepository;

    @Override
    public void onMessage(Message message) {
        try {
            if (!(message instanceof TextMessage textMessage)) {
                log.warn("Ignoring non-text message: " + message);
                return;
            }
            String text = textMessage.getText();
            log.info("Received message: " + text);
            if (text == null || !text.startsWith(TricycleReport.TYPE)) {
                log.info("Ignoring non-report message: " + text);
                return;
            }
            TricycleReport report = TricycleReport.parse(text);
            Child owner = childRepository.findById(report.childId());
            if (owner == null) {
                log.warn("Child with id " + report.childId() + " not found, tricycle not created");
                return;
            }
            Tricycle tricycle = new Tricycle(0, report.color(), false, report.wheelDiameter(), owner);
            tricycleRepository.save(tricycle);
            log.info("Tricycle created: " + tricycle);
        } catch (JMSException e) {
            throw new RuntimeException("Cannot read JMS message", e);
        }
    }
}
