import java.util.logging.Logger;

public class Consumer implements Runnable{
    public Broker broker;
    public int conId;
    public int conOffset;
    Logger logger = Logger.getLogger(Consumer.class.getName());

    public Consumer(Broker broker , int id){
        this.broker = broker;
        this.conId = id;
        this.conOffset = 0;
    }

    public void run(){
        for (int i = 0 ; i < 1001000 ; i++){
            try{
                String val = broker.consume(conOffset);
                if (val != null) {
                    //System.out.println("C" + conId + " consumed " + val);
                    ++conOffset;
                }
            }
            catch (Exception e){
                logger.info(e.getMessage());
            }
        }
    }
}


