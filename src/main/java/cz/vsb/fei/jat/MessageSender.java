package cz.vsb.fei.jat;

import cz.vsb.fei.jat.jms.TricycleRequest;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.Destination;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSProducer;

@ApplicationScoped
public class MessageSender {

    @Resource(mappedName = "java:/ConnectionFactory")
    private ConnectionFactory jmsConnectionFactory;

    @Resource(mappedName = "java:/queue/myQueue")
    private Destination destinationQueue;


    public void sendMessage(long childId, String color) {
        try (JMSContext jmsContext = jmsConnectionFactory.createContext()) {
            JMSProducer jmsProducer = jmsContext.createProducer();
            jmsProducer.send(destinationQueue, new TricycleRequest(childId, color).toText());
        }
    }

}
