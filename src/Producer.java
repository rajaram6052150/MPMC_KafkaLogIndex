import java.util.logging.Logger;

public class Producer implements Runnable{
    public Broker broker;
    public int proId;
    Logger logger = Logger.getLogger(Producer.class.getName());

    public Producer(Broker broker , int Id){
        this.broker = broker;
        this.proId = Id;
    }

    public void run(){
        for (int i = 0 ; i < 1000000 ; i++){
            try{
                broker.append("P" + proId + " " + i);
            }
            catch (Exception e){
                logger.info(e.getMessage());
            }
        }
    }
}

