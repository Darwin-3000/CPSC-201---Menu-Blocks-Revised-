// File: Block.java
import java.io.*;

public class Block {
    private long prev;
    private long next;
    private Record record;
    
    public Block() {
        prev = -1L;
        next = -1L;
        record = new Record();
    }
    
    public Block(Record record) {
        this.record = record;
        this.prev = -1L;
        this.next = -1L;
    }
    
    public Block(Record record, long prev, long next) {
        this.record = record;
        this.prev = prev;
        this.next = next;
    }
    
    public void read(RandomAccessFile file) throws IOException {
        prev = file.readLong();
        next = file.readLong();
        record.read(file);
    }
    
    public void write(RandomAccessFile file) throws IOException {
        file.writeLong(prev);
        file.writeLong(next);
        record.write(file);
    }
    
    public long getPrev() { return prev; }
    public void setPrev(long prev) { this.prev = prev; }
    
    public long getNext() { return next; }
    public void setNext(long next) { this.next = next; }
    
    public Record getRecord() { return record; }
    public void setRecord(Record record) { this.record = record; }
    
    public static int size() { 
        return 16 + Record.size();
    }
    
    public String toString() {
        return "Block[prev=" + prev + ", next=" + next + ", record=" + record + "]";
    }
}