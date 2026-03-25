import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class Broker {

    public final ConcurrentHashMap<Integer, Segment> segments = new ConcurrentHashMap<>();
    public final AtomicLong globalOffset = new AtomicLong(0);
    public Segment currentSegment;
    public final int segmentSize = 1024 * 1024 * 10;
    public int segmentId = 0;

    public Broker() throws IOException {
        currentSegment = new Segment(0, segmentId);
        segments.put(segmentId, currentSegment);
    }

    public void append(String message) throws IOException {

        byte[] data = message.getBytes();
        Segment segment = currentSegment;

        if (segment.getWritePos() + data.length + 4 > segmentSize) {

            synchronized (this) {
                if (currentSegment == segment) {
                    segmentId++;
                    currentSegment = new Segment(globalOffset.get(), segmentId);
                    segments.put(segmentId, currentSegment);
                }
                segment = currentSegment;
            }
        }

        segment.append(data);
        globalOffset.incrementAndGet();
    }

    public String consume(int offset){

        Segment correctSegment = null;

        for (Segment segment : segments.values()){
            if (segment.getStartOffset() <= offset){
                if (correctSegment == null || segment.getStartOffset() > correctSegment.getStartOffset()){
                    correctSegment = segment;
                }
            }
        }

        if (correctSegment == null) return null;

        Integer pos = (int) (offset - correctSegment.getStartOffset());
        byte[] data = correctSegment.read(pos);
        if (data == null) return null;
        return new String(data);
    }
}

