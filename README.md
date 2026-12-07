# JAT - 10. cvičení

Požijte stávající projekt z 9. cvičení, nebo z gitu <https://gitlab.vsb.cz/jez04-vyuka/jat/jat-lab09>.

Do VM Options:

`-Djboss.server.base.dir=/home/fei/<vas-login>/.wildfly`


- Vyuzžijte EntityGraph pro změnu načítání dat.


- Vykoušejte Optimistic Offline Lock

````xml
<property name="jpa.hibernate.ddl-auto" value="update" />
````

# JMS

````xml
		</dependency>
        <!--https://mvnrepository.com/artifact/org.wildfly/wildfly-jms-client-bom -->
        <dependency>
            <groupId>org.wildfly</groupId>
            <artifactId>wildfly-jms-client-bom</artifactId>
            <type>pom</type>
        </dependency>
        <dependency>
            <groupId>jakarta.ejb</groupId>
            <artifactId>jakarta.ejb-api</artifactId>
            <scope>provided</scope>
        </dependency>
````
- Nakonfigurujte JMS server a fronty pomocí JBosss CLI

````
/extension=org.wildfly.extension.messaging-activemq:add
reload
/subsystem=messaging-activemq:add
reload

batch
/subsystem=messaging-activemq/server=default:add(elytron-domain=ApplicationDomain)
/subsystem=messaging-activemq/server=default/security-setting=#:add
/subsystem=messaging-activemq/server=default/security-setting=#/role=jmsGroup:add(send="true", consume="true", create-non-durable-queue="true", delete-non-durable-queue="true")
/subsystem=messaging-activemq/server=default/address-setting=#:add(dead-letter-address="jms.queue.DLQ", expiry-address="jms.queue.ExpiryQueue", max-size-bytes="10485760", page-size-bytes="2097152", message-counter-history-day-limit="10")
/subsystem=messaging-activemq/server=default/http-connector=http-connector:add(socket-binding="http", endpoint="http-acceptor")
/subsystem=messaging-activemq/server=default/http-connector=http-connector-throughput:add(socket-binding="http", endpoint="http-acceptor-throughput")
/subsystem=messaging-activemq/server=default/in-vm-connector=in-vm:add(server-id="0")
/subsystem=messaging-activemq/server=default/http-acceptor=http-acceptor:add(http-listener="default")
/subsystem=messaging-activemq/server=default/http-acceptor=http-acceptor-throughput:add(http-listener="default")
/subsystem=messaging-activemq/server=default/in-vm-acceptor=in-vm:add(server-id="0")
/subsystem=messaging-activemq/server=default/jms-queue=ExpiryQueue:add(entries=["java:/jms/queue/ExpiryQueue"])
/subsystem=messaging-activemq/server=default/jms-queue=DLQ:add(entries=["java:/jms/queue/DLQ"])
/subsystem=messaging-activemq/server=default/connection-factory=InVmConnectionFactory:add(entries=["java:/ConnectionFactory"], connectors=["in-vm"])
/subsystem=messaging-activemq/server=default/connection-factory=RemoteConnectionFactory:add(entries=["java:jboss/exported/jms/RemoteConnectionFactory"], connectors=["http-connector"])
/subsystem=messaging-activemq/server=default/pooled-connection-factory=activemq-ra:add(entries=["java:/JmsXA","java:jboss/DefaultJMSConnectionFactory"], connectors=["in-vm"], transaction="xa")
/subsystem=messaging-activemq/server=default/http-connector=http-connector-throughput/:write-attribute(name=params, value=[batch-delay=50])
/subsystem=messaging-activemq/server=default/in-vm-connector=in-vm/:write-attribute(name=params, value=[buffer-pooling=false])
/subsystem=messaging-activemq/server=default/http-acceptor=http-acceptor-throughput/:write-attribute(name=params, value=[batch-delay=50, direct-deliver=false])
/subsystem=messaging-activemq/server=default/in-vm-acceptor=in-vm/:write-attribute(name=params, value=[buffer-pooling=false])
run-batch

