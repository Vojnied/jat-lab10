package cz.vsb.fei.jat;

import cz.vsb.fei.jat.jms.TricycleReport;
import cz.vsb.fei.jat.jms.TricycleRequest;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSConsumer;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.JMSProducer;
import jakarta.jms.Message;
import jakarta.jms.Queue;
import jakarta.jms.TextMessage;
import lombok.extern.log4j.Log4j;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;

@Log4j
public class App {

    private static final String INITIAL_CONTEXT_FACTORY = "org.wildfly.naming.client.WildFlyInitialContextFactory";
    private static final String DEFAULT_CONNECTION_FACTORY = "java:jms/RemoteConnectionFactory";
    private static final String REQUEST_QUEUE = "jms/queue/myQueue";
    private static final String RESPONSE_QUEUE = "jms/queue/myResponseQueue";
    private static final String USER = "david";
    private static final String PASSWORD = "1234";

    public static void main(String[] args) throws NamingException, JMSException, IOException {
        boolean simpleReply = false;
        for (String arg : args) {
            if ("--simple".equals(arg)) {
                simpleReply = true;
            }
        }
        new App().run(simpleReply);
    }

    private void run(boolean simpleReply) throws NamingException, JMSException, IOException {
        Context jndiContext = createJndiContext();
        try {
            ConnectionFactory connectionFactory = (ConnectionFactory) jndiContext.lookup(DEFAULT_CONNECTION_FACTORY);
            Queue requestQueue = (Queue) jndiContext.lookup(REQUEST_QUEUE);
            Queue responseQueue = (Queue) jndiContext.lookup(RESPONSE_QUEUE);

            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
            try (JMSContext jmsContext = connectionFactory.createContext(USER, PASSWORD,
                JMSContext.SESSION_TRANSACTED)) {
                JMSConsumer consumer = jmsContext.createConsumer(requestQueue);
                JMSProducer producer = jmsContext.createProducer();

                System.out.println("Waiting for messages on " + REQUEST_QUEUE
                    + " (transacted session). Use --simple for a plain 'Done' reply.");
                while (true) {
                    Message message = consumer.receive();
                    if (!(message instanceof TextMessage textMessage)) {
                        System.out.println("Ignoring non-text message: " + message);
                        continue;
                    }
                    String text = textMessage.getText();
                    System.out.println("Received: " + text);
                    System.out.println("  JMSMessageID=" + textMessage.getJMSMessageID()
                        + ", redelivered=" + textMessage.getJMSRedelivered());

                    TricycleRequest request = tryParse(text);
                    System.out.print("[ENTER] create tricycle, [r] rollback, [q] quit: ");
                    String line = keyboard.readLine();
                    if (line == null) {
                        jmsContext.commit();
                        break;
                    }

                    if ("q".equalsIgnoreCase(line.trim())) {
                        jmsContext.rollback();
                        break;
                    }
                    if ("r".equalsIgnoreCase(line.trim())) {
                        jmsContext.rollback();
                        System.out.println("Rolled back - message returns to the queue and another client can read it.\n");
                        continue;
                    }

                    if (simpleReply) {
                        producer.send(responseQueue, "Done");
                        System.out.println("Sent reply: Done\n");
                    } else if (request == null) {
                        producer.send(responseQueue, "Done");
                        System.out.println("Message is not a tricycle request, sent reply: Done\n");
                    } else {
                        double wheelDiameter = ThreadLocalRandom.current().nextDouble(10, 50);
                        TricycleReport report = new TricycleReport(request.childId(),
                            request.color(), wheelDiameter);
                        producer.send(responseQueue, report.toText());
                        System.out.println("Sent report: " + report.toText() + "\n");
                    }
                    jmsContext.commit();
                    System.out.println("Committed - the next message can now be read by any client.\n");
                }
            }
        } finally {
            jndiContext.close();
        }
        System.out.println("Client finished.");
    }

    private TricycleRequest tryParse(String text) {
        try {
            if (text.startsWith(TricycleRequest.TYPE)) {
                return TricycleRequest.parse(text);
            }
        } catch (RuntimeException e) {
            log.warn("Cannot parse request: " + text, e);
        }
        return null;
    }

    private Context createJndiContext() throws NamingException {
        final Properties env = new Properties();
        env.put(Context.INITIAL_CONTEXT_FACTORY, INITIAL_CONTEXT_FACTORY);
        String providerUrl = "http-remoting://localhost:8080";
        env.put(Context.PROVIDER_URL, System.getProperty(Context.PROVIDER_URL, providerUrl));
        env.put(Context.SECURITY_PRINCIPAL, USER);
        env.put(Context.SECURITY_CREDENTIALS, PASSWORD);
        return new InitialContext(env);
    }
}
