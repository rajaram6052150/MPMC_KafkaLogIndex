import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.List;

class Segment{

    public long startOffset;
    public int segmentId;
    public FileChannel fileChannel;
    public MappedByteBuffer buffer;
    public List<Integer> offset;
    private final AtomicInteger writePos = new AtomicInteger(0);
    private static final int segmentSize = 1024 * 1024 * 10;

    public Segment(long baseOffset, int segmentId) throws IOException {
        this.startOffset = baseOffset;
        this.segmentId = segmentId;
        this.offset = new ArrayList<>();
        File file = new File("segment " + segmentId + ".log");
        this.fileChannel = new RandomAccessFile(file, "rw").getChannel();
        this.buffer = fileChannel.map(FileChannel.MapMode.READ_WRITE, 0, segmentSize);
    }

    public void append(byte[] data) {

        int pos = writePos.getAndAdd(4 + data.length);
        buffer.putInt(pos, data.length);
        buffer.put(pos + 4, data);
        synchronized (this) {
            offset.add(pos);
        }
    }

    public byte[] read(int idx) {

        if (idx >= offset.size()) return null;

        Integer pos = null;
        while (pos == null) {
            synchronized (this) {
                pos = offset.get(idx);
            }
        }

        int len = buffer.getInt(pos);
        byte[] data = new byte[len];
        ByteBuffer readBuffer = buffer.duplicate();
        readBuffer.position(pos + 4);
        readBuffer.get(data);
        return data;
    }

    public long getStartOffset() {
        return startOffset;
    }

    public int getWritePos() {
        return writePos.get();
    }
}