reload
````
- Přidejte frontu
````
/subsystem=messaging-activemq/server=default/jms-queue=myQueue:add(entries=["queue/myQueue", "java:jboss/exported/jms/queue/myQueue"])
````
- Přidejte response frontu (odpovědi z CLI do MDB)
````
/subsystem=messaging-activemq/server=default/jms-queue=myResponseQueue:add(entries=["queue/myResponseQueue", "java:jboss/exported/jms/queue/myResponseQueue"])
````
- Přidat uživatele do skupiny
````
add-user.sh -a -g jmsGroup -p 1234 -u david
````

- Inject
````
  @Resource(mappedName = "java:/ConnectionFactory")
  private ConnectionFactory jmsConnectionFactory;

  @Resource(mappedName = "java:/queue/myQueue")
  private Destination destinationQueue;

````

- Message Driven Bean
````java
@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
    @ActivationConfigProperty(propertyName = "destination", propertyValue = "queue/myQueue"),
    @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")// Dups_ok_acknowledge
})
public class MessageDrivenBean implements MessageListener {
````

## JMS client

````java
  private static final String INITIAL_CONTEXT_FACTORY = "org.wildfly.naming.client.WildFlyInitialContextFactory";
  private static final String DEFAULT_CONNECTION_FACTORY = "java:jms/RemoteConnectionFactory";

    final Properties env = new Properties();
    env.put(Context.INITIAL_CONTEXT_FACTORY, INITIAL_CONTEXT_FACTORY);
    String providetUrl = "http-remoting://localhost:8080";
    env.put(Context.PROVIDER_URL, System.getProperty(Context.PROVIDER_URL, providetUrl));
    env.put(Context.SECURITY_PRINCIPAL, "david");
    env.put(Context.SECURITY_CREDENTIALS, "1234");
    Context ctx = new InitialContext(env);


  ConnectionFactory connectionFactory = (ConnectionFactory) jndiCtx.lookup(DEFAULT_CONNECTION_FACTORY);

taskQueue = (Queue) getJndiContext().lookup("jms/queue/myQueue");

````


## Spuštění CLI klienta

Spusťte `cz.vsb.fei.jat.App#main` z IDE (např. dvakrát pro dva klienty).
Po přijetí REQUEST zprávy z `myQueue`:

- `ENTER` – vygeneruje náhodný průměr kol (10–50) a odešle REPORT do `myResponseQueue` + `commit()`
- `r` – `rollback()` – zpráva se vrátí do fronty a může ji přečíst jiný klient
- `q` – ukončí klienta (rollback)

Volitelně `--simple` pošle do response fronty místo reportu prosté `"Done"`.

Chování transakce: dokud není zavolán `commit()`, JMS zprávu nemůže přečíst druhý klient.
Po `commit()` se zpráva potvrdí a **další** zprávu dostane ten klient, který první zavolá `receive()`
(fronta rozděluje zprávy mezi spotřebitele). Po `rollback()` se zpráva redeliveruje.

## Způsob odevzdání
Projekt odevzdejte do systému Kelvin (právě jste zde). Nahrajde zde celý adesář **src** a soubor **pom.xml**
dle níže zobrazeného odkazu na video.

Následně bude projekt zkompilován a provedou se Unit Testy. Vzhledem k povaze projektu a prozatímnímu
testovacímu využití systému Kelvin v předmětu Java 1 v případě selhání nezoufejte.

Jedná se o pomocný test, vše bude ještě hodnoceno ručně. Důležité je nahrát soubory aby bylo možno vše vyhodnotit
a provést analýzu na plagiáty. Věřím, že je to je formalita a všichni z Vás tvoří vlastní kód.

[Podrobný popis odevzdání do Kelvinu](https://swi.cs.vsb.cz/jezek/student-information/Java1/kelvin-submision.html)
